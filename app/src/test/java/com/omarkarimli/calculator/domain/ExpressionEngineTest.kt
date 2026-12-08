package com.omarkarimli.calculator.domain

import com.omarkarimli.calculator.domain.engine.ExpressionEngine
import com.omarkarimli.calculator.domain.engine.ResultFormatter
import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.CalculationError
import com.omarkarimli.calculator.domain.model.CalculationResult
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionEngineTest {

    private val engine = ExpressionEngine()
    private val formatter = ResultFormatter()

    private fun eval(expression: String, mode: AngleMode = AngleMode.DEG): String =
        when (val r = engine.evaluate(expression, mode)) {
            is CalculationResult.Success -> formatter.format(r.value, 10)
            is CalculationResult.Failure -> r.error.name
        }

    private fun error(expression: String, mode: AngleMode = AngleMode.DEG): CalculationError? =
        (engine.evaluate(expression, mode) as? CalculationResult.Failure)?.error

    @Test fun basicArithmetic() {
        assertEquals("4", eval("2+2"))
        assertEquals("−1", eval("2−3"))
        assertEquals("12", eval("3×4"))
        assertEquals("2.5", eval("5÷2"))
        assertEquals("0.3", eval("0.1+0.2"))
        assertEquals("25", eval("5×5"))
    }

    @Test fun asciiOperatorsAreAccepted() {
        assertEquals("7", eval("1+2*3"))
        assertEquals("−4", eval("-8/2"))
    }

    @Test fun operatorPrecedence() {
        assertEquals("95", eval("25+35×2"))
        assertEquals("120", eval("(25+35)×2"))
        assertEquals("14", eval("2+3×4"))
        assertEquals("−4", eval("−2^2"))
        assertEquals("512", eval("2^3^2"))
        assertEquals("0.125", eval("2^−3"))
        assertEquals("1", eval("10−4−5"))
        assertEquals("1", eval("8÷4÷2"))
    }

    @Test fun nestedExpressions() {
        assertEquals("27", eval("((1+2)×(4+5))"))
        assertEquals("4", eval("√(√(256))"))
        assertEquals("3", eval("abs(−(1+2))"))
        assertEquals("1", eval("sin(asin(1))"))
    }

    @Test fun implicitMultiplication() {
        assertEquals(eval("2×π×5"), eval("2π5"))
        assertEquals("15", eval("3(4+1)"))
        assertEquals("1", eval("2sin(30)"))
    }

    @Test fun unaryOperators() {
        assertEquals("−5", eval("−5"))
        assertEquals("5", eval("−(−5)"))
        assertEquals("−15", eval("5×−3"))
        assertEquals("3", eval("+3"))
    }

    @Test fun scientificFunctionsFromSpec() {
        assertEquals("0.5", eval("sin(30)"))
        assertEquals("−1", eval("cos(π)", AngleMode.RAD))
        assertEquals("2", eval("log(100)"))
        assertEquals("1", eval("ln(e)"))
        assertEquals("12", eval("√(144)"))
        assertEquals("8", eval("2³"))
        assertEquals("120", eval("5!"))
        assertEquals("31.4159265359", eval("2×π×5"))
        assertEquals("11.4142135624", eval("10+sin(45)×2"))
    }

    @Test fun moreFunctions() {
        assertEquals("3", eval("log₂(8)"))
        assertEquals("3", eval("∛(27)"))
        assertEquals("−2", eval("∛(−8)"))
        assertEquals("49", eval("7²"))
        assertEquals("0.25", eval("4⁻¹"))
        assertEquals("1000", eval("10^(3)"))
        assertEquals("1", eval("e^(0)"))
        assertEquals("0", eval("tanh(0)"))
        assertEquals("1", eval("cosh(0)"))
        assertEquals("0", eval("sinh(0)"))
        assertEquals("45", eval("atan(1)"))
        assertEquals("60", eval("acos(0.5)"))
        assertEquals("1", eval("tan(45)"))
        assertEquals("−2", eval("(−8)^(1÷3)"))
    }

    @Test fun angleModes() {
        assertEquals("1", eval("sin(90)", AngleMode.DEG))
        assertEquals("0.8939966636", eval("sin(90)", AngleMode.RAD))
        assertEquals("0", eval("sin(180)", AngleMode.DEG))
        assertEquals("0", eval("cos(π÷2)", AngleMode.RAD))
        assertEquals("1.5707963268", eval("asin(1)", AngleMode.RAD))
        assertEquals("90", eval("asin(1)", AngleMode.DEG))
        assertEquals("0", eval("sin(36000)", AngleMode.DEG))
    }

    @Test fun percentages() {
        assertEquals("0.5", eval("50%"))
        assertEquals("55", eval("50+10%"))
        assertEquals("45", eval("50−10%"))
        assertEquals("5", eval("50×10%"))
        assertEquals("500", eval("50÷10%"))
    }

    @Test fun scientificNotation() {
        assertEquals("1500", eval("1.5E3"))
        assertEquals("0.0015", eval("1.5E−3"))
        assertEquals("1E20", eval("10^(20)"))
        assertEquals("1E−12", eval("10^(−12)"))
        assertEquals("2.4329020082E18", eval("20!"))
    }

    @Test fun chainedResultsCanBeParsedAgain() {
        val first = eval("10^(20)")
        assertEquals("2E20", eval("${first}×2"))
        assertEquals("−20", eval("−25+5"))
        assertEquals("−40", eval("${eval("−25+5")}×2"))
    }

    @Test fun autoClosesParentheses() {
        assertEquals("12", eval("√(144"))
        assertEquals("9", eval("(1+2)×(1+2"))
    }

    @Test fun errors() {
        assertEquals(CalculationError.DIVISION_BY_ZERO, error("1÷0"))
        assertEquals(CalculationError.DIVISION_BY_ZERO, error("0⁻¹"))
        assertEquals(CalculationError.DIVISION_BY_ZERO, error("0^(−1)"))
        assertEquals(CalculationError.DOMAIN, error("log(0)"))
        assertEquals(CalculationError.DOMAIN, error("ln(−1)"))
        assertEquals(CalculationError.DOMAIN, error("√(−4)"))
        assertEquals(CalculationError.DOMAIN, error("asin(2)"))
        assertEquals(CalculationError.DOMAIN, error("tan(90)"))
        assertEquals(CalculationError.DOMAIN, error("tan(270)"))
        assertEquals(CalculationError.DOMAIN, error("(−3)!"))
        assertEquals(CalculationError.DOMAIN, error("2.5!"))
        assertEquals(CalculationError.DOMAIN, error("(−8)^(0.5)"))
        assertEquals(CalculationError.OVERFLOW, error("171!"))
        assertEquals(CalculationError.OVERFLOW, error("10^(400)"))
        assertEquals(CalculationError.OVERFLOW, error("cosh(1000)"))
    }

    @Test fun malformedExpressions() {
        listOf("", "5+", "×5", "()", "1..2", "(1+2))", "sin", "1E", "5 5 +", "abc", "√").forEach {
            assertEquals("for '$it'", CalculationError.SYNTAX, error(it))
        }
    }

    @Test fun zeroAndLargeNumbers() {
        assertEquals("0", eval("0×5"))
        assertEquals("0", eval("5−5"))
        assertEquals("999999999999999", eval("999999999999999"))
        assertEquals("1E15", eval("999999999999999+1"))
        assertEquals("−1E15", eval("−999999999999999−1"))
    }
}
