package com.omarkarimli.calculator.domain.model

import java.math.BigDecimal

/** Converter categories, in the order they are shown. */
enum class ConverterCategory { AREA, LENGTH, TEMPERATURE, VOLUME, MASS, DATA, SPEED, TIME, TIP }

/** How a unit relates to its category's base unit. */
sealed interface UnitScale {
    /** value_in_base = value × [factor]. */
    data class Linear(val factor: BigDecimal) : UnitScale

    /** Temperature units: converted through Kelvin with their exact formulas. */
    data object Temperature : UnitScale
}

/**
 * A measurement unit. [id] is stable and used by the UI to look up the localized name and symbol.
 * [isApproximate] marks units defined by convention (30-day month, 365-day year).
 */
data class MeasurementUnit(
    val id: String,
    val category: ConverterCategory,
    val scale: UnitScale,
    val isApproximate: Boolean = false,
    val system: DataUnitSystem? = null,
)

/** Distinguishes decimal (1000-based) from binary (1024-based) data units. */
enum class DataUnitSystem { BASE, DECIMAL, BINARY }

sealed interface ConversionResult {
    data class Success(val value: BigDecimal) : ConversionResult
    data class Failure(val error: ConversionError) : ConversionResult
}

enum class ConversionError {
    /** A value below absolute zero was entered. */
    BELOW_ABSOLUTE_ZERO,

    /** A negative value was entered for a quantity that cannot be negative. */
    NEGATIVE_NOT_ALLOWED,

    /** Units from different categories were passed. */
    INCOMPATIBLE_UNITS,
}

data class TipInput(
    val billAmount: BigDecimal,
    val tipPercent: BigDecimal,
    val numberOfPeople: Int,
)

data class TipResult(
    val tipAmount: BigDecimal,
    val total: BigDecimal,
    val tipPerPerson: BigDecimal,
    val totalPerPerson: BigDecimal,
)
