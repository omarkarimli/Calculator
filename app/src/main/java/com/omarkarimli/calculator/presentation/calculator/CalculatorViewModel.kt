package com.omarkarimli.calculator.presentation.calculator

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.usecase.calculator.EditExpressionUseCase
import com.omarkarimli.calculator.domain.usecase.calculator.EvaluateExpressionUseCase
import com.omarkarimli.calculator.domain.usecase.calculator.Evaluation
import com.omarkarimli.calculator.domain.usecase.calculator.FormatNumberUseCase
import com.omarkarimli.calculator.domain.usecase.calculator.PreviewResultUseCase
import com.omarkarimli.calculator.domain.usecase.history.AddHistoryUseCase
import com.omarkarimli.calculator.domain.usecase.memory.MemoryOperation
import com.omarkarimli.calculator.domain.usecase.memory.ObserveMemoryUseCase
import com.omarkarimli.calculator.domain.usecase.memory.RecallMemoryUseCase
import com.omarkarimli.calculator.domain.usecase.memory.UpdateMemoryUseCase
import com.omarkarimli.calculator.domain.usecase.settings.ObservePreferencesUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetAngleModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MVI store of the calculator screen. Intents go through [onIntent]; editing, evaluation, memory
 * and history rules live in domain use cases, and this class only coordinates them.
 */
@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val editExpression: EditExpressionUseCase,
    private val evaluateExpression: EvaluateExpressionUseCase,
    private val previewResult: PreviewResultUseCase,
    private val formatNumber: FormatNumberUseCase,
    private val addHistory: AddHistoryUseCase,
    observeMemory: ObserveMemoryUseCase,
    private val recallMemory: RecallMemoryUseCase,
    private val updateMemory: UpdateMemoryUseCase,
    observePreferences: ObservePreferencesUseCase,
    private val setAngleMode: SetAngleModeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        CalculatorState(
            atoms = savedStateHandle.get<ArrayList<String>>(KEY_ATOMS).orEmpty(),
            previousExpression = savedStateHandle[KEY_PREVIOUS],
            isResultShown = savedStateHandle[KEY_RESULT_SHOWN] ?: false,
            scientificExpanded = savedStateHandle[KEY_SCIENTIFIC] ?: false,
        ),
    )
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    private val _effects = Channel<CalculatorEffect>(Channel.BUFFERED)
    val effects: Flow<CalculatorEffect> = _effects.receiveAsFlow()

    private var precision = UserPreferences.DEFAULT_PRECISION

    init {
        viewModelScope.launch {
            observePreferences().collect { prefs ->
                precision = prefs.decimalPrecision
                _state.update {
                    it.copy(
                        angleMode = prefs.angleMode,
                        hapticsEnabled = prefs.hapticsEnabled,
                        soundEnabled = prefs.soundEnabled,
                    ).withPreview()
                }
            }
        }
        viewModelScope.launch {
            observeMemory().collect { value -> _state.update { it.copy(hasMemory = value != null) } }
        }
    }

    fun onIntent(intent: CalculatorIntent) {
        when (intent) {
            is CalculatorIntent.Edit -> edit(intent.action)
            CalculatorIntent.Evaluate -> evaluate()
            CalculatorIntent.ToggleAngleMode -> viewModelScope.launch {
                setAngleMode(if (_state.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG)
            }
            CalculatorIntent.ToggleScientific -> setState { copy(scientificExpanded = !scientificExpanded) }
            is CalculatorIntent.Memory -> memory(intent.operation)
            CalculatorIntent.MemoryRecall -> recall()
            is CalculatorIntent.LoadExpression -> setState {
                copy(
                    atoms = editExpression.split(intent.expression),
                    previousExpression = null,
                    isResultShown = false,
                    error = null,
                ).withPreview()
            }
        }
    }

    private fun edit(action: EditAction) = setState {
        // After "=", typing a new operand starts over; an operator continues from the result.
        val base = if (isResultShown && action.startsNewOperand()) emptyList() else atoms
        val clearsAll = action == EditAction.ClearAll
        copy(
            atoms = editExpression(base, action),
            isResultShown = false,
            previousExpression = if (clearsAll || (isResultShown && action.startsNewOperand())) null else previousExpression,
            error = null,
        ).withPreview()
    }

    /**
     * Runs "=": shows the result, keeps the expression above it and saves it to history.
     * Returns the evaluated number, or null when there was nothing to evaluate or it failed.
     */
    private fun evaluate(): Double? {
        val current = _state.value
        if (current.atoms.isEmpty() || current.isResultShown) return null
        val expression = current.expression
        return when (val result = evaluateExpression(expression, current.angleMode, precision)) {
            is Evaluation.Value -> {
                setState {
                    copy(
                        atoms = editExpression.split(result.text),
                        previousExpression = expression,
                        isResultShown = true,
                        preview = null,
                        error = null,
                    )
                }
                viewModelScope.launch { addHistory(expression, result.text) }
                result.number
            }
            is Evaluation.Error -> {
                setState { copy(error = result.error, preview = null) }
                null
            }
        }
    }

    /** The value memory operations act on: the shown result, or the current expression's value. */
    private fun currentValue(): Double? {
        val s = _state.value
        if (s.atoms.isEmpty()) return null
        return (evaluateExpression(s.expression, s.angleMode, precision) as? Evaluation.Value)?.number
    }

    /**
     * M+, M− and MS work like a physical calculator: a pending expression is evaluated first,
     * exactly as if "=" were pressed, and the result goes to memory. MC only clears memory.
     */
    private fun memory(operation: MemoryOperation) {
        val value = when {
            operation == MemoryOperation.CLEAR -> null
            _state.value.isResultShown -> currentValue()
            _state.value.atoms.isEmpty() -> null
            // On an error the message is already on screen, so memory is left as it is.
            else -> evaluate() ?: return
        }
        viewModelScope.launch {
            val ok = updateMemory(operation, value)
            if (!ok) _effects.send(CalculatorEffect.MemoryNeedsValue)
        }
    }

    private fun recall() {
        viewModelScope.launch {
            val value = recallMemory() ?: return@launch
            val text = formatNumber(value, precision)
            setState {
                val base = if (isResultShown) emptyList() else atoms
                copy(
                    atoms = editExpression.numberAtoms(text, base),
                    isResultShown = false,
                    previousExpression = if (isResultShown) null else previousExpression,
                    error = null,
                ).withPreview()
            }
        }
    }

    private fun CalculatorState.withPreview(): CalculatorState =
        if (isResultShown) copy(preview = null) else copy(preview = previewResult(atoms, angleMode, precision))

    private inline fun setState(reducer: CalculatorState.() -> CalculatorState) {
        _state.update(reducer)
        val s = _state.value
        savedStateHandle[KEY_ATOMS] = ArrayList(s.atoms)
        savedStateHandle[KEY_PREVIOUS] = s.previousExpression
        savedStateHandle[KEY_RESULT_SHOWN] = s.isResultShown
        savedStateHandle[KEY_SCIENTIFIC] = s.scientificExpanded
    }

    private fun EditAction.startsNewOperand(): Boolean = when (this) {
        is EditAction.Digit, EditAction.Decimal, is EditAction.Function, is EditAction.Constant,
        is EditAction.Root, EditAction.TenPower, EditAction.EulerPower,
        EditAction.OpenParenthesis, EditAction.SmartParenthesis,
        -> true
        else -> false
    }

    companion object {
        /** Key under which the history screen hands a chosen expression back to the calculator entry. */
        const val KEY_HISTORY_SELECTION = "history_selection"
        private const val KEY_ATOMS = "atoms"
        private const val KEY_PREVIOUS = "previous"
        private const val KEY_RESULT_SHOWN = "result_shown"
        private const val KEY_SCIENTIFIC = "scientific"
    }
}
