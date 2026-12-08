package com.omarkarimli.calculator.presentation.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.engine.MathFunction
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.CalculationError
import com.omarkarimli.calculator.domain.model.ConversionError
import com.omarkarimli.calculator.domain.model.ConverterCategory
import com.omarkarimli.calculator.domain.model.ThemeMode

/** Maps domain values to their localized string resources. */
object Strings {

    @StringRes
    fun error(error: CalculationError): Int = when (error) {
        CalculationError.SYNTAX -> R.string.error_syntax
        CalculationError.DIVISION_BY_ZERO -> R.string.error_division_by_zero
        CalculationError.DOMAIN -> R.string.error_domain
        CalculationError.OVERFLOW -> R.string.error_overflow
    }

    @StringRes
    fun conversionError(error: ConversionError): Int = when (error) {
        ConversionError.BELOW_ABSOLUTE_ZERO -> R.string.error_below_absolute_zero
        ConversionError.NEGATIVE_NOT_ALLOWED -> R.string.error_negative_value
        ConversionError.INCOMPATIBLE_UNITS -> R.string.error_incompatible_units
    }

    @StringRes
    fun category(category: ConverterCategory): Int = when (category) {
        ConverterCategory.AREA -> R.string.category_area
        ConverterCategory.LENGTH -> R.string.category_length
        ConverterCategory.TEMPERATURE -> R.string.category_temperature
        ConverterCategory.VOLUME -> R.string.category_volume
        ConverterCategory.MASS -> R.string.category_mass
        ConverterCategory.DATA -> R.string.category_data
        ConverterCategory.SPEED -> R.string.category_speed
        ConverterCategory.TIME -> R.string.category_time
        ConverterCategory.TIP -> R.string.category_tip
    }

    @StringRes
    fun theme(mode: ThemeMode): Int = when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

    @StringRes
    fun language(language: AppLanguage): Int = when (language) {
        AppLanguage.SYSTEM -> R.string.language_system
        AppLanguage.ENGLISH -> R.string.language_english
        AppLanguage.AZERBAIJANI -> R.string.language_azerbaijani
        AppLanguage.RUSSIAN -> R.string.language_russian
    }

    @StringRes
    fun functionLabel(function: MathFunction): Int = when (function) {
        MathFunction.SIN -> R.string.fn_sin
        MathFunction.COS -> R.string.fn_cos
        MathFunction.TAN -> R.string.fn_tan
        MathFunction.ASIN -> R.string.fn_asin
        MathFunction.ACOS -> R.string.fn_acos
        MathFunction.ATAN -> R.string.fn_atan
        MathFunction.SINH -> R.string.fn_sinh
        MathFunction.COSH -> R.string.fn_cosh
        MathFunction.TANH -> R.string.fn_tanh
        MathFunction.LOG -> R.string.fn_log
        MathFunction.LN -> R.string.fn_ln
        MathFunction.LOG2 -> R.string.fn_log2
        MathFunction.ABS -> R.string.fn_abs
    }

    @StringRes
    fun functionDescription(function: MathFunction): Int = when (function) {
        MathFunction.SIN -> R.string.cd_sin
        MathFunction.COS -> R.string.cd_cos
        MathFunction.TAN -> R.string.cd_tan
        MathFunction.ASIN -> R.string.cd_asin
        MathFunction.ACOS -> R.string.cd_acos
        MathFunction.ATAN -> R.string.cd_atan
        MathFunction.SINH -> R.string.cd_sinh
        MathFunction.COSH -> R.string.cd_cosh
        MathFunction.TANH -> R.string.cd_tanh
        MathFunction.LOG -> R.string.cd_log
        MathFunction.LN -> R.string.cd_ln
        MathFunction.LOG2 -> R.string.cd_log2
        MathFunction.ABS -> R.string.cd_abs
    }

    @StringRes
    fun unitName(id: String): Int = when (id) {
        "square_meter" -> R.string.unit_square_meter
        "square_kilometer" -> R.string.unit_square_kilometer
        "square_centimeter" -> R.string.unit_square_centimeter
        "square_millimeter" -> R.string.unit_square_millimeter
        "square_mile" -> R.string.unit_square_mile
        "square_yard" -> R.string.unit_square_yard
        "square_foot" -> R.string.unit_square_foot
        "square_inch" -> R.string.unit_square_inch
        "hectare" -> R.string.unit_hectare
        "acre" -> R.string.unit_acre
        "meter" -> R.string.unit_meter
        "kilometer" -> R.string.unit_kilometer
        "centimeter" -> R.string.unit_centimeter
        "millimeter" -> R.string.unit_millimeter
        "micrometer" -> R.string.unit_micrometer
        "nanometer" -> R.string.unit_nanometer
        "mile" -> R.string.unit_mile
        "yard" -> R.string.unit_yard
        "foot" -> R.string.unit_foot
        "inch" -> R.string.unit_inch
        "nautical_mile" -> R.string.unit_nautical_mile
        "celsius" -> R.string.unit_celsius
        "fahrenheit" -> R.string.unit_fahrenheit
        "kelvin" -> R.string.unit_kelvin
        "liter" -> R.string.unit_liter
        "milliliter" -> R.string.unit_milliliter
        "cubic_meter" -> R.string.unit_cubic_meter
        "cubic_centimeter" -> R.string.unit_cubic_centimeter
        "cubic_inch" -> R.string.unit_cubic_inch
        "cubic_foot" -> R.string.unit_cubic_foot
        "us_gallon" -> R.string.unit_us_gallon
        "us_quart" -> R.string.unit_us_quart
        "us_pint" -> R.string.unit_us_pint
        "us_cup" -> R.string.unit_us_cup
        "fluid_ounce" -> R.string.unit_fluid_ounce
        "kilogram" -> R.string.unit_kilogram
        "gram" -> R.string.unit_gram
        "milligram" -> R.string.unit_milligram
        "metric_ton" -> R.string.unit_metric_ton
        "pound" -> R.string.unit_pound
        "ounce" -> R.string.unit_ounce
        "stone" -> R.string.unit_stone
        "microgram" -> R.string.unit_microgram
        "bit" -> R.string.unit_bit
        "byte" -> R.string.unit_byte
        "kilobyte" -> R.string.unit_kilobyte
        "megabyte" -> R.string.unit_megabyte
        "gigabyte" -> R.string.unit_gigabyte
        "terabyte" -> R.string.unit_terabyte
        "petabyte" -> R.string.unit_petabyte
        "kibibyte" -> R.string.unit_kibibyte
        "mebibyte" -> R.string.unit_mebibyte
        "gibibyte" -> R.string.unit_gibibyte
        "tebibyte" -> R.string.unit_tebibyte
        "meter_per_second" -> R.string.unit_meter_per_second
        "kilometer_per_hour" -> R.string.unit_kilometer_per_hour
        "mile_per_hour" -> R.string.unit_mile_per_hour
        "foot_per_second" -> R.string.unit_foot_per_second
        "knot" -> R.string.unit_knot
        "nanosecond" -> R.string.unit_nanosecond
        "microsecond" -> R.string.unit_microsecond
        "millisecond" -> R.string.unit_millisecond
        "second" -> R.string.unit_second
        "minute" -> R.string.unit_minute
        "hour" -> R.string.unit_hour
        "day" -> R.string.unit_day
        "week" -> R.string.unit_week
        "month" -> R.string.unit_month
        "year" -> R.string.unit_year
        else -> error("Unknown unit $id")
    }

    @StringRes
    fun unitSymbol(id: String): Int = when (id) {
        "square_meter" -> R.string.unit_symbol_square_meter
        "square_kilometer" -> R.string.unit_symbol_square_kilometer
        "square_centimeter" -> R.string.unit_symbol_square_centimeter
        "square_millimeter" -> R.string.unit_symbol_square_millimeter
        "square_mile" -> R.string.unit_symbol_square_mile
        "square_yard" -> R.string.unit_symbol_square_yard
        "square_foot" -> R.string.unit_symbol_square_foot
        "square_inch" -> R.string.unit_symbol_square_inch
        "hectare" -> R.string.unit_symbol_hectare
        "acre" -> R.string.unit_symbol_acre
        "meter" -> R.string.unit_symbol_meter
        "kilometer" -> R.string.unit_symbol_kilometer
        "centimeter" -> R.string.unit_symbol_centimeter
        "millimeter" -> R.string.unit_symbol_millimeter
        "micrometer" -> R.string.unit_symbol_micrometer
        "nanometer" -> R.string.unit_symbol_nanometer
        "mile" -> R.string.unit_symbol_mile
        "yard" -> R.string.unit_symbol_yard
        "foot" -> R.string.unit_symbol_foot
        "inch" -> R.string.unit_symbol_inch
        "nautical_mile" -> R.string.unit_symbol_nautical_mile
        "celsius" -> R.string.unit_symbol_celsius
        "fahrenheit" -> R.string.unit_symbol_fahrenheit
        "kelvin" -> R.string.unit_symbol_kelvin
        "liter" -> R.string.unit_symbol_liter
        "milliliter" -> R.string.unit_symbol_milliliter
        "cubic_meter" -> R.string.unit_symbol_cubic_meter
        "cubic_centimeter" -> R.string.unit_symbol_cubic_centimeter
        "cubic_inch" -> R.string.unit_symbol_cubic_inch
        "cubic_foot" -> R.string.unit_symbol_cubic_foot
        "us_gallon" -> R.string.unit_symbol_us_gallon
        "us_quart" -> R.string.unit_symbol_us_quart
        "us_pint" -> R.string.unit_symbol_us_pint
        "us_cup" -> R.string.unit_symbol_us_cup
        "fluid_ounce" -> R.string.unit_symbol_fluid_ounce
        "kilogram" -> R.string.unit_symbol_kilogram
        "gram" -> R.string.unit_symbol_gram
        "milligram" -> R.string.unit_symbol_milligram
        "metric_ton" -> R.string.unit_symbol_metric_ton
        "pound" -> R.string.unit_symbol_pound
        "ounce" -> R.string.unit_symbol_ounce
        "stone" -> R.string.unit_symbol_stone
        "microgram" -> R.string.unit_symbol_microgram
        "bit" -> R.string.unit_symbol_bit
        "byte" -> R.string.unit_symbol_byte
        "kilobyte" -> R.string.unit_symbol_kilobyte
        "megabyte" -> R.string.unit_symbol_megabyte
        "gigabyte" -> R.string.unit_symbol_gigabyte
        "terabyte" -> R.string.unit_symbol_terabyte
        "petabyte" -> R.string.unit_symbol_petabyte
        "kibibyte" -> R.string.unit_symbol_kibibyte
        "mebibyte" -> R.string.unit_symbol_mebibyte
        "gibibyte" -> R.string.unit_symbol_gibibyte
        "tebibyte" -> R.string.unit_symbol_tebibyte
        "meter_per_second" -> R.string.unit_symbol_meter_per_second
        "kilometer_per_hour" -> R.string.unit_symbol_kilometer_per_hour
        "mile_per_hour" -> R.string.unit_symbol_mile_per_hour
        "foot_per_second" -> R.string.unit_symbol_foot_per_second
        "knot" -> R.string.unit_symbol_knot
        "nanosecond" -> R.string.unit_symbol_nanosecond
        "microsecond" -> R.string.unit_symbol_microsecond
        "millisecond" -> R.string.unit_symbol_millisecond
        "second" -> R.string.unit_symbol_second
        "minute" -> R.string.unit_symbol_minute
        "hour" -> R.string.unit_symbol_hour
        "day" -> R.string.unit_symbol_day
        "week" -> R.string.unit_symbol_week
        "month" -> R.string.unit_symbol_month
        "year" -> R.string.unit_symbol_year
        else -> error("Unknown unit $id")
    }
}

/** Localized labels of all functions, used to render expressions in the user's notation. */
@Composable
@ReadOnlyComposable
fun functionLabels(): Map<MathFunction, String> =
    MathFunction.entries.associateWith { stringResource(Strings.functionLabel(it)) }
