package com.omarkarimli.calculator.presentation.converter

import android.content.ClipData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.DataUnitSystem
import com.omarkarimli.calculator.domain.model.MeasurementUnit
import com.omarkarimli.calculator.domain.usecase.converter.CalculateTipUseCase
import com.omarkarimli.calculator.presentation.calculator.currentLocale
import com.omarkarimli.calculator.presentation.components.AppIcons
import com.omarkarimli.calculator.presentation.components.BackButton
import com.omarkarimli.calculator.presentation.components.ConversionInputField
import com.omarkarimli.calculator.presentation.components.ConverterCategoryItem
import com.omarkarimli.calculator.presentation.components.CustomTopBar
import com.omarkarimli.calculator.presentation.components.ReusableBottomSheet
import com.omarkarimli.calculator.presentation.components.SectionHeader
import com.omarkarimli.calculator.presentation.components.SelectableOptionRow
import com.omarkarimli.calculator.presentation.components.TipPercentageSelector
import com.omarkarimli.calculator.presentation.components.UnitSelector
import com.omarkarimli.calculator.presentation.theme.CalculatorThemeExt
import com.omarkarimli.calculator.presentation.theme.Dimens
import com.omarkarimli.calculator.presentation.util.DisplayFormatter
import com.omarkarimli.calculator.presentation.util.Strings
import kotlinx.coroutines.launch

private enum class PickerTarget { FROM, TO }

@Composable
fun ConverterRoute(onBack: () -> Unit, viewModel: ConverterViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ConverterScreen(state, viewModel::onIntent, onBack)
}

@Composable
fun ConverterScreen(state: ConverterState, onIntent: (ConverterIntent) -> Unit, onBack: () -> Unit) {
    val locale = currentLocale()
    val formatter = remember(locale) { DisplayFormatter(locale) }
    val snackbar = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_to_clipboard)
    val clipLabel = stringResource(R.string.converter_result)
    val copy: (String) -> Unit = { text ->
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(clipLabel, text)))
            snackbar.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
                title = stringResource(R.string.title_converter),
                navigationIcon = { BackButton(onBack) },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().testTag("category_row"),
                contentPadding = PaddingValues(horizontal = Dimens.spaceL, vertical = Dimens.spaceS),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
            ) {
                items(ConverterCategory.entries, key = { it.name }) { category ->
                    ConverterCategoryItem(
                        label = stringResource(Strings.category(category)),
                        selected = category == state.category,
                        onClick = { onIntent(ConverterIntent.SelectCategory(category)) },
                        modifier = Modifier.testTag("category_${category.name}"),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .widthIn(max = Dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.spaceL),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceM),
            ) {
                if (state.category == ConverterCategory.TIP) {
                    TipCalculatorContent(state.tip, formatter, onIntent, copy)
                } else {
                    UnitConversionContent(state, formatter, onIntent, copy)
                }
            }
        }
    }
}

@Composable
private fun UnitConversionContent(
    state: ConverterState,
    formatter: DisplayFormatter,
    onIntent: (ConverterIntent) -> Unit,
    copy: (String) -> Unit,
) {
    var picker by rememberSaveable { mutableStateOf<PickerTarget?>(null) }
    val from = state.from ?: return
    val to = state.to ?: return
    val resultText = state.result?.let(formatter::format)

    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(Dimens.spaceL), verticalArrangement = Arrangement.spacedBy(Dimens.spaceM)) {
            UnitSelector(
                label = stringResource(R.string.converter_from),
                unitName = stringResource(Strings.unitName(from.id)),
                unitSymbol = stringResource(Strings.unitSymbol(from.id)),
                onClick = { picker = PickerTarget.FROM },
                modifier = Modifier.testTag("from_unit"),
            )
            ConversionInputField(
                value = state.input,
                onValueChange = { onIntent(ConverterIntent.InputChanged(it)) },
                label = stringResource(R.string.converter_input_label),
                suffix = stringResource(Strings.unitSymbol(from.id)),
                errorText = if (state.inputInvalid) stringResource(R.string.converter_invalid_number) else null,
                onClear = { onIntent(ConverterIntent.Clear) },
                modifier = Modifier.testTag("converter_input"),
            )
        }
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        FilledTonalIconButton(onClick = { onIntent(ConverterIntent.Swap) }, modifier = Modifier.testTag("swap_units")) {
            Icon(AppIcons.SwapVert, contentDescription = stringResource(R.string.cd_swap_units))
        }
    }
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(Dimens.spaceL), verticalArrangement = Arrangement.spacedBy(Dimens.spaceM)) {
            UnitSelector(
                label = stringResource(R.string.converter_to),
                unitName = stringResource(Strings.unitName(to.id)),
                unitSymbol = stringResource(Strings.unitSymbol(to.id)),
                onClick = { picker = PickerTarget.TO },
                modifier = Modifier.testTag("to_unit"),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                val colors = CalculatorThemeExt.colors
                val text = when {
                    state.error != null -> stringResource(Strings.conversionError(state.error))
                    resultText != null -> "$resultText ${stringResource(Strings.unitSymbol(to.id))}"
                    else -> stringResource(R.string.converter_enter_value)
                }
                Text(
                    text = text,
                    style = if (resultText != null) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge,
                    color = when {
                        state.error != null -> colors.errorText
                        resultText != null -> colors.resultText
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("converter_result")
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
                if (resultText != null) {
                    IconButton(onClick = { copy(resultText) }) {
                        Icon(AppIcons.Copy, contentDescription = stringResource(R.string.cd_copy_result))
                    }
                }
            }
        }
    }
    if (state.showsApproximationNote) InfoNote(stringResource(R.string.converter_approximation_note))
    if (state.category == ConverterCategory.DATA) InfoNote(stringResource(R.string.converter_data_note))

    picker?.let { target ->
        ReusableBottomSheet(
            title = stringResource(R.string.converter_select_unit),
            onDismiss = { picker = null },
        ) {
            UnitList(
                units = state.units,
                selectedId = if (target == PickerTarget.FROM) from.id else to.id,
                onSelect = { id ->
                    onIntent(if (target == PickerTarget.FROM) ConverterIntent.SelectFrom(id) else ConverterIntent.SelectTo(id))
                    picker = null
                },
            )
        }
    }
}

@Composable
private fun UnitList(units: List<MeasurementUnit>, selectedId: String, onSelect: (String) -> Unit) {
    LazyColumn {
        var lastSystem: DataUnitSystem? = null
        units.forEach { unit ->
            val system = unit.system
            if (system != null && system != lastSystem) {
                lastSystem = system
                item(key = "header_${system.name}") {
                    SectionHeader(
                        stringResource(
                            when (system) {
                                DataUnitSystem.BASE -> R.string.data_group_base
                                DataUnitSystem.DECIMAL -> R.string.data_group_decimal
                                DataUnitSystem.BINARY -> R.string.data_group_binary
                            },
                        ),
                    )
                }
            }
            item(key = unit.id) {
                val symbol = stringResource(Strings.unitSymbol(unit.id))
                SelectableOptionRow(
                    text = stringResource(Strings.unitName(unit.id)),
                    supportingText = if (unit.isApproximate) "$symbol · ${stringResource(R.string.converter_approximate)}" else symbol,
                    selected = unit.id == selectedId,
                    onClick = { onSelect(unit.id) },
                )
            }
        }
    }
}

@Composable
private fun InfoNote(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spaceXs),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            AppIcons.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(Dimens.spaceS))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TipCalculatorContent(
    tip: TipState,
    formatter: DisplayFormatter,
    onIntent: (ConverterIntent) -> Unit,
    copy: (String) -> Unit,
) {
    ConversionInputField(
        value = tip.bill,
        onValueChange = { onIntent(ConverterIntent.BillChanged(it)) },
        label = stringResource(R.string.tip_bill_amount),
        errorText = if (tip.billInvalid) stringResource(R.string.converter_invalid_number) else null,
        onClear = { onIntent(ConverterIntent.BillChanged("")) },
        modifier = Modifier.testTag("tip_bill"),
    )
    Text(stringResource(R.string.tip_percentage), style = MaterialTheme.typography.titleSmall)
    TipPercentageSelector(
        presets = CalculateTipUseCase.PRESETS,
        selected = tip.presetPercent,
        customSelected = tip.isCustom,
        presetLabel = { formatter.percent(it) },
        customLabel = stringResource(R.string.tip_custom),
        onSelectPreset = { onIntent(ConverterIntent.PresetSelected(it)) },
        onSelectCustom = { onIntent(ConverterIntent.CustomSelected) },
    )
    if (tip.isCustom) {
        ConversionInputField(
            value = tip.customPercent,
            onValueChange = { onIntent(ConverterIntent.CustomPercentChanged(it)) },
            label = stringResource(R.string.tip_custom_label),
            suffix = stringResource(R.string.label_percent),
            errorText = if (tip.percentInvalid) stringResource(R.string.converter_invalid_number) else null,
            modifier = Modifier.testTag("tip_custom"),
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.tip_people), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = { onIntent(ConverterIntent.PeopleChanged(tip.people - 1)) },
            enabled = tip.people > 1,
        ) { Icon(AppIcons.Remove, contentDescription = stringResource(R.string.cd_decrease_people)) }
        Text(
            pluralStringResource(R.plurals.tip_people_count, tip.people, tip.people),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = Dimens.spaceM).widthIn(min = 72.dp).testTag("tip_people"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        FilledTonalIconButton(
            onClick = { onIntent(ConverterIntent.PeopleChanged(tip.people + 1)) },
            enabled = tip.people < CalculateTipUseCase.MAX_PEOPLE,
        ) { Icon(AppIcons.Add, contentDescription = stringResource(R.string.cd_increase_people)) }
    }
    val result = tip.result
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            Modifier.padding(Dimens.spaceL).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            if (result == null) {
                Text(stringResource(R.string.converter_enter_value), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                TipRow(stringResource(R.string.tip_amount), formatter.money(result.tipAmount))
                TipRow(stringResource(R.string.tip_total), formatter.money(result.total))
                TipRow(stringResource(R.string.tip_per_person), formatter.money(result.tipPerPerson))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TipRow(
                        stringResource(R.string.tip_total_per_person),
                        formatter.money(result.totalPerPerson),
                        emphasized = true,
                        modifier = Modifier.weight(1f).testTag("tip_total_per_person"),
                    )
                    IconButton(onClick = { copy(formatter.money(result.totalPerPerson)) }) {
                        Icon(AppIcons.Copy, contentDescription = stringResource(R.string.cd_copy_result))
                    }
                }
            }
        }
    }
}

@Composable
private fun TipRow(label: String, value: String, modifier: Modifier = Modifier, emphasized: Boolean = false) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            value,
            style = if (emphasized) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            color = if (emphasized) CalculatorThemeExt.colors.resultText else MaterialTheme.colorScheme.onSurface,
        )
    }
}
