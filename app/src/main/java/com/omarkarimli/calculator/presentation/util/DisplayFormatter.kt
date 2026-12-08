package com.omarkarimli.calculator.presentation.util

import com.omarkarimli.calculator.domain.engine.MathFunction
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/**
 * Localizes canonical expression text for display: groups integer digits with the locale's
 * thousands separator, swaps `.` for the locale's decimal separator and replaces function
 * tokens with their localized labels (for example `tan` → `tg` in Russian).
 * Exponent digits after `E` are never grouped.
 */
class DisplayFormatter(
    locale: Locale,
    private val functionLabels: Map<MathFunction, String> = emptyMap(),
) {
    private val symbols = DecimalFormatSymbols.getInstance(locale)
    val decimalSeparator: Char = symbols.decimalSeparator
    private val groupingSeparator: Char = symbols.groupingSeparator

    fun format(canonical: String): String {
        val out = StringBuilder(canonical.length + 8)
        var i = 0
        var inExponent = false
        while (i < canonical.length) {
            val c = canonical[i]
            if (c.isDigit() || c == '.') {
                val start = i
                while (i < canonical.length && (canonical[i].isDigit() || canonical[i] == '.')) i++
                val number = canonical.substring(start, i)
                out.append(if (inExponent) number else localizeNumber(number))
                inExponent = false
                continue
            }
            val function = MathFunction.byMatchOrder.firstOrNull { canonical.startsWith(it.token, i) }
            if (function != null) {
                out.append(functionLabels[function] ?: function.token)
                i += function.token.length
                inExponent = false
                continue
            }
            out.append(c)
            // The digits right after "E" or "E−" are the exponent.
            inExponent = c == 'E' || (inExponent && c == '−')
            i++
        }
        return out.toString()
    }

    private fun localizeNumber(number: String): String {
        val dot = number.indexOf('.')
        val integer = if (dot >= 0) number.substring(0, dot) else number
        val fraction = if (dot >= 0) number.substring(dot + 1) else null
        val grouped = group(integer)
        return if (fraction == null) grouped else grouped + decimalSeparator + fraction
    }

    private fun group(integer: String): String {
        if (integer.length <= 3) return integer
        val sb = StringBuilder()
        val firstGroup = integer.length % 3
        integer.forEachIndexed { index, ch ->
            if (index > 0 && (index - firstGroup) % 3 == 0) sb.append(groupingSeparator)
            sb.append(ch)
        }
        return sb.toString()
    }

    /** Money-style amount with exactly two decimals, e.g. 1 234,50 in Russian. */
    fun money(value: BigDecimal): String = moneyFormat.format(value)

    private val moneyFormat: NumberFormat = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
        isGroupingUsed = true
    }

    private val percentFormat: NumberFormat = NumberFormat.getPercentInstance(locale).apply {
        maximumFractionDigits = 2
    }

    /** Localized percentage, e.g. "15%" in English, "15 %" in Russian. */
    fun percent(value: Number): String = percentFormat.format(value.toDouble() / 100.0)
}

/**
 * Parses numbers typed into text fields. Accepts either `.` or `,` as the decimal separator
 * (users type both), rejects grouping separators and anything else.
 */
object DecimalInput {
    private val VALID = Regex("^-?\\d*([.,]\\d*)?$")

    /** Keeps only edits that still form a valid partial number. */
    fun sanitize(raw: String, allowNegative: Boolean, maxLength: Int = 20): String? {
        val text = raw.replace(" ", "")
        if (text.length > maxLength) return null
        if (!VALID.matches(text)) return null
        if (!allowNegative && text.startsWith("-")) return null
        return text
    }

    fun parse(text: String): BigDecimal? {
        if (text.isBlank() || text == "-" || text == "." || text == "," || text == "-." || text == "-,") return null
        return text.replace(',', '.').toBigDecimalOrNull()
    }
}
