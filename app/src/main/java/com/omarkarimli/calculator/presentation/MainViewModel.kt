package com.omarkarimli.calculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.usecase.settings.ObservePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** App-wide preferences (theme, language) for the activity. Null until loaded. */
@HiltViewModel
class MainViewModel @Inject constructor(
    observePreferences: ObservePreferencesUseCase,
) : ViewModel() {
    val preferences: StateFlow<UserPreferences?> =
        observePreferences().stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
