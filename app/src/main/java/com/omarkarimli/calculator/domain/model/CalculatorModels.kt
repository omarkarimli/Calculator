package com.omarkarimli.calculator.domain.model

/** Angle unit used by trigonometric functions. */
enum class AngleMode { DEG, RAD }

/** Reasons an expression cannot produce a valid number. */
enum class CalculationError {
    /** The expression is malformed (unbalanced parentheses, dangling operator, ...). */
    SYNTAX,

    /** Division (or modulo-like operation) by zero. */
    DIVISION_BY_ZERO,

    /** Input outside a function's domain, e.g. log(−1), √(−4), asin(2), tan(90°), (−3)!. */
    DOMAIN,

    /** The result is too large to be represented. */
    OVERFLOW,
}

/** Result of evaluating an expression. */
sealed interface CalculationResult {
    data class Success(val value: Double) : CalculationResult
    data class Failure(val error: CalculationError) : CalculationResult
}

/** One persisted calculation. */
data class HistoryItem(
    val id: Long,
    val expression: String,
    val result: String,
    val timestamp: Long,
)
