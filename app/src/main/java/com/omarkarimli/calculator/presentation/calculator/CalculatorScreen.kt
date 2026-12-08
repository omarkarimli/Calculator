package com.omarkarimli.calculator.presentation.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.os.ConfigurationCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.engine.Symbols
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.presentation.components.AppIcons
import com.omarkarimli.calculator.presentation.components.CalculatorDisplay
import com.omarkarimli.calculator.presentation.components.CustomTopBar
import com.omarkarimli.calculator.presentation.components.IconKey
import com.omarkarimli.calculator.presentation.components.KeyStyle
import com.omarkarimli.calculator.presentation.components.MemoryButton
import com.omarkarimli.calculator.presentation.components.NumberButton
import com.omarkarimli.calculator.presentation.components.OperatorButton
import com.omarkarimli.calculator.presentation.components.ScientificFunctionButton
import com.omarkarimli.calculator.presentation.theme.CalculatorThemeExt
import com.omarkarimli.calculator.presentation.theme.Dimens
import com.omarkarimli.calculator.presentation.util.DisplayFormatter
import com.omarkarimli.calculator.presentation.util.Strings
import com.omarkarimli.calculator.presentation.util.functionLabels
import com.omarkarimli.calculator.presentation.util.rememberKeyFeedback
import java.util.Locale

@Composable
fun CalculatorRoute(
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    historySelection: String? = null,
    onHistorySelectionConsumed: () -> Unit = {},
    viewModel: CalculatorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(historySelection) {
        if (historySelection != null) {
            viewModel.onIntent(CalculatorIntent.LoadExpression(historySelection))
            onHistorySelectionConsumed()
        }
    }
    val snackbar = remember { SnackbarHostState() }
    val memoryMessage = stringResource(R.string.error_memory_needs_value)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CalculatorEffect.MemoryNeedsValue -> snackbar.showSnackbar(memoryMessage)
            }
        }
    }
    CalculatorScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenHistory = onOpenHistory,
        onOpenConverter = onOpenConverter,
        onOpenSettings = onOpenSettings,
        snackbarHostState = snackbar,
    )
}

@Composable
fun currentLocale(): Locale =
    ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()

/** Stateless calculator screen; adapts between portrait, landscape and large screens. */
@Composable
fun CalculatorScreen(
    state: CalculatorState,
    onIntent: (CalculatorIntent) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val feedback = rememberKeyFeedback(state.hapticsEnabled, state.soundEnabled)
    val dispatch: (CalculatorIntent) -> Unit = { feedback.click(); onIntent(it) }
    val dispatchLong: (CalculatorIntent) -> Unit = { feedback.longPress(); onIntent(it) }
    val locale = currentLocale()
    val labels = functionLabels()
    val formatter = remember(locale, labels) { DisplayFormatter(locale, labels) }

    val displayExpression = remember(state.expression, formatter) { formatter.format(state.expression) }
    val displayPrevious = remember(state.previousExpression, formatter) { state.previousExpression?.let(formatter::format) }
    val resultText = when {
        state.error != null -> stringResource(Strings.error(state.error))
        state.preview != null -> formatter.format(state.preview)
        else -> null
    }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Scaffold(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { handleHardwareKey(it, onIntent) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("calculator_root"),
        ) {
            val landscape = maxWidth > maxHeight * 1.15f
            val topBar: @Composable () -> Unit = {
                CalculatorTopBar(onOpenHistory, onOpenConverter, onOpenSettings)
            }
            val display: @Composable (Modifier, Boolean) -> Unit = { mod, compact ->
                CalculatorDisplay(
                    previousExpression = displayPrevious,
                    expression = displayExpression,
                    result = resultText,
                    isError = state.error != null,
                    expressionLabel = stringResource(R.string.cd_expression),
                    resultLabel = stringResource(R.string.cd_result),
                    compact = compact,
                    modifier = mod.padding(horizontal = Dimens.spaceXl),
                )
            }
            val mainRows = mainKeys(formatter.decimalSeparator, state.hasMemory)
            val sciRows = scientificKeys(state.angleMode)

            if (landscape) {
                LandscapeLayout(maxWidth, maxHeight, topBar, display, state, mainRows, sciRows, dispatch, dispatchLong)
            } else {
                PortraitLayout(maxWidth, maxHeight, topBar, display, state, mainRows, sciRows, dispatch, dispatchLong, onIntent)
            }
        }
    }
}

@Composable
private fun PortraitLayout(
    maxWidth: Dp,
    maxHeight: Dp,
    topBar: @Composable () -> Unit,
    display: @Composable (Modifier, Boolean) -> Unit,
    state: CalculatorState,
    mainRows: List<List<KeySpec>>,
    sciRows: List<List<KeySpec>>,
    dispatch: (CalculatorIntent) -> Unit,
    dispatchLong: (CalculatorIntent) -> Unit,
    onIntent: (CalculatorIntent) -> Unit,
) {
    val sidePadding = Dimens.spaceL
    val keypadWidth = min(maxWidth - sidePadding * 2, Dimens.keypadMaxWidthPortrait)
    val gap = (keypadWidth * 0.035f).coerceIn(Dimens.keyGapMin, Dimens.keyGapMax)
    val cell = ((keypadWidth - gap * 3) / 4).coerceAtMost(Dimens.keyMaxSize)
    // Five rows of round keys plus the shorter memory row, which is always shown.
    val mainIdeal = cell * (5 + MEMORY_ROW_WEIGHT) + gap * 5

    val fixed = Dimens.topBarHeight + Dimens.controlRowHeight + Dimens.displayMinHeight + Dimens.spaceL
    val available = (maxHeight - fixed).coerceAtLeast(0.dp)
    val sciRowHeight = (cell * 0.5f).coerceIn(Dimens.scientificKeyMinHeight, Dimens.scientificKeyMaxHeight)
    val sciGap = gap * 0.6f
    val sciIdeal = sciRowHeight * sciRows.size + sciGap * (sciRows.size - 1)
    // On short screens the scientific panel takes at most half of the keypad area.
    val sciHeight = if (state.scientificExpanded) minOf(sciIdeal, available * 0.5f) else 0.dp
    val mainTarget = minOf(mainIdeal, available - sciHeight - if (state.scientificExpanded) gap else 0.dp)
    val mainHeight by animateDpAsState(mainTarget.coerceAtLeast(0.dp), label = "keypadHeight")

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        topBar()
        display(Modifier.weight(1f).fillMaxWidth(), false)
        ControlRow(
            state = state,
            showScientificToggle = true,
            onToggleScientific = { onIntent(CalculatorIntent.ToggleScientific) },
            onToggleAngle = { dispatch(CalculatorIntent.ToggleAngleMode) },
            modifier = Modifier.width(keypadWidth),
        )
        AnimatedVisibility(
            visible = state.scientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                KeyGrid(sciRows, sciGap, dispatch, dispatchLong, Modifier.width(keypadWidth).height(sciHeight))
                Spacer(Modifier.height(gap))
            }
        }
        KeyGrid(mainRows, gap, dispatch, dispatchLong, Modifier.width(keypadWidth).height(mainHeight))
        Spacer(Modifier.height(Dimens.spaceL))
    }
}

@Composable
private fun LandscapeLayout(
    maxWidth: Dp,
    maxHeight: Dp,
    topBar: @Composable () -> Unit,
    display: @Composable (Modifier, Boolean) -> Unit,
    state: CalculatorState,
    mainRows: List<List<KeySpec>>,
    sciRows: List<List<KeySpec>>,
    dispatch: (CalculatorIntent) -> Unit,
    dispatchLong: (CalculatorIntent) -> Unit,
) {
    val gap = (maxHeight * 0.02f).coerceIn(4.dp, Dimens.keyGapMax)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.spaceL, vertical = Dimens.spaceS),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceL),
    ) {
        Column(Modifier.weight(0.9f).fillMaxHeight()) {
            topBar()
            display(Modifier.weight(1f).fillMaxWidth(), true)
            ControlRow(state, showScientificToggle = false, onToggleScientific = {}, onToggleAngle = {
                dispatch(CalculatorIntent.ToggleAngleMode)
            })
        }
        // Keep the keypad proportions sensible on very wide screens.
        val keypadWidth = min(maxWidth * 0.62f, maxHeight * 2.6f)
        Row(
            modifier = Modifier.width(keypadWidth).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(gap * 2),
        ) {
            KeyGrid(sciRows, gap, dispatch, dispatchLong, Modifier.weight(1.25f).fillMaxHeight())
            KeyGrid(mainRows, gap, dispatch, dispatchLong, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/** Rows of keys that share the available space by weight, so buttons resize with the screen. */
@Composable
fun KeyGrid(
    rows: List<List<KeySpec>>,
    gap: Dp,
    onIntent: (CalculatorIntent) -> Unit,
    onLongIntent: (CalculatorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            val isMemoryRow = row.all { it.style == KeyStyle.MEMORY }
            Row(
                Modifier.weight(if (isMemoryRow) MEMORY_ROW_WEIGHT else 1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                row.forEach { key ->
                    Key(key, onIntent, onLongIntent, Modifier.weight(1f).fillMaxHeight().testTag("key_${key.id}"))
                }
            }
        }
    }
}

@Composable
private fun Key(
    key: KeySpec,
    onIntent: (CalculatorIntent) -> Unit,
    onLongIntent: (CalculatorIntent) -> Unit,
    modifier: Modifier,
) {
    val onClick = { onIntent(key.intent) }
    val onLong = key.longPressIntent?.let { { onLongIntent(it) } }
    when {
        key.icon != null -> IconKey(key.icon, key.description, onClick, modifier, key.style, onLong)
        key.style == KeyStyle.NUMBER -> NumberButton(key.label, key.description, onClick, modifier)
        key.style == KeyStyle.MEMORY -> MemoryButton(key.label, key.description, onClick, modifier, key.enabled)
        key.style == KeyStyle.FUNCTION -> ScientificFunctionButton(key.label, key.description, onClick, modifier, key.selected)
        else -> OperatorButton(key.label, key.description, onClick, modifier, key.style, onLong)
    }
}

@Composable
private fun CalculatorTopBar(onOpenHistory: () -> Unit, onOpenConverter: () -> Unit, onOpenSettings: () -> Unit) {
    CustomTopBar(
        navigationIcon = {
            IconButton(onClick = onOpenHistory, modifier = Modifier.testTag("open_history")) {
                Icon(AppIcons.History, contentDescription = stringResource(R.string.cd_history))
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXs)
            ) {
                IconButton(onClick = onOpenConverter, modifier = Modifier.testTag("menu_converter")) {
                    Icon(AppIcons.Convert, contentDescription = stringResource(R.string.menu_unit_converter))
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(AppIcons.Settings, contentDescription = stringResource(R.string.menu_settings))
                }
            }
        },
    )
}

/** Scientific toggle (chevron), active angle mode and memory indicator. */
@Composable
private fun ControlRow(
    state: CalculatorState,
    showScientificToggle: Boolean,
    onToggleScientific: () -> Unit,
    onToggleAngle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CalculatorThemeExt.colors
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.controlRowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showScientificToggle) {
            IconButton(onClick = onToggleScientific, modifier = Modifier.testTag("toggle_scientific")) {
                Icon(
                    if (state.scientificExpanded) AppIcons.UnfoldLess else AppIcons.UnfoldMore,
                    contentDescription = stringResource(
                        if (state.scientificExpanded) R.string.cd_collapse_scientific else R.string.cd_expand_scientific,
                    ),
                    tint = colors.secondaryText,
                )
            }
        }
        val angleCd = stringResource(if (state.angleMode == AngleMode.DEG) R.string.cd_angle_mode_deg else R.string.cd_angle_mode_rad)
        TextButton(onClick = onToggleAngle, modifier = Modifier.semantics { contentDescription = angleCd }) {
            Text(
                stringResource(if (state.angleMode == AngleMode.DEG) R.string.key_deg else R.string.key_rad),
                style = MaterialTheme.typography.labelLarge,
                color = colors.resultText,
            )
        }
        Spacer(Modifier.weight(1f))
        if (state.hasMemory) {
            val memoryCd = stringResource(R.string.cd_memory_indicator)
            Text(
                text = stringResource(R.string.key_memory_indicator),
                style = MaterialTheme.typography.labelLarge,
                color = colors.resultText,
                modifier = Modifier
                    .padding(horizontal = Dimens.spaceM)
                    .widthIn(min = 24.dp)
                    .semantics { contentDescription = memoryCd },
            )
        }
    }
}

/** Hardware keyboard support: digits, operators, Enter, Backspace, Escape and Delete. */
private fun handleHardwareKey(event: KeyEvent, onIntent: (CalculatorIntent) -> Unit): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val intent: CalculatorIntent? = when (event.key) {
        Key.Enter, Key.NumPadEnter, Key.NumPadEquals -> CalculatorIntent.Evaluate
        Key.Backspace -> CalculatorIntent.Edit(EditAction.Backspace)
        Key.Escape -> CalculatorIntent.Edit(EditAction.ClearAll)
        Key.Delete -> CalculatorIntent.Edit(EditAction.ClearEntry)
        else -> when (val c = event.utf16CodePoint.toChar()) {
            in '0'..'9' -> CalculatorIntent.Edit(EditAction.Digit(c))
            '.', ',' -> CalculatorIntent.Edit(EditAction.Decimal)
            '+' -> CalculatorIntent.Edit(EditAction.Operator(Symbols.PLUS))
            '-' -> CalculatorIntent.Edit(EditAction.Operator(Symbols.MINUS))
            '*', 'x', 'X' -> CalculatorIntent.Edit(EditAction.Operator(Symbols.TIMES))
            '/' -> CalculatorIntent.Edit(EditAction.Operator(Symbols.DIVIDE))
            '^' -> CalculatorIntent.Edit(EditAction.Operator(Symbols.POWER))
            '(' -> CalculatorIntent.Edit(EditAction.OpenParenthesis)
            ')' -> CalculatorIntent.Edit(EditAction.CloseParenthesis)
            '%' -> CalculatorIntent.Edit(EditAction.Postfix(Symbols.PERCENT))
            '!' -> CalculatorIntent.Edit(EditAction.Postfix(Symbols.FACTORIAL))
            '=' -> CalculatorIntent.Evaluate
            else -> null
        }
    }
    intent?.let(onIntent)
    return intent != null
}

/** The memory row (MC, MR, M+, M−, MS) is shorter than the other key rows. */
private const val MEMORY_ROW_WEIGHT = 0.55f
