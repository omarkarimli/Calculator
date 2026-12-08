package com.omarkarimli.calculator.domain.usecase.settings

import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.repository.LocaleApplier
import com.omarkarimli.calculator.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePreferencesUseCase @Inject constructor(private val repository: PreferencesRepository) {
    operator fun invoke(): Flow<UserPreferences> = repository.preferences
}

class SetThemeModeUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}

class SetLanguageUseCase @Inject constructor(
    private val repository: PreferencesRepository,
    private val localeApplier: LocaleApplier,
) {
    suspend operator fun invoke(language: AppLanguage) {
        repository.setLanguage(language)
        localeApplier.apply(language)
    }
}

class SetHapticsEnabledUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(enabled: Boolean) = repository.setHapticsEnabled(enabled)
}

class SetSoundEnabledUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(enabled: Boolean) = repository.setSoundEnabled(enabled)
}

class SetDecimalPrecisionUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(digits: Int) = repository.setDecimalPrecision(
        digits.coerceIn(UserPreferences.MIN_PRECISION, UserPreferences.MAX_PRECISION),
    )
}

class SetAngleModeUseCase @Inject constructor(private val repository: PreferencesRepository) {
    suspend operator fun invoke(mode: AngleMode) = repository.setAngleMode(mode)
}
