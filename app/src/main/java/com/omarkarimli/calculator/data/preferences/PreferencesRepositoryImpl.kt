package com.omarkarimli.calculator.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import com.omarkarimli.calculator.domain.repository.MemoryRepository
import com.omarkarimli.calculator.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private object Keys {
    val THEME = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val HAPTICS = booleanPreferencesKey("haptics_enabled")
    val SOUND = booleanPreferencesKey("sound_enabled")
    val PRECISION = intPreferencesKey("decimal_precision")
    val ANGLE = stringPreferencesKey("angle_mode")
    val MEMORY = doublePreferencesKey("memory_value")
}

private fun DataStore<Preferences>.safeData(): Flow<Preferences> =
    data.catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.safeData().map { p ->
        UserPreferences(
            themeMode = enumOrDefault(p[Keys.THEME], ThemeMode.SYSTEM),
            language = AppLanguage.fromTag(p[Keys.LANGUAGE]),
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            soundEnabled = p[Keys.SOUND] ?: false,
            decimalPrecision = p[Keys.PRECISION] ?: UserPreferences.DEFAULT_PRECISION,
            angleMode = enumOrDefault(p[Keys.ANGLE], AngleMode.DEG),
        )
    }.distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) { dataStore.edit { it[Keys.THEME] = mode.name } }
    override suspend fun setLanguage(language: AppLanguage) { dataStore.edit { it[Keys.LANGUAGE] = language.tag } }
    override suspend fun setHapticsEnabled(enabled: Boolean) { dataStore.edit { it[Keys.HAPTICS] = enabled } }
    override suspend fun setSoundEnabled(enabled: Boolean) { dataStore.edit { it[Keys.SOUND] = enabled } }
    override suspend fun setDecimalPrecision(digits: Int) { dataStore.edit { it[Keys.PRECISION] = digits } }
    override suspend fun setAngleMode(mode: AngleMode) { dataStore.edit { it[Keys.ANGLE] = mode.name } }
}

/** Memory register persisted in DataStore, so it survives navigation and app restarts. */
@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : MemoryRepository {

    override val memory: Flow<Double?> = dataStore.safeData().map { it[Keys.MEMORY] }.distinctUntilChanged()

    override suspend fun current(): Double? = memory.first()

    override suspend fun set(value: Double?) {
        dataStore.edit { if (value == null) it.remove(Keys.MEMORY) else it[Keys.MEMORY] = value }
    }
}
