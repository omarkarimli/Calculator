package com.omarkarimli.calculator.domain.editor

import com.omarkarimli.calculator.domain.engine.MathFunction
import com.omarkarimli.calculator.domain.engine.Symbols
import javax.inject.Inject
import javax.inject.Singleton

/** Editing commands produced by the keypad (or a hardware keyboard). */
sealed interface EditAction {
    data class Digit(val digit: Char) : EditAction
    data object Decimal : EditAction
    data class Operator(val symbol: String) : EditAction
    data class Function(val function: MathFunction) : EditAction
    data class Constant(val symbol: String) : EditAction
    data class Postfix(val symbol: String) : EditAction
    data class Root(val symbol: String) : EditAction
    data object TenPower : EditAction
    data object EulerPower : EditAction
    data object SmartParenthesis : EditAction
    data object OpenParenthesis : EditAction
    data object CloseParenthesis : EditAction
    data object Exponent : EditAction
    data object ToggleSign : EditAction
    data object Backspace : EditAction
    data object ClearEntry : EditAction
    data object ClearAll : EditAction
}

/**
 * Applies [EditAction]s to an expression held as a list of atoms. An atom is the unit that
 * backspace removes: a digit, an operator, or a whole function opener such as `sin(`.
 *
 * The editor only produces well-formed prefixes of expressions: it rejects a second decimal
 * point, replaces a dangling operator instead of stacking operators, inserts explicit `×` for
 * implicit multiplication (`2π` → `2×π`) and keeps parentheses balanced on close.
 */
@Singleton
class ExpressionEditor @Inject constructor() {

    fun apply(atoms: List<String>, action: EditAction): List<String> {
        val list = atoms.toMutableList()
        when (action) {
            is EditAction.Digit -> digit(list, action.digit)
            EditAction.Decimal -> decimal(list)
            is EditAction.Operator -> operator(list, action.symbol)
            is EditAction.Function -> opener(list, action.function.token + Symbols.OPEN)
            is EditAction.Constant -> opener(list, action.symbol)
            is EditAction.Root -> opener(list, action.symbol + Symbols.OPEN)
            EditAction.TenPower -> opener(list, TEN_POWER)
            EditAction.EulerPower -> opener(list, EULER_POWER)
            is EditAction.Postfix -> if (endsWithValue(list)) list += action.symbol
            EditAction.SmartParenthesis -> smartParenthesis(list)
            EditAction.OpenParenthesis -> opener(list, Symbols.OPEN)
            EditAction.CloseParenthesis -> if (openCount(list) > 0 && endsWithValue(list)) list += Symbols.CLOSE
            EditAction.Exponent -> exponent(list)
            EditAction.ToggleSign -> toggleSign(list)
            EditAction.Backspace -> list.removeLastOrNull()
            EditAction.ClearEntry -> clearEntry(list)
            EditAction.ClearAll -> list.clear()
        }
        return list
    }

    private fun digit(list: MutableList<String>, digit: Char) {
        val start = numberStart(list)
        if (start == list.size) {
            if (endsWithValue(list)) list += Symbols.TIMES
            list += digit.toString()
            return
        }
        val number = list.subList(start, list.size)
        val hasExponent = Symbols.EXP in number
        if (!hasExponent && number.count { it.single().isDigit() } >= MAX_DIGITS) return
        if (!hasExponent && number.size == 1 && number[0] == "0") {
            list[list.lastIndex] = digit.toString() // no leading zeros: "05" → "5"
            return
        }
        list += digit.toString()
    }

    private fun decimal(list: MutableList<String>) {
        val start = numberStart(list)
        if (start == list.size) {
            if (endsWithValue(list)) list += Symbols.TIMES
            list += "0"
            list += Symbols.DECIMAL
            return
        }
        val number = list.subList(start, list.size)
        if (Symbols.DECIMAL in number || Symbols.EXP in number) return
        list += Symbols.DECIMAL
    }

    private fun operator(list: MutableList<String>, symbol: String) {
        val last = list.lastOrNull()
        if (last == Symbols.EXP) {
            if (symbol == Symbols.MINUS) list += Symbols.MINUS // exponent sign: 1E−5
            return
        }
        if (isExponentSign(list, list.lastIndex)) return
        if (last != null && last in Symbols.BINARY_OPERATORS) {
            if (symbol == Symbols.MINUS && last in UNARY_MINUS_HOSTS) {
                list += Symbols.MINUS // 5×−3
                return
            }
            while (list.lastOrNull()?.let { it in Symbols.BINARY_OPERATORS } == true) list.removeAt(list.lastIndex)
        }
        val newLast = list.lastOrNull()
        if (newLast == null || newLast.endsWith(Symbols.OPEN)) {
            if (symbol == Symbols.MINUS) list += Symbols.MINUS
            return
        }
        list += symbol
    }

    /** Adds an atom that starts a new operand, multiplying implicitly if a value precedes it. */
    private fun opener(list: MutableList<String>, atom: String) {
        if (endsWithValue(list)) list += Symbols.TIMES
        list += atom
    }

    private fun smartParenthesis(list: MutableList<String>) {
        if (openCount(list) > 0 && endsWithValue(list)) list += Symbols.CLOSE else opener(list, Symbols.OPEN)
    }

    private fun exponent(list: MutableList<String>) {
        val start = numberStart(list)
        if (start == list.size) return
        val number = list.subList(start, list.size)
        if (Symbols.EXP in number || number.none { it.single().isDigit() }) return
        list += Symbols.EXP
    }

    private fun toggleSign(list: MutableList<String>) {
        var start = numberStart(list)
        if (start == list.size && list.lastOrNull() in Symbols.CONSTANTS) start = list.lastIndex
        if (start == list.size) {
            // No operand yet: start a negative one.
            if (endsWithValue(list)) list += Symbols.TIMES
            list += Symbols.OPEN
            list += Symbols.MINUS
            return
        }
        val before = list.getOrNull(start - 1)
        val beforeThat = list.getOrNull(start - 2)
        when {
            before == Symbols.MINUS && beforeThat == Symbols.OPEN -> {
                list.removeAt(start - 1)
                list.removeAt(start - 2)
            }
            before == Symbols.MINUS && start - 1 == 0 -> list.removeAt(0)
            before == Symbols.MINUS && beforeThat in UNARY_MINUS_HOSTS -> list.removeAt(start - 1)
            else -> {
                list.add(start, Symbols.MINUS)
                list.add(start, Symbols.OPEN)
            }
        }
    }

    private fun clearEntry(list: MutableList<String>) {
        val start = numberStart(list)
        if (start < list.size) {
            while (list.size > start) list.removeAt(list.lastIndex)
        } else {
            list.removeLastOrNull()
        }
    }

    /** Index where the trailing number (digits, decimal point, exponent) starts; size if none. */
    private fun numberStart(list: List<String>): Int {
        var i = list.size
        while (i > 0) {
            val atom = list[i - 1]
            val isNumberAtom = atom.length == 1 && (atom[0].isDigit() || atom == Symbols.DECIMAL || atom == Symbols.EXP)
            if (isNumberAtom || isExponentSign(list, i - 1)) i-- else break
        }
        return i
    }

    private fun isExponentSign(list: List<String>, index: Int) =
        index > 0 && list[index] == Symbols.MINUS && list[index - 1] == Symbols.EXP

    private fun endsWithValue(list: List<String>): Boolean {
        val last = list.lastOrNull() ?: return false
        return (last.length == 1 && last[0].isDigit()) ||
            last == Symbols.DECIMAL ||
            last == Symbols.CLOSE ||
            last in Symbols.CONSTANTS ||
            last in Symbols.POSTFIX_OPERATORS
    }

    private fun openCount(list: List<String>): Int =
        list.sumOf { atom -> atom.count { it == '(' } - atom.count { it == ')' } }

    companion object {
        const val MAX_DIGITS = 15
        const val TEN_POWER = "10^("
        const val EULER_POWER = "e^("
        private val UNARY_MINUS_HOSTS = setOf(Symbols.TIMES, Symbols.DIVIDE, Symbols.POWER)

        private val OPENERS: List<String> =
            MathFunction.byMatchOrder.map { it.token + Symbols.OPEN } +
                listOf(TEN_POWER, EULER_POWER, Symbols.SQRT + Symbols.OPEN, Symbols.CBRT + Symbols.OPEN, Symbols.RECIPROCAL)

        /** Splits a stored expression back into atoms, keeping function openers whole. */
        fun split(expression: String): List<String> {
            val atoms = mutableListOf<String>()
            var i = 0
            while (i < expression.length) {
                val opener = OPENERS.firstOrNull { expression.startsWith(it, i) }
                if (opener != null) {
                    atoms += opener
                    i += opener.length
                } else {
                    atoms += expression[i].toString()
                    i++
                }
            }
            return atoms
        }
    }
}
