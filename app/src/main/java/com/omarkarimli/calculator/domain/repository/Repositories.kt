package com.omarkarimli.calculator.domain.repository

import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.HistoryItem
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistory(): Flow<List<HistoryItem>>
    suspend fun add(expression: String, result: String, timestamp: Long): Long
    suspend fun restore(item: HistoryItem)
    suspend fun delete(id: Long)
    suspend fun clear()
}

/** Calculator memory register (MC / MR / M+ / M− / MS). A null value means memory is empty. */
interface MemoryRepository {
    val memory: Flow<Double?>
    suspend fun current(): Double?
    suspend fun set(value: Double?)
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setDecimalPrecision(digits: Int)
    suspend fun setAngleMode(mode: AngleMode)
}

/** Applies the chosen app language to the running app (implemented by the platform layer). */
interface LocaleApplier {
    fun apply(language: AppLanguage)
}
