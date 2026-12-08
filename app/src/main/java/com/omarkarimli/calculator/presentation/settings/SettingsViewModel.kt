package com.omarkarimli.calculator.presentation.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.usecase.history.ClearHistoryUseCase
import com.omarkarimli.calculator.domain.usecase.history.ObserveHistoryUseCase
import com.omarkarimli.calculator.domain.usecase.settings.ObservePreferencesUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetAngleModeUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetDecimalPrecisionUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetHapticsEnabledUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetLanguageUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetSoundEnabledUseCase
import com.omarkarimli.calculator.domain.usecase.settings.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class SettingsState(
    val preferences: UserPreferences = UserPreferences(),
    val historyCount: Int = 0,
)

sealed interface SettingsIntent {
    data class SetTheme(val mode: ThemeMode) : SettingsIntent
    data class SetLanguage(val language: AppLanguage) : SettingsIntent
    data class SetHaptics(val enabled: Boolean) : SettingsIntent
    data class SetSound(val enabled: Boolean) : SettingsIntent
    data class SetPrecision(val digits: Int) : SettingsIntent
    data class SetAngle(val mode: AngleMode) : SettingsIntent
    data object ClearHistory : SettingsIntent
}

sealed interface SettingsEffect {
    data object HistoryCleared : SettingsEffect
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observePreferences: ObservePreferencesUseCase,
    observeHistory: ObserveHistoryUseCase,
    private val setTheme: SetThemeModeUseCase,
    private val setLanguage: SetLanguageUseCase,
    private val setHaptics: SetHapticsEnabledUseCase,
    private val setSound: SetSoundEnabledUseCase,
    private val setPrecision: SetDecimalPrecisionUseCase,
    private val setAngle: SetAngleModeUseCase,
    private val clearHistory: ClearHistoryUseCase,
) : ViewModel() {

    val state: StateFlow<SettingsState> =
        combine(observePreferences(), observeHistory().map { it.size }) { prefs, count ->
            SettingsState(prefs, count)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    fun onIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.SetTheme -> setTheme(intent.mode)
                is SettingsIntent.SetLanguage -> setLanguage(intent.language)
                is SettingsIntent.SetHaptics -> setHaptics(intent.enabled)
                is SettingsIntent.SetSound -> setSound(intent.enabled)
                is SettingsIntent.SetPrecision -> setPrecision(intent.digits)
                is SettingsIntent.SetAngle -> setAngle(intent.mode)
                SettingsIntent.ClearHistory -> {
                    clearHistory()
                    _effects.send(SettingsEffect.HistoryCleared)
                }
            }
        }
    }
}
