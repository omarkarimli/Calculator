package com.omarkarimli.calculator.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.presentation.theme.CalculatorThemeExt
import com.omarkarimli.calculator.presentation.theme.Dimens

/** One saved calculation. Tapping reuses the expression; the menu offers the other actions. */
@Composable
fun HistoryItem(
    expression: String,
    result: String,
    time: String,
    onClick: () -> Unit,
    onUseResult: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val colors = CalculatorThemeExt.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.history_use_expression), onClick = onClick)
                .padding(start = Dimens.spaceL, top = Dimens.spaceM, bottom = Dimens.spaceM, end = Dimens.spaceXs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(
                    text = expression,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "= $result",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.expressionText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = time, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(AppIcons.MoreVert, contentDescription = stringResource(R.string.cd_more_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.history_use_expression)) },
                        onClick = { menuOpen = false; onClick() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.history_use_result)) },
                        onClick = { menuOpen = false; onUseResult() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.history_copy_result)) },
                        leadingIcon = { Icon(AppIcons.Copy, contentDescription = null) },
                        onClick = { menuOpen = false; onCopy() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.history_delete)) },
                        leadingIcon = { Icon(AppIcons.Delete, contentDescription = null) },
                        onClick = { menuOpen = false; onDelete() },
                    )
                }
            }
        }
    }
}

/** Selectable pill for a converter category. */
@Composable
fun ConverterCategoryItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CalculatorThemeExt.colors
    val container by animateColorAsState(if (selected) colors.equalsKey else colors.numberKey, label = "chip")
    val content = if (selected) colors.onEqualsKey else colors.onNumberKey
    Surface(
        modifier = modifier
            .heightIn(min = Dimens.keyMinTouchTarget)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content,
    ) {
        Box(Modifier.padding(horizontal = Dimens.spaceL, vertical = Dimens.spaceM), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Shows the chosen unit; tapping opens the unit picker. */
@Composable
fun UnitSelector(
    label: String,
    unitName: String,
    unitSymbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.DropdownList, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = "$label: $unitName" },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimens.spaceL, vertical = Dimens.spaceS),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "$unitName ($unitSymbol)",
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(AppIcons.ArrowDropDown, contentDescription = null)
        }
    }
}

/** Decimal input with clear button, optional unit suffix and validation message. */
@Composable
fun ConversionInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    errorText: String? = null,
    onClear: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Done,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it) } },
        suffix = suffix?.let { { Text(it) } },
        trailingIcon = if (onClear != null && value.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(AppIcons.Close, contentDescription = stringResource(R.string.cd_clear_input))
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        shape = MaterialTheme.shapes.medium,
        textStyle = MaterialTheme.typography.headlineSmall,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Tip percentage presets plus a "custom" option. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TipPercentageSelector(
    presets: List<Int>,
    selected: Int?,
    customSelected: Boolean,
    presetLabel: (Int) -> String,
    customLabel: String,
    onSelectPreset: (Int) -> Unit,
    onSelectCustom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
    ) {
        presets.forEach { percent ->
            ConverterCategoryItem(
                label = presetLabel(percent),
                selected = !customSelected && selected == percent,
                onClick = { onSelectPreset(percent) },
            )
        }
        ConverterCategoryItem(label = customLabel, selected = customSelected, onClick = onSelectCustom)
    }
}
