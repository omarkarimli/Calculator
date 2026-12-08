package com.omarkarimli.calculator.domain.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.min

/**
 * Turns numbers into canonical, locale-independent strings that the engine can parse again:
 * `.` as decimal point, `−` as minus sign, `E` for scientific notation (e.g. `1.5E−12`).
 * The presentation layer localizes these strings for display.
 */
@Singleton
class ResultFormatter @Inject constructor() {

    fun format(value: Double, maxFractionDigits: Int): String {
        if (value == 0.0) return "0"
        // 15 significant digits removes binary floating-point noise (0.1 + 0.2 = 0.3).
        val rounded = BigDecimal(value).round(MathContext(SIGNIFICANT_DIGITS, RoundingMode.HALF_EVEN))
        val magnitude = abs(value)
        if (magnitude >= LARGE_THRESHOLD || magnitude < SMALL_THRESHOLD) {
            return scientific(rounded, maxFractionDigits)
        }
        val plain = rounded.setScale(maxFractionDigits, RoundingMode.HALF_UP).stripTrailingZeros()
        if (plain.signum() == 0) return scientific(rounded, maxFractionDigits)
        return withMinus(plain.toPlainString())
    }

    fun format(value: BigDecimal, maxFractionDigits: Int): String {
        if (value.signum() == 0) return "0"
        val rounded = value.round(MathContext(SIGNIFICANT_DIGITS, RoundingMode.HALF_EVEN))
        val magnitude = rounded.abs()
        if (magnitude >= BigDecimal.valueOf(LARGE_THRESHOLD) || magnitude < BigDecimal.valueOf(SMALL_THRESHOLD)) {
            return scientific(rounded, maxFractionDigits)
        }
        val plain = rounded.setScale(maxFractionDigits, RoundingMode.HALF_UP).stripTrailingZeros()
        if (plain.signum() == 0) return scientific(rounded, maxFractionDigits)
        return withMinus(plain.toPlainString())
    }

    private fun scientific(value: BigDecimal, maxFractionDigits: Int): String {
        val digits = min(maxFractionDigits, MAX_MANTISSA_FRACTION)
        var exponent = value.precision() - value.scale() - 1
        var mantissa = value.movePointLeft(exponent).setScale(digits, RoundingMode.HALF_UP)
        if (mantissa.abs() >= BigDecimal.TEN) { // 9.99… rounded up to 10
            mantissa = mantissa.movePointLeft(1).setScale(digits, RoundingMode.HALF_UP)
            exponent += 1
        }
        val mantissaText = withMinus(mantissa.stripTrailingZeros().toPlainString())
        val exponentText = if (exponent < 0) Symbols.MINUS + (-exponent) else exponent.toString()
        return mantissaText + Symbols.EXP + exponentText
    }

    private fun withMinus(text: String) = if (text.startsWith("-")) Symbols.MINUS + text.substring(1) else text

    companion object {
        const val SIGNIFICANT_DIGITS = 15
        const val LARGE_THRESHOLD = 1e15
        const val SMALL_THRESHOLD = 1e-9
        const val MAX_MANTISSA_FRACTION = 10
    }
}
