package com.omarkarimli.calculator.presentation.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.presentation.components.BackButton
import com.omarkarimli.calculator.presentation.components.CustomTopBar
import com.omarkarimli.calculator.presentation.components.PreferenceRow
import com.omarkarimli.calculator.presentation.components.ReusableBottomSheet
import com.omarkarimli.calculator.presentation.components.ReusableDialog
import com.omarkarimli.calculator.presentation.components.SectionHeader
import com.omarkarimli.calculator.presentation.components.SelectableOptionRow
import com.omarkarimli.calculator.presentation.theme.Dimens
import com.omarkarimli.calculator.presentation.util.Strings

private enum class SettingsSheet { LANGUAGE, THEME, PRECISION, ANGLE }

@Composable
fun SettingsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val cleared = stringResource(R.string.settings_history_cleared)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { if (it == SettingsEffect.HistoryCleared) snackbar.showSnackbar(cleared) }
    }
    SettingsScreen(state, viewModel::onIntent, onBack, snackbar)
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var sheet by rememberSaveable { mutableStateOf<SettingsSheet?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val prefs = state.preferences

    Scaffold(
        topBar = {
            CustomTopBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
                title = stringResource(R.string.title_settings),
                navigationIcon = { BackButton(onBack) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = Dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                SectionHeader(stringResource(R.string.settings_section_general))
                PreferenceRow(
                    title = stringResource(R.string.settings_language),
                    summary = stringResource(Strings.language(prefs.language)),
                    onClick = { sheet = SettingsSheet.LANGUAGE },
                    modifier = Modifier.testTag("setting_language"),
                )
                PreferenceRow(
                    title = stringResource(R.string.settings_theme),
                    summary = stringResource(Strings.theme(prefs.themeMode)),
                    onClick = { sheet = SettingsSheet.THEME },
                )
                PreferenceRow(
                    title = stringResource(R.string.settings_haptics),
                    summary = stringResource(R.string.settings_haptics_summary),
                    onClick = { onIntent(SettingsIntent.SetHaptics(!prefs.hapticsEnabled)) },
                    role = Role.Switch,
                    trailing = { Switch(checked = prefs.hapticsEnabled, onCheckedChange = null) },
                )
                PreferenceRow(
                    title = stringResource(R.string.settings_sound),
                    summary = stringResource(R.string.settings_sound_summary),
                    onClick = { onIntent(SettingsIntent.SetSound(!prefs.soundEnabled)) },
                    role = Role.Switch,
                    trailing = { Switch(checked = prefs.soundEnabled, onCheckedChange = null) },
                )
                HorizontalDivider(Modifier.padding(top = Dimens.spaceS))
                SectionHeader(stringResource(R.string.settings_section_calculator))
                PreferenceRow(
                    title = stringResource(R.string.settings_precision),
                    summary = pluralStringResource(R.plurals.precision_digits, prefs.decimalPrecision, prefs.decimalPrecision),
                    onClick = { sheet = SettingsSheet.PRECISION },
                )
                PreferenceRow(
                    title = stringResource(R.string.settings_angle_unit),
                    summary = stringResource(angleLabel(prefs.angleMode)),
                    onClick = { sheet = SettingsSheet.ANGLE },
                )
                HorizontalDivider(Modifier.padding(top = Dimens.spaceS))
                SectionHeader(stringResource(R.string.settings_section_data))
                PreferenceRow(
                    title = stringResource(R.string.settings_clear_history),
                    summary = if (state.historyCount == 0) {
                        stringResource(R.string.history_empty_title)
                    } else {
                        pluralStringResource(R.plurals.history_count, state.historyCount, state.historyCount)
                    },
                    onClick = if (state.historyCount > 0) ({ confirmClear = true }) else null,
                )
            }
        }
    }

    when (sheet) {
        SettingsSheet.LANGUAGE -> ReusableBottomSheet(stringResource(R.string.settings_language), { sheet = null }) {
            AppLanguage.entries.forEach { language ->
                SelectableOptionRow(
                    text = stringResource(Strings.language(language)),
                    selected = prefs.language == language,
                    onClick = { sheet = null; onIntent(SettingsIntent.SetLanguage(language)) },
                )
            }
        }
        SettingsSheet.THEME -> ReusableBottomSheet(stringResource(R.string.settings_theme), { sheet = null }) {
            ThemeMode.entries.forEach { mode ->
                SelectableOptionRow(
                    text = stringResource(Strings.theme(mode)),
                    selected = prefs.themeMode == mode,
                    onClick = { sheet = null; onIntent(SettingsIntent.SetTheme(mode)) },
                )
            }
        }
        SettingsSheet.PRECISION -> ReusableBottomSheet(stringResource(R.string.settings_precision), { sheet = null }) {
            UserPreferences.PRECISION_OPTIONS.forEach { digits ->
                SelectableOptionRow(
                    text = pluralStringResource(R.plurals.precision_digits, digits, digits),
                    selected = prefs.decimalPrecision == digits,
                    onClick = { sheet = null; onIntent(SettingsIntent.SetPrecision(digits)) },
                )
            }
        }
        SettingsSheet.ANGLE -> ReusableBottomSheet(stringResource(R.string.settings_angle_unit), { sheet = null }) {
            AngleMode.entries.forEach { mode ->
                SelectableOptionRow(
                    text = stringResource(angleLabel(mode)),
                    selected = prefs.angleMode == mode,
                    onClick = { sheet = null; onIntent(SettingsIntent.SetAngle(mode)) },
                )
            }
        }
        null -> Unit
    }

    if (confirmClear) {
        ReusableDialog(
            title = stringResource(R.string.history_clear_dialog_title),
            message = pluralStringResource(R.plurals.history_clear_dialog_message, state.historyCount, state.historyCount),
            confirmLabel = stringResource(R.string.history_clear_all),
            onConfirm = { confirmClear = false; onIntent(SettingsIntent.ClearHistory) },
            onDismiss = { confirmClear = false },
            destructive = true,
        )
    }
}

private fun angleLabel(mode: AngleMode) = when (mode) {
    AngleMode.DEG -> R.string.angle_degrees
    AngleMode.RAD -> R.string.angle_radians
}
