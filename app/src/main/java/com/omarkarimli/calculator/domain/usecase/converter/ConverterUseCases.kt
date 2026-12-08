package com.omarkarimli.calculator.domain.usecase.converter

import com.omarkarimli.calculator.domain.model.ConversionError
import com.omarkarimli.calculator.domain.model.ConversionResult
import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.MeasurementUnit
import com.omarkarimli.calculator.domain.model.TipInput
import com.omarkarimli.calculator.domain.model.TipResult
import com.omarkarimli.calculator.domain.model.UnitScale
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject

class GetUnitsUseCase @Inject constructor(private val catalog: UnitCatalog) {
    operator fun invoke(category: ConverterCategory): List<MeasurementUnit> = catalog.unitsFor(category)
    fun defaultPair(category: ConverterCategory) = catalog.defaultPair(category)
    fun find(id: String) = catalog.find(id)
}

/** Converts between two units of the same category using decimal arithmetic. */
class ConvertUnitUseCase @Inject constructor() {

    operator fun invoke(value: BigDecimal, from: MeasurementUnit, to: MeasurementUnit): ConversionResult {
        if (from.category != to.category) return ConversionResult.Failure(ConversionError.INCOMPATIBLE_UNITS)
        if (from.category == ConverterCategory.TEMPERATURE) return convertTemperature(value, from.id, to.id)
        if (value.signum() < 0) return ConversionResult.Failure(ConversionError.NEGATIVE_NOT_ALLOWED)
        val fromFactor = (from.scale as UnitScale.Linear).factor
        val toFactor = (to.scale as UnitScale.Linear).factor
        val result = value.multiply(fromFactor, MC).divide(toFactor, MC)
        return ConversionResult.Success(result)
    }

    private fun convertTemperature(value: BigDecimal, from: String, to: String): ConversionResult {
        val kelvin = when (from) {
            CELSIUS -> value.add(KELVIN_OFFSET)
            FAHRENHEIT -> value.subtract(BigDecimal(32)).multiply(FIVE).divide(NINE, MC).add(KELVIN_OFFSET)
            else -> value
        }
        if (kelvin.signum() < 0) return ConversionResult.Failure(ConversionError.BELOW_ABSOLUTE_ZERO)
        val result = when (to) {
            CELSIUS -> kelvin.subtract(KELVIN_OFFSET)
            FAHRENHEIT -> kelvin.subtract(KELVIN_OFFSET).multiply(NINE).divide(FIVE, MC).add(BigDecimal(32))
            else -> kelvin
        }
        return ConversionResult.Success(result)
    }

    private companion object {
        val MC: MathContext = MathContext.DECIMAL128
        val KELVIN_OFFSET = BigDecimal("273.15")
        val FIVE = BigDecimal(5)
        val NINE = BigDecimal(9)
        const val CELSIUS = "celsius"
        const val FAHRENHEIT = "fahrenheit"
    }
}

/** Tip split. Money amounts are rounded half-up to 2 decimals. */
class CalculateTipUseCase @Inject constructor() {

    operator fun invoke(input: TipInput): TipResult? {
        if (input.billAmount.signum() < 0 || input.tipPercent.signum() < 0 || input.numberOfPeople < 1) return null
        val people = BigDecimal(input.numberOfPeople)
        val tip = input.billAmount.multiply(input.tipPercent).divide(HUNDRED, MathContext.DECIMAL128)
        val total = input.billAmount.add(tip)
        return TipResult(
            tipAmount = tip.money(),
            total = total.money(),
            tipPerPerson = tip.divide(people, MathContext.DECIMAL128).money(),
            totalPerPerson = total.divide(people, MathContext.DECIMAL128).money(),
        )
    }

    private fun BigDecimal.money() = setScale(2, RoundingMode.HALF_UP)

    companion object {
        private val HUNDRED = BigDecimal(100)
        val PRESETS = listOf(5, 10, 15, 18, 20, 25)
        const val DEFAULT_PERCENT = 15
        const val MAX_PEOPLE = 99
    }
}
