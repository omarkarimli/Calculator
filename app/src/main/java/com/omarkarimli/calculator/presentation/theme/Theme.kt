package com.omarkarimli.calculator.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3F5AA9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE2F9),
    onPrimaryContainer = Color(0xFF15295A),
    secondary = Color(0xFF006C4C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDF1DC),
    onSecondaryContainer = Color(0xFF1F4A38),
    tertiary = Color(0xFF5B5D72),
    background = LightBackground,
    onBackground = Color(0xFF1B1B21),
    surface = LightBackground,
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE2E1EC),
    onSurfaceVariant = Color(0xFF45464F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F3FC),
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = Color(0xFFE8E9F4),
    surfaceContainerHighest = Color(0xFFE2E3EE),
    outline = Color(0xFF767680),
    outlineVariant = Color(0xFFC6C5D0),
    error = Color(0xFFBA1A1A),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB4C5FF),
    onPrimary = Color(0xFF15295A),
    primaryContainer = Color(0xFF2B3142),
    onPrimaryContainer = Color(0xFFDCE2F9),
    secondary = Color(0xFF6BDBAA),
    onSecondary = Color(0xFF00382A),
    secondaryContainer = Color(0xFF21473A),
    onSecondaryContainer = Color(0xFFB4F0D3),
    tertiary = Color(0xFFC3C4DD),
    background = DarkBackground,
    onBackground = Color(0xFFE3E2EA),
    surface = DarkBackground,
    onSurface = Color(0xFFE3E2EA),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C5D0),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191B21),
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF272A33),
    surfaceContainerHighest = Color(0xFF32353E),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF45464F),
    error = Color(0xFFFFB4AB),
)

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCalculatorColors provides if (darkTheme) DarkCalculatorColors else LightCalculatorColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}

/** Shortcut for the calculator-specific palette. */
object CalculatorThemeExt {
    val colors: CalculatorColors
        @Composable get() = LocalCalculatorColors.current
}
