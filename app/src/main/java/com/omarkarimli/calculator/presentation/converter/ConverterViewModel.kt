package com.omarkarimli.calculator.presentation.converter

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omarkarimli.calculator.domain.model.ConversionError
import com.omarkarimli.calculator.domain.model.ConversionResult
import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.MeasurementUnit
import com.omarkarimli.calculator.domain.model.TipInput
import com.omarkarimli.calculator.domain.model.TipResult
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.usecase.calculator.FormatNumberUseCase
import com.omarkarimli.calculator.domain.usecase.converter.CalculateTipUseCase
import com.omarkarimli.calculator.domain.usecase.converter.ConvertUnitUseCase
import com.omarkarimli.calculator.domain.usecase.converter.GetUnitsUseCase
import com.omarkarimli.calculator.domain.usecase.settings.ObservePreferencesUseCase
import com.omarkarimli.calculator.presentation.util.DecimalInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@Immutable
data class TipState(
    val bill: String = "",
    val presetPercent: Int? = CalculateTipUseCase.DEFAULT_PERCENT,
    val customPercent: String = "",
    val isCustom: Boolean = false,
    val people: Int = 1,
    val result: TipResult? = null,
    val billInvalid: Boolean = false,
    val percentInvalid: Boolean = false,
)

@Immutable
data class ConverterState(
    val category: ConverterCategory = ConverterCategory.LENGTH,
    val units: List<MeasurementUnit> = emptyList(),
    val from: MeasurementUnit? = null,
    val to: MeasurementUnit? = null,
    val input: String = "",
    /** Canonical result text (see ResultFormatter); null when there is no input. */
    val result: String? = null,
    val error: ConversionError? = null,
    val inputInvalid: Boolean = false,
    val tip: TipState = TipState(),
) {
    val allowsNegative: Boolean get() = category == ConverterCategory.TEMPERATURE
    val showsApproximationNote: Boolean get() = from?.isApproximate == true || to?.isApproximate == true
}

sealed interface ConverterIntent {
    data class SelectCategory(val category: ConverterCategory) : ConverterIntent
    data class InputChanged(val text: String) : ConverterIntent
    data class SelectFrom(val unitId: String) : ConverterIntent
    data class SelectTo(val unitId: String) : ConverterIntent
    data object Swap : ConverterIntent
    data object Clear : ConverterIntent
    data class BillChanged(val text: String) : ConverterIntent
    data class PresetSelected(val percent: Int) : ConverterIntent
    data object CustomSelected : ConverterIntent
    data class CustomPercentChanged(val text: String) : ConverterIntent
    data class PeopleChanged(val people: Int) : ConverterIntent
}

@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getUnits: GetUnitsUseCase,
    private val convert: ConvertUnitUseCase,
    private val calculateTip: CalculateTipUseCase,
    private val formatNumber: FormatNumberUseCase,
    observePreferences: ObservePreferencesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ConverterState())
    val state: StateFlow<ConverterState> = _state.asStateFlow()
    private var precision = UserPreferences.DEFAULT_PRECISION

    init {
        val category = savedStateHandle.get<String>(KEY_CATEGORY)
            ?.let { runCatching { ConverterCategory.valueOf(it) }.getOrNull() } ?: ConverterCategory.LENGTH
        val savedFrom = savedStateHandle.get<String>(KEY_FROM)?.let(getUnits::find)
        val savedTo = savedStateHandle.get<String>(KEY_TO)?.let(getUnits::find)
        val savedInput = savedStateHandle.get<String>(KEY_INPUT).orEmpty()
        selectCategory(category)
        update {
            copy(
                from = savedFrom?.takeIf { u -> u.category == category } ?: from,
                to = savedTo?.takeIf { u -> u.category == category } ?: to,
                input = savedInput,
            )
        }
        viewModelScope.launch {
            observePreferences().collect { prefs ->
                precision = prefs.decimalPrecision
                _state.update { it.recalculated() }
            }
        }
    }

    fun onIntent(intent: ConverterIntent) {
        when (intent) {
            is ConverterIntent.SelectCategory -> selectCategory(intent.category)
            is ConverterIntent.InputChanged -> {
                val clean = DecimalInput.sanitize(intent.text, _state.value.allowsNegative) ?: return
                update { copy(input = clean) }
            }
            is ConverterIntent.SelectFrom -> getUnits.find(intent.unitId)?.let { u -> update { copy(from = u) } }
            is ConverterIntent.SelectTo -> getUnits.find(intent.unitId)?.let { u -> update { copy(to = u) } }
            ConverterIntent.Swap -> update { copy(from = to, to = from) }
            ConverterIntent.Clear -> update { copy(input = "") }
            is ConverterIntent.BillChanged -> {
                val clean = DecimalInput.sanitize(intent.text, allowNegative = false) ?: return
                updateTip { copy(bill = clean) }
            }
            is ConverterIntent.PresetSelected -> updateTip { copy(presetPercent = intent.percent, isCustom = false) }
            ConverterIntent.CustomSelected -> updateTip { copy(isCustom = true) }
            is ConverterIntent.CustomPercentChanged -> {
                val clean = DecimalInput.sanitize(intent.text, allowNegative = false, maxLength = 6) ?: return
                updateTip { copy(customPercent = clean, isCustom = true) }
            }
            is ConverterIntent.PeopleChanged ->
                updateTip { copy(people = intent.people.coerceIn(1, CalculateTipUseCase.MAX_PEOPLE)) }
        }
    }

    private fun selectCategory(category: ConverterCategory) {
        val pair = getUnits.defaultPair(category)
        update {
            copy(
                category = category,
                units = getUnits(category),
                from = pair?.first,
                to = pair?.second,
                input = if (category == this.category) input else input.removePrefix("-"),
            )
        }
    }

    private inline fun update(reducer: ConverterState.() -> ConverterState) {
        _state.update { it.reducer().recalculated() }
        val s = _state.value
        savedStateHandle[KEY_CATEGORY] = s.category.name
        savedStateHandle[KEY_FROM] = s.from?.id
        savedStateHandle[KEY_TO] = s.to?.id
        savedStateHandle[KEY_INPUT] = s.input
    }

    private inline fun updateTip(reducer: TipState.() -> TipState) = update { copy(tip = tip.reducer()) }

    private fun ConverterState.recalculated(): ConverterState {
        val withTip = copy(tip = tip.recalculated())
        val value = DecimalInput.parse(input)
        val from = from
        val to = to
        if (value == null || from == null || to == null) {
            return withTip.copy(result = null, error = null, inputInvalid = input.isNotEmpty() && input != "-")
        }
        return when (val r = convert(value, from, to)) {
            is ConversionResult.Success ->
                withTip.copy(result = formatNumber.format(r.value), error = null, inputInvalid = false)
            is ConversionResult.Failure -> withTip.copy(result = null, error = r.error, inputInvalid = false)
        }
    }

    private fun TipState.recalculated(): TipState {
        val bill = DecimalInput.parse(bill)
        val percent = if (isCustom) DecimalInput.parse(customPercent) else presetPercent?.let { BigDecimal(it) }
        val billInvalid = this.bill.isNotEmpty() && bill == null
        val percentInvalid = isCustom && customPercent.isNotEmpty() && percent == null
        val result = if (bill != null && percent != null) calculateTip(TipInput(bill, percent, people)) else null
        return copy(result = result, billInvalid = billInvalid, percentInvalid = percentInvalid)
    }

    private fun FormatNumberUseCase.format(value: BigDecimal) = invoke(value, precision)

    private companion object {
        const val KEY_CATEGORY = "category"
        const val KEY_FROM = "from"
        const val KEY_TO = "to"
        const val KEY_INPUT = "input"
    }
}
