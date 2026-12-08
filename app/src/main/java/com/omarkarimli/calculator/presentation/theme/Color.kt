package com.omarkarimli.calculator.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colours specific to the calculator keypad and display, taken from the reference design. */
@Immutable
data class CalculatorColors(
    val numberKey: Color,
    val onNumberKey: Color,
    val operatorKey: Color,
    val onOperatorKey: Color,
    val clearKey: Color,
    val onClearKey: Color,
    val equalsKey: Color,
    val onEqualsKey: Color,
    val functionKey: Color,
    val onFunctionKey: Color,
    val expressionText: Color,
    val resultText: Color,
    val errorText: Color,
    val secondaryText: Color,
)

val LightCalculatorColors = CalculatorColors(
    numberKey = Color(0xFFDCE2F9),
    onNumberKey = Color(0xFF2B3045),
    operatorKey = Color(0xFFCDF1DC),
    onOperatorKey = Color(0xFF1F4A38),
    clearKey = Color(0xFFADC4FA),
    onClearKey = Color(0xFF15295A),
    equalsKey = Color(0xFF006C4C),
    onEqualsKey = Color(0xFFFFFFFF),
    functionKey = Color(0xFFECEEF9),
    onFunctionKey = Color(0xFF3F4458),
    expressionText = Color(0xFF2B3045),
    resultText = Color(0xFF006C4C),
    errorText = Color(0xFFBA1A1A),
    secondaryText = Color(0xFF70758A),
)

val DarkCalculatorColors = CalculatorColors(
    numberKey = Color(0xFF2B3142),
    onNumberKey = Color(0xFFDCE2F9),
    operatorKey = Color(0xFF21473A),
    onOperatorKey = Color(0xFFB4F0D3),
    clearKey = Color(0xFF3A4D84),
    onClearKey = Color(0xFFDCE4FF),
    equalsKey = Color(0xFF6BDBAA),
    onEqualsKey = Color(0xFF00382A),
    functionKey = Color(0xFF1F2331),
    onFunctionKey = Color(0xFFC5C7D8),
    expressionText = Color(0xFFE3E2EA),
    resultText = Color(0xFF6BDBAA),
    errorText = Color(0xFFFFB4AB),
    secondaryText = Color(0xFF9A9EB2),
)

val LocalCalculatorColors = staticCompositionLocalOf { LightCalculatorColors }

internal val LightBackground = Color(0xFFFAF8FF)
internal val LightSurfaceContainer = Color(0xFFEEEFF9)
internal val DarkBackground = Color(0xFF111318)
internal val DarkSurfaceContainer = Color(0xFF1D2028)
