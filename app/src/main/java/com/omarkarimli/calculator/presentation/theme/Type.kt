package com.omarkarimli.calculator.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Default = Typography()

val Typography = Typography(
    displayLarge = Default.displayLarge.copy(fontWeight = FontWeight.Normal),
    headlineMedium = Default.headlineMedium.copy(fontWeight = FontWeight.Normal),
    titleLarge = Default.titleLarge.copy(fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
)

/** Text styles of the calculator display. Sizes are maximums: long input shrinks to fit. */
object CalculatorTextStyles {
    val expression = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, letterSpacing = 0.sp)
    val result = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, letterSpacing = 0.sp)
    val key = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, letterSpacing = 0.sp)
}
