package com.omarkarimli.calculator.domain.engine

import com.omarkarimli.calculator.domain.model.AngleMode
import com.omarkarimli.calculator.domain.model.CalculationError
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt

class EvaluationException(val error: CalculationError) : Exception(error.name)

/** Evaluates an AST with IEEE doubles, rejecting results that are not finite numbers. */
class Evaluator(private val angleMode: AngleMode) {

    fun evaluate(node: Node): Double = checked(eval(node))

    private fun eval(node: Node): Double = when (node) {
        is Node.Num -> node.value
        is Node.Negate -> -eval(node.operand)
        is Node.Binary -> evalBinary(node)
        is Node.Postfix -> evalPostfix(node.operator, eval(node.operand))
        is Node.Func -> evalFunction(node.function, eval(node.argument))
        is Node.Root -> evalRoot(node.symbol, eval(node.operand))
    }.let(::checked)

    private fun evalBinary(node: Node.Binary): Double {
        val left = eval(node.left)
        val right = node.right
        // "a + b%" and "a − b%" mean "a ± (b% of a)", as on handheld calculators.
        if ((node.operator == Symbols.PLUS || node.operator == Symbols.MINUS) &&
            right is Node.Postfix && right.operator == Symbols.PERCENT
        ) {
            val share = left * eval(right.operand) / 100.0
            return if (node.operator == Symbols.PLUS) left + share else left - share
        }
        val r = eval(right)
        return when (node.operator) {
            Symbols.PLUS -> left + r
            Symbols.MINUS -> left - r
            Symbols.TIMES -> left * r
            Symbols.DIVIDE -> {
                if (r == 0.0) throw EvaluationException(CalculationError.DIVISION_BY_ZERO)
                left / r
            }
            Symbols.POWER -> power(left, r)
            else -> throw EvaluationException(CalculationError.SYNTAX)
        }
    }

    private fun power(base: Double, exponent: Double): Double {
        if (base == 0.0 && exponent < 0) throw EvaluationException(CalculationError.DIVISION_BY_ZERO)
        if (base < 0 && !isInteger(exponent)) {
            // Allow real odd roots such as (−8)^(1/3) = −2.
            val inverse = 1.0 / exponent
            if (isInteger(inverse) && inverse.roundToLong() % 2L != 0L) {
                return -(-base).pow(exponent)
            }
            throw EvaluationException(CalculationError.DOMAIN)
        }
        return base.pow(exponent)
    }

    private fun evalPostfix(operator: String, value: Double): Double = when (operator) {
        Symbols.PERCENT -> value / 100.0
        Symbols.FACTORIAL -> factorial(value)
        Symbols.SQUARE -> value * value
        Symbols.CUBE -> value * value * value
        Symbols.RECIPROCAL -> {
            if (value == 0.0) throw EvaluationException(CalculationError.DIVISION_BY_ZERO)
            1.0 / value
        }
        else -> throw EvaluationException(CalculationError.SYNTAX)
    }

    private fun evalRoot(symbol: String, value: Double): Double = when (symbol) {
        Symbols.SQRT -> {
            if (value < 0) throw EvaluationException(CalculationError.DOMAIN)
            sqrt(value)
        }
        Symbols.CBRT -> cbrt(value)
        else -> throw EvaluationException(CalculationError.SYNTAX)
    }

    private fun evalFunction(function: MathFunction, x: Double): Double = when (function) {
        MathFunction.SIN -> snap(kotlin.math.sin(toRadians(x)))
        MathFunction.COS -> snap(kotlin.math.cos(toRadians(x)))
        MathFunction.TAN -> tangent(x)
        MathFunction.ASIN -> {
            if (x < -1 || x > 1) throw EvaluationException(CalculationError.DOMAIN)
            fromRadians(kotlin.math.asin(x))
        }
        MathFunction.ACOS -> {
            if (x < -1 || x > 1) throw EvaluationException(CalculationError.DOMAIN)
            fromRadians(kotlin.math.acos(x))
        }
        MathFunction.ATAN -> fromRadians(kotlin.math.atan(x))
        MathFunction.SINH -> kotlin.math.sinh(x)
        MathFunction.COSH -> kotlin.math.cosh(x)
        MathFunction.TANH -> kotlin.math.tanh(x)
        MathFunction.LOG -> {
            if (x <= 0) throw EvaluationException(CalculationError.DOMAIN)
            log10(x)
        }
        MathFunction.LN -> {
            if (x <= 0) throw EvaluationException(CalculationError.DOMAIN)
            ln(x)
        }
        MathFunction.LOG2 -> {
            if (x <= 0) throw EvaluationException(CalculationError.DOMAIN)
            log2(x)
        }
        MathFunction.ABS -> abs(x)
    }

    private fun tangent(x: Double): Double {
        if (angleMode == AngleMode.DEG) {
            val reduced = ((x % 180.0) + 180.0) % 180.0
            if (abs(reduced - 90.0) < 1e-9) throw EvaluationException(CalculationError.DOMAIN)
        }
        val radians = toRadians(x)
        if (abs(kotlin.math.cos(radians)) < 1e-12) throw EvaluationException(CalculationError.DOMAIN)
        return snap(kotlin.math.tan(radians))
    }

    private fun toRadians(x: Double) = if (angleMode == AngleMode.DEG) Math.toRadians(degreesReduced(x)) else x

    /** Reducing degrees before converting keeps sin(360°·k) exactly 0 for large k. */
    private fun degreesReduced(x: Double) = x % 360.0

    private fun fromRadians(x: Double) = if (angleMode == AngleMode.DEG) Math.toDegrees(x) else x

    /** Trigonometric results this close to zero are floating-point noise, e.g. sin(π). */
    private fun snap(value: Double) = if (abs(value) < 1e-13) 0.0 else value

    private fun factorial(value: Double): Double {
        if (value < 0 || !isInteger(value)) throw EvaluationException(CalculationError.DOMAIN)
        val n = value.roundToLong()
        if (n > 170) throw EvaluationException(CalculationError.OVERFLOW)
        var result = 1.0
        for (i in 2..n) result *= i
        return result
    }

    private fun isInteger(value: Double) = abs(value - floor(value + 0.5)) < 1e-9

    private fun checked(value: Double): Double = when {
        value.isNaN() -> throw EvaluationException(CalculationError.DOMAIN)
        value.isInfinite() -> throw EvaluationException(CalculationError.OVERFLOW)
        else -> value
    }
}
