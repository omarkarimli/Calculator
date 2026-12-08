package com.omarkarimli.calculator.domain

import com.omarkarimli.calculator.domain.editor.EditAction
import com.omarkarimli.calculator.domain.editor.EditAction.Backspace
import com.omarkarimli.calculator.domain.editor.EditAction.ClearAll
import com.omarkarimli.calculator.domain.editor.EditAction.ClearEntry
import com.omarkarimli.calculator.domain.editor.EditAction.Decimal
import com.omarkarimli.calculator.domain.editor.EditAction.Exponent
import com.omarkarimli.calculator.domain.editor.EditAction.SmartParenthesis
import com.omarkarimli.calculator.domain.editor.EditAction.ToggleSign
import com.omarkarimli.calculator.domain.editor.ExpressionEditor
import com.omarkarimli.calculator.domain.engine.MathFunction
import com.omarkarimli.calculator.domain.engine.Symbols
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionEditorTest {

    private val editor = ExpressionEditor()

    private fun type(vararg actions: Any, start: List<String> = emptyList()): String =
        actions.fold(start) { atoms, action ->
            val a = when (action) {
                is Char -> if (action.isDigit()) EditAction.Digit(action) else error("bad")
                is String -> EditAction.Operator(action)
                is EditAction -> action
                else -> error("bad")
            }
            editor.apply(atoms, a)
        }.joinToString("")

    @Test fun digitsAndOperators() {
        assertEquals("5×5", type('5', Symbols.TIMES, '5'))
        assertEquals("12+3", type('1', '2', Symbols.PLUS, '3'))
    }

    @Test fun replacesDanglingOperator() {
        assertEquals("5+", type('5', Symbols.TIMES, Symbols.PLUS))
        assertEquals("5×−", type('5', Symbols.TIMES, Symbols.MINUS))
        assertEquals("5+", type('5', Symbols.TIMES, Symbols.MINUS, Symbols.PLUS))
    }

    @Test fun leadingOperatorOnlyMinus() {
        assertEquals("", type(Symbols.TIMES))
        assertEquals("−", type(Symbols.MINUS))
    }

    @Test fun decimalRules() {
        assertEquals("0.", type(Decimal))
        assertEquals("1.5", type('1', Decimal, Decimal, '5'))
        assertEquals("1.5+0.", type('1', Decimal, '5', Symbols.PLUS, Decimal))
    }

    @Test fun noLeadingZeros() {
        assertEquals("5", type('0', '5'))
        assertEquals("0.05", type('0', Decimal, '0', '5'))
    }

    @Test fun implicitMultiplicationIsExplicit() {
        assertEquals("2×π", type('2', EditAction.Constant(Symbols.PI)))
        assertEquals("2×sin(", type('2', EditAction.Function(MathFunction.SIN)))
        assertEquals("π×3", type(EditAction.Constant(Symbols.PI), '3'))
        assertEquals("5!×2", type('5', EditAction.Postfix(Symbols.FACTORIAL), '2'))
    }

    @Test fun smartParentheses() {
        assertEquals("(", type(SmartParenthesis))
        assertEquals("(1+2)", type(SmartParenthesis, '1', Symbols.PLUS, '2', SmartParenthesis))
        assertEquals("(1+2)×(", type(SmartParenthesis, '1', Symbols.PLUS, '2', SmartParenthesis, SmartParenthesis))
        assertEquals("2×(", type('2', SmartParenthesis))
    }

    @Test fun postfixNeedsOperand() {
        assertEquals("", type(EditAction.Postfix(Symbols.SQUARE)))
        assertEquals("3²", type('3', EditAction.Postfix(Symbols.SQUARE)))
    }

    @Test fun exponentNotation() {
        assertEquals("1.5E−3", type('1', Decimal, '5', Exponent, Symbols.MINUS, '3'))
        assertEquals("1E5", type('1', Exponent, Exponent, '5'))
        assertEquals("1E5", type('1', Exponent, '5', Decimal))
        assertEquals("", type(Exponent))
    }

    @Test fun toggleSign() {
        assertEquals("(−5", type('5', ToggleSign))
        assertEquals("5", type('5', ToggleSign, ToggleSign))
        assertEquals("3+(−5", type('3', Symbols.PLUS, '5', ToggleSign))
        assertEquals("(−", type(ToggleSign))
        assertEquals("25", type(ToggleSign, start = listOf("−", "2", "5")))
    }

    @Test fun backspaceAndClear() {
        assertEquals("12", type('1', '2', '3', Backspace))
        assertEquals("", type(EditAction.Function(MathFunction.SIN), Backspace))
        assertEquals("12+", type('1', '2', Symbols.PLUS, '3', '4', ClearEntry))
        assertEquals("", type('1', '2', ClearAll))
    }

    @Test fun digitLimit() {
        val atoms = (1..20).fold(emptyList<String>()) { acc, _ -> editor.apply(acc, EditAction.Digit('9')) }
        assertEquals(ExpressionEditor.MAX_DIGITS, atoms.size)
    }

    @Test fun splitKeepsOpenersWhole() {
        assertEquals(listOf("sin(", "3", "0", ")", "+", "log₂(", "8"), ExpressionEditor.split("sin(30)+log₂(8"))
        assertEquals(listOf("√(", "4", "⁻¹"), ExpressionEditor.split("√(4⁻¹"))
    }
}
