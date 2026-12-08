package com.omarkarimli.calculator.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Languages the app is translated into. [SYSTEM] follows the device language. */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    AZERBAIJANI("az"),
    RUSSIAN("ru");

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val decimalPrecision: Int = DEFAULT_PRECISION,
    val angleMode: AngleMode = AngleMode.DEG,
) {
    companion object {
        const val DEFAULT_PRECISION = 10
        const val MIN_PRECISION = 2
        const val MAX_PRECISION = 14
        val PRECISION_OPTIONS = listOf(2, 4, 6, 8, 10, 12, 14)
    }
}
