package com.omarkarimli.calculator.domain.engine

/**
 * Canonical characters used in calculator expressions. The engine also accepts the ASCII
 * equivalents (`-`, `*`, `/`) so that hardware keyboard input and pasted text work.
 */
object Symbols {
    const val PLUS = "+"
    const val MINUS = "−"
    const val TIMES = "×"
    const val DIVIDE = "÷"
    const val POWER = "^"
    const val OPEN = "("
    const val CLOSE = ")"
    const val PERCENT = "%"
    const val FACTORIAL = "!"
    const val SQUARE = "²"
    const val CUBE = "³"
    const val RECIPROCAL = "⁻¹"
    const val SQRT = "√"
    const val CBRT = "∛"
    const val PI = "π"
    const val EULER = "e"
    const val EXP = "E"
    const val DECIMAL = "."

    val BINARY_OPERATORS = setOf(PLUS, MINUS, TIMES, DIVIDE, POWER)
    val POSTFIX_OPERATORS = setOf(PERCENT, FACTORIAL, SQUARE, CUBE, RECIPROCAL)
    val CONSTANTS = setOf(PI, EULER)
    val PREFIX_ROOTS = setOf(SQRT, CBRT)
}

/** Functions that take one argument in parentheses. [token] is the text shown and parsed. */
enum class MathFunction(val token: String) {
    ASIN("asin"),
    ACOS("acos"),
    ATAN("atan"),
    SINH("sinh"),
    COSH("cosh"),
    TANH("tanh"),
    SIN("sin"),
    COS("cos"),
    TAN("tan"),
    LOG2("log₂"),
    LOG("log"),
    LN("ln"),
    ABS("abs");

    val isAngleInput: Boolean get() = this == SIN || this == COS || this == TAN
    val isAngleOutput: Boolean get() = this == ASIN || this == ACOS || this == ATAN

    companion object {
        /** Ordered longest-first so that e.g. "sinh" wins over "sin" and "log₂" over "log". */
        val byMatchOrder: List<MathFunction> = entries.sortedByDescending { it.token.length }
    }
}
