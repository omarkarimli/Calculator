package com.omarkarimli.calculator.domain.usecase.converter

import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.DataUnitSystem
import com.omarkarimli.calculator.domain.model.MeasurementUnit
import com.omarkarimli.calculator.domain.model.UnitScale
import java.math.BigDecimal
import java.math.MathContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * All supported units with exact conversion factors to each category's base unit
 * (m², m, K, L, kg, bit, m/s, s). Factors come from the international definitions
 * (e.g. 1 in = 0.0254 m, 1 lb = 0.45359237 kg, 1 US gal = 3.785411784 L).
 */
@Singleton
class UnitCatalog @Inject constructor() {

    fun unitsFor(category: ConverterCategory): List<MeasurementUnit> = units[category].orEmpty()

    fun find(id: String): MeasurementUnit? = byId[id]

    /** Default source and destination units when a category is opened. */
    fun defaultPair(category: ConverterCategory): Pair<MeasurementUnit, MeasurementUnit>? {
        val list = unitsFor(category)
        if (list.size < 2) return null
        val (from, to) = DEFAULTS.getValue(category)
        return byId.getValue(from) to byId.getValue(to)
    }

    private val units: Map<ConverterCategory, List<MeasurementUnit>> = buildMap {
        put(
            ConverterCategory.AREA,
            linear(
                ConverterCategory.AREA,
                "square_meter" to "1",
                "square_kilometer" to "1000000",
                "square_centimeter" to "0.0001",
                "square_millimeter" to "0.000001",
                "square_mile" to "2589988.110336",
                "square_yard" to "0.83612736",
                "square_foot" to "0.09290304",
                "square_inch" to "0.00064516",
                "hectare" to "10000",
                "acre" to "4046.8564224",
            ),
        )
        put(
            ConverterCategory.LENGTH,
            linear(
                ConverterCategory.LENGTH,
                "meter" to "1",
                "kilometer" to "1000",
                "centimeter" to "0.01",
                "millimeter" to "0.001",
                "micrometer" to "0.000001",
                "nanometer" to "0.000000001",
                "mile" to "1609.344",
                "yard" to "0.9144",
                "foot" to "0.3048",
                "inch" to "0.0254",
                "nautical_mile" to "1852",
            ),
        )
        put(
            ConverterCategory.TEMPERATURE,
            listOf("celsius", "fahrenheit", "kelvin").map {
                MeasurementUnit(it, ConverterCategory.TEMPERATURE, UnitScale.Temperature)
            },
        )
        put(
            ConverterCategory.VOLUME,
            linear(
                ConverterCategory.VOLUME,
                "liter" to "1",
                "milliliter" to "0.001",
                "cubic_meter" to "1000",
                "cubic_centimeter" to "0.001",
                "cubic_inch" to "0.016387064",
                "cubic_foot" to "28.316846592",
                "us_gallon" to "3.785411784",
                "us_quart" to "0.946352946",
                "us_pint" to "0.473176473",
                "us_cup" to "0.2365882365",
                "fluid_ounce" to "0.0295735295625",
            ),
        )
        put(
            ConverterCategory.MASS,
            linear(
                ConverterCategory.MASS,
                "kilogram" to "1",
                "gram" to "0.001",
                "milligram" to "0.000001",
                "metric_ton" to "1000",
                "pound" to "0.45359237",
                "ounce" to "0.028349523125",
                "stone" to "6.35029318",
                "microgram" to "0.000000001",
            ),
        )
        put(ConverterCategory.DATA, dataUnits())
        put(
            ConverterCategory.SPEED,
            listOf(
                unit(ConverterCategory.SPEED, "meter_per_second", BigDecimal.ONE),
                unit(ConverterCategory.SPEED, "kilometer_per_hour", ratio("1000", "3600")),
                unit(ConverterCategory.SPEED, "mile_per_hour", BigDecimal("0.44704")),
                unit(ConverterCategory.SPEED, "foot_per_second", BigDecimal("0.3048")),
                unit(ConverterCategory.SPEED, "knot", ratio("1852", "3600")),
            ),
        )
        put(
            ConverterCategory.TIME,
            linear(
                ConverterCategory.TIME,
                "nanosecond" to "0.000000001",
                "microsecond" to "0.000001",
                "millisecond" to "0.001",
                "second" to "1",
                "minute" to "60",
                "hour" to "3600",
                "day" to "86400",
                "week" to "604800",
            ) + listOf(
                MeasurementUnit("month", ConverterCategory.TIME, UnitScale.Linear(BigDecimal("2592000")), isApproximate = true),
                MeasurementUnit("year", ConverterCategory.TIME, UnitScale.Linear(BigDecimal("31536000")), isApproximate = true),
            ),
        )
        put(ConverterCategory.TIP, emptyList())
    }

    private val byId: Map<String, MeasurementUnit> = units.values.flatten().associateBy { it.id }

    private fun dataUnits(): List<MeasurementUnit> {
        val c = ConverterCategory.DATA
        val eight = BigDecimal(8)
        fun dec(power: Int) = eight.multiply(BigDecimal.TEN.pow(power))
        fun bin(power: Int) = eight.multiply(BigDecimal(1024).pow(power))
        return listOf(
            MeasurementUnit("bit", c, UnitScale.Linear(BigDecimal.ONE), system = DataUnitSystem.BASE),
            MeasurementUnit("byte", c, UnitScale.Linear(eight), system = DataUnitSystem.BASE),
            MeasurementUnit("kilobyte", c, UnitScale.Linear(dec(3)), system = DataUnitSystem.DECIMAL),
            MeasurementUnit("megabyte", c, UnitScale.Linear(dec(6)), system = DataUnitSystem.DECIMAL),
            MeasurementUnit("gigabyte", c, UnitScale.Linear(dec(9)), system = DataUnitSystem.DECIMAL),
            MeasurementUnit("terabyte", c, UnitScale.Linear(dec(12)), system = DataUnitSystem.DECIMAL),
            MeasurementUnit("petabyte", c, UnitScale.Linear(dec(15)), system = DataUnitSystem.DECIMAL),
            MeasurementUnit("kibibyte", c, UnitScale.Linear(bin(1)), system = DataUnitSystem.BINARY),
            MeasurementUnit("mebibyte", c, UnitScale.Linear(bin(2)), system = DataUnitSystem.BINARY),
            MeasurementUnit("gibibyte", c, UnitScale.Linear(bin(3)), system = DataUnitSystem.BINARY),
            MeasurementUnit("tebibyte", c, UnitScale.Linear(bin(4)), system = DataUnitSystem.BINARY),
        )
    }

    private fun linear(category: ConverterCategory, vararg pairs: Pair<String, String>) =
        pairs.map { (id, factor) -> unit(category, id, BigDecimal(factor)) }

    private fun unit(category: ConverterCategory, id: String, factor: BigDecimal) =
        MeasurementUnit(id, category, UnitScale.Linear(factor))

    private fun ratio(numerator: String, denominator: String) =
        BigDecimal(numerator).divide(BigDecimal(denominator), MathContext.DECIMAL128)

    companion object {
        private val DEFAULTS = mapOf(
            ConverterCategory.AREA to ("square_meter" to "square_foot"),
            ConverterCategory.LENGTH to ("meter" to "foot"),
            ConverterCategory.TEMPERATURE to ("celsius" to "fahrenheit"),
            ConverterCategory.VOLUME to ("liter" to "us_gallon"),
            ConverterCategory.MASS to ("kilogram" to "pound"),
            ConverterCategory.DATA to ("megabyte" to "mebibyte"),
            ConverterCategory.SPEED to ("kilometer_per_hour" to "mile_per_hour"),
            ConverterCategory.TIME to ("hour" to "minute"),
        )
    }
}
