package com.omarkarimli.calculator.domain

import com.omarkarimli.calculator.domain.model.ConversionError
import com.omarkarimli.calculator.domain.model.ConversionResult
import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.TipInput
import com.omarkarimli.calculator.domain.usecase.converter.CalculateTipUseCase
import com.omarkarimli.calculator.domain.usecase.converter.ConvertUnitUseCase
import com.omarkarimli.calculator.domain.usecase.converter.UnitCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.MathContext

class ConverterAndTipTest {

    private val catalog = UnitCatalog()
    private val convert = ConvertUnitUseCase()

    private fun conv(value: String, from: String, to: String): String {
        val r = convert(BigDecimal(value), catalog.find(from)!!, catalog.find(to)!!)
        return when (r) {
            is ConversionResult.Success -> r.value.round(MathContext(12)).stripTrailingZeros().toPlainString()
            is ConversionResult.Failure -> r.error.name
        }
    }

    @Test fun categoriesHaveExpectedUnitCounts() {
        assertEquals(10, catalog.unitsFor(ConverterCategory.AREA).size)
        assertEquals(11, catalog.unitsFor(ConverterCategory.LENGTH).size)
        assertEquals(3, catalog.unitsFor(ConverterCategory.TEMPERATURE).size)
        assertEquals(11, catalog.unitsFor(ConverterCategory.VOLUME).size)
        assertEquals(8, catalog.unitsFor(ConverterCategory.MASS).size)
        assertEquals(11, catalog.unitsFor(ConverterCategory.DATA).size)
        assertEquals(5, catalog.unitsFor(ConverterCategory.SPEED).size)
        assertEquals(10, catalog.unitsFor(ConverterCategory.TIME).size)
        assertEquals(9, ConverterCategory.entries.size)
        ConverterCategory.entries.filter { it != ConverterCategory.TIP }.forEach {
            val pair = catalog.defaultPair(it)!!
            assertEquals(it, pair.first.category)
            assertEquals(it, pair.second.category)
        }
    }

    @Test fun length() {
        assertEquals("1609.344", conv("1", "mile", "meter"))
        assertEquals("12", conv("1", "foot", "inch"))
        assertEquals("1000000000", conv("1", "meter", "nanometer"))
        assertEquals("1.852", conv("1", "nautical_mile", "kilometer"))
        assertEquals("0", conv("0", "meter", "foot"))
    }

    @Test fun area() {
        assertEquals("10000", conv("1", "hectare", "square_meter"))
        assertEquals("640", conv("1", "square_mile", "acre"))
        assertEquals("144", conv("1", "square_foot", "square_inch"))
    }

    @Test fun volumeAndMass() {
        assertEquals("3.785411784", conv("1", "us_gallon", "liter"))
        assertEquals("8", conv("1", "us_cup", "fluid_ounce"))
        assertEquals("16", conv("1", "us_pint", "fluid_ounce"))
        assertEquals("4", conv("1", "us_gallon", "us_quart"))
        assertEquals("1000", conv("1", "liter", "cubic_centimeter"))
        assertEquals("14", conv("1", "stone", "pound"))
        assertEquals("16", conv("1", "pound", "ounce"))
        assertEquals("1000000000", conv("1", "kilogram", "microgram"))
    }

    @Test fun temperature() {
        assertEquals("212", conv("100", "celsius", "fahrenheit"))
        assertEquals("0", conv("32", "fahrenheit", "celsius"))
        assertEquals("273.15", conv("0", "celsius", "kelvin"))
        assertEquals("-40", conv("-40", "celsius", "fahrenheit"))
        assertEquals("-459.67", conv("0", "kelvin", "fahrenheit"))
        assertEquals("37", conv("98.6", "fahrenheit", "celsius"))
        assertEquals(ConversionError.BELOW_ABSOLUTE_ZERO.name, conv("-300", "celsius", "kelvin"))
        assertEquals(ConversionError.BELOW_ABSOLUTE_ZERO.name, conv("-1", "kelvin", "celsius"))
    }

    @Test fun dataDecimalVsBinary() {
        assertEquals("1000", conv("1", "megabyte", "kilobyte"))
        assertEquals("1024", conv("1", "mebibyte", "kibibyte"))
        assertEquals("8", conv("1", "byte", "bit"))
        assertEquals("1.048576", conv("1", "mebibyte", "megabyte"))
        assertEquals("0.931322574615", conv("1", "gigabyte", "gibibyte"))
        assertEquals("1000", conv("1", "petabyte", "terabyte"))
    }

    @Test fun speedAndTime() {
        assertEquals("27.7777777778", conv("100", "kilometer_per_hour", "meter_per_second"))
        assertEquals("100", conv("27.77777777777777777777777777777778", "meter_per_second", "kilometer_per_hour"))
        assertEquals("1.852", conv("1", "knot", "kilometer_per_hour"))
        assertEquals("1.609344", conv("1", "mile_per_hour", "kilometer_per_hour"))
        assertEquals("3600", conv("1", "hour", "second"))
        assertEquals("30", conv("1", "month", "day"))
        assertEquals("365", conv("1", "year", "day"))
        assertEquals("1000000", conv("1", "millisecond", "nanosecond"))
        assertTrue(catalog.find("month")!!.isApproximate)
        assertTrue(catalog.find("year")!!.isApproximate)
    }

    @Test fun negativeRejectedOutsideTemperature() {
        assertEquals(ConversionError.NEGATIVE_NOT_ALLOWED.name, conv("-1", "meter", "foot"))
        assertEquals(ConversionError.INCOMPATIBLE_UNITS, (convert(BigDecimal.ONE, catalog.find("meter")!!, catalog.find("liter")!!) as ConversionResult.Failure).error)
    }

    @Test fun tipCalculation() {
        val tip = CalculateTipUseCase()
        val r = tip(TipInput(BigDecimal("100"), BigDecimal("15"), 4))!!
        assertEquals(BigDecimal("15.00"), r.tipAmount)
        assertEquals(BigDecimal("115.00"), r.total)
        assertEquals(BigDecimal("3.75"), r.tipPerPerson)
        assertEquals(BigDecimal("28.75"), r.totalPerPerson)

        val odd = tip(TipInput(BigDecimal("47.30"), BigDecimal("18"), 3))!!
        assertEquals(BigDecimal("8.51"), odd.tipAmount)
        assertEquals(BigDecimal("55.81"), odd.total)
        assertEquals(BigDecimal("2.84"), odd.tipPerPerson)
        assertEquals(BigDecimal("18.60"), odd.totalPerPerson)

        val zero = tip(TipInput(BigDecimal.ZERO, BigDecimal("20"), 1))!!
        assertEquals(BigDecimal("0.00"), zero.total)

        assertNull(tip(TipInput(BigDecimal("10"), BigDecimal("10"), 0)))
        assertNull(tip(TipInput(BigDecimal("-10"), BigDecimal("10"), 1)))
    }
}
