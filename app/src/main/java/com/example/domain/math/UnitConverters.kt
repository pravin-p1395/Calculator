package com.example.domain.math

import java.math.BigInteger
import kotlin.math.PI

data class UnitDef(
    val id: String,
    val label: String,
    val symbol: String,
    val factorToBase: Double
)

data class CurrencyDef(
    val code: String,
    val name: String,
    val symbol: String,
    val unitsPerUsd: Double
)

enum class TempUnit(val label: String, val symbol: String) {
    CELSIUS("Celsius", "°C"),
    FAHRENHEIT("Fahrenheit", "°F"),
    KELVIN("Kelvin", "K")
}

enum class AreaShape(val label: String, val param1: String, val param2: String? = null, val param3: String? = null) {
    RECTANGLE("Rectangle", "Length", "Width"),
    SQUARE("Square", "Side"),
    CIRCLE("Circle", "Radius"),
    TRIANGLE("Triangle", "Base", "Height"),
    TRAPEZOID("Trapezoid", "Base A", "Base B", "Height"),
    PARALLELOGRAM("Parallelogram", "Base", "Height")
}

enum class NumberBase(val label: String, val radix: Int, val prefix: String) {
    BINARY("Binary (Base 2)", 2, "0b"),
    OCTAL("Octal (Base 8)", 8, "0o"),
    DECIMAL("Decimal (Base 10)", 10, ""),
    HEX("Hexadecimal (Base 16)", 16, "0x")
}

data class TimeDuration(
    val isNegative: Boolean,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalSeconds: Long
)

object UnitConverters {

    const val CURRENCY_RATE_DATE = "Dec 2026 (Offline Fixed Reference Rates)"

    val currencies: List<CurrencyDef> = listOf(
        CurrencyDef("INR", "Indian Rupee", "₹", 84.80),
        CurrencyDef("USD", "US Dollar", "$", 1.00),
        CurrencyDef("EUR", "Euro", "€", 0.95),
        CurrencyDef("GBP", "British Pound", "£", 0.79),
        CurrencyDef("AED", "UAE Dirham", "د.إ", 3.6725),
        CurrencyDef("JPY", "Japanese Yen", "¥", 151.50),
        CurrencyDef("SGD", "Singapore Dollar", "S$", 1.34),
        CurrencyDef("AUD", "Australian Dollar", "A$", 1.56),
        CurrencyDef("CAD", "Canadian Dollar", "C$", 1.41),
        CurrencyDef("CHF", "Swiss Franc", "Fr", 0.88),
        CurrencyDef("CNY", "Chinese Yuan", "¥", 7.26),
        CurrencyDef("SAR", "Saudi Riyal", "﷼", 3.75)
    )

    val lengthUnits: List<UnitDef> = listOf(
        UnitDef("mm", "Millimeter", "mm", 0.001),
        UnitDef("cm", "Centimeter", "cm", 0.01),
        UnitDef("m", "Meter", "m", 1.0),
        UnitDef("km", "Kilometer", "km", 1000.0),
        UnitDef("in", "Inch", "in", 0.0254),
        UnitDef("ft", "Foot", "ft", 0.3048),
        UnitDef("yd", "Yard", "yd", 0.9144),
        UnitDef("mi", "Mile", "mi", 1609.344),
        UnitDef("nmi", "Nautical Mile", "nmi", 1852.0)
    )

    val massUnits: List<UnitDef> = listOf(
        UnitDef("mg", "Milligram", "mg", 0.000001),
        UnitDef("g", "Gram", "g", 0.001),
        UnitDef("kg", "Kilogram", "kg", 1.0),
        UnitDef("q", "Quintal", "q", 100.0),
        UnitDef("t", "Metric Ton", "t", 1000.0),
        UnitDef("oz", "Ounce", "oz", 0.028349523125),
        UnitDef("lb", "Pound", "lb", 0.45359237),
        UnitDef("st", "Stone", "st", 6.35029318)
    )

    val areaUnits: List<UnitDef> = listOf(
        UnitDef("sqcm", "Square Centimeter", "cm²", 0.0001),
        UnitDef("sqm", "Square Meter", "m²", 1.0),
        UnitDef("sqkm", "Square Kilometer", "km²", 1_000_000.0),
        UnitDef("sqft", "Square Foot", "ft²", 0.09290304),
        UnitDef("sqyd", "Square Yard", "yd²", 0.83612736),
        UnitDef("sqin", "Square Inch", "in²", 0.00064516),
        UnitDef("acre", "Acre", "ac", 4046.8564224),
        UnitDef("hectare", "Hectare", "ha", 10_000.0),
        UnitDef("sqmi", "Square Mile", "mi²", 2_589_988.110336)
    )

    val speedUnits: List<UnitDef> = listOf(
        UnitDef("mps", "Meters / sec", "m/s", 1.0),
        UnitDef("kmh", "Kilometers / hour", "km/h", 1.0 / 3.6),
        UnitDef("mph", "Miles / hour", "mph", 0.44704),
        UnitDef("knot", "Knot", "kn", 0.5144444444),
        UnitDef("fps", "Feet / sec", "ft/s", 0.3048),
        UnitDef("mach", "Mach (Sea Level)", "Ma", 340.29)
    )

    val volumeUnits: List<UnitDef> = listOf(
        UnitDef("ml", "Milliliter", "mL", 0.001),
        UnitDef("l", "Liter", "L", 1.0),
        UnitDef("m3", "Cubic Meter", "m³", 1000.0),
        UnitDef("cm3", "Cubic Centimeter", "cm³", 0.001),
        UnitDef("usgal", "US Gallon", "gal (US)", 3.785411784),
        UnitDef("ukgal", "UK Gallon", "gal (UK)", 4.54609),
        UnitDef("floz", "Fluid Ounce (US)", "fl oz", 0.0295735295625),
        UnitDef("cup", "Cup (US)", "cup", 0.2365882365),
        UnitDef("pt", "Pint (US)", "pt", 0.473176473),
        UnitDef("qt", "Quart (US)", "qt", 0.946352946)
    )

    val timeUnits: List<UnitDef> = listOf(
        UnitDef("ms", "Millisecond", "ms", 0.001),
        UnitDef("s", "Second", "s", 1.0),
        UnitDef("min", "Minute", "min", 60.0),
        UnitDef("hr", "Hour", "hr", 3600.0),
        UnitDef("day", "Day", "d", 86400.0),
        UnitDef("wk", "Week", "wk", 604800.0),
        UnitDef("mo", "Month (30d)", "mo", 2_592_000.0),
        UnitDef("yr", "Year (365d)", "yr", 31_536_000.0)
    )

    val dataStorageUnits: List<UnitDef> = listOf(
        UnitDef("bit", "Bit", "b", 0.125),
        UnitDef("byte", "Byte", "B", 1.0),
        UnitDef("kb", "Kilobyte (SI)", "KB", 1000.0),
        UnitDef("mb", "Megabyte (SI)", "MB", 1_000_000.0),
        UnitDef("gb", "Gigabyte (SI)", "GB", 1_000_000_000.0),
        UnitDef("tb", "Terabyte (SI)", "TB", 1_000_000_000_000.0),
        UnitDef("pb", "Petabyte (SI)", "PB", 1_000_000_000_000_000.0),
        UnitDef("kib", "Kibibyte", "KiB", 1024.0),
        UnitDef("mib", "Mebibyte", "MiB", 1_048_576.0),
        UnitDef("gib", "Gibibyte", "GiB", 1_073_741_824.0),
        UnitDef("tib", "Tebibyte", "TiB", 1_099_511_627_776.0)
    )

    fun convertUnit(value: Double, from: UnitDef, to: UnitDef): Double {
        if (from.id == to.id) return value
        val baseValue = value * from.factorToBase
        return baseValue / to.factorToBase
    }

    fun convertCurrency(amount: Double, from: CurrencyDef, to: CurrencyDef): Double {
        if (from.code == to.code) return amount
        val usdAmount = amount / from.unitsPerUsd
        return usdAmount * to.unitsPerUsd
    }

    fun convertTemperature(value: Double, from: TempUnit, to: TempUnit): Double {
        if (from == to) return value
        val celsius = when (from) {
            TempUnit.CELSIUS -> value
            TempUnit.FAHRENHEIT -> (value - 32.0) * 5.0 / 9.0
            TempUnit.KELVIN -> value - 273.15
        }
        return when (to) {
            TempUnit.CELSIUS -> celsius
            TempUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
            TempUnit.KELVIN -> celsius + 273.15
        }
    }

    fun calculateShapeArea(shape: AreaShape, p1: Double, p2: Double = 0.0, p3: Double = 0.0): Double? {
        if (p1 < 0 || p2 < 0 || p3 < 0) return null
        return when (shape) {
            AreaShape.RECTANGLE -> p1 * p2
            AreaShape.SQUARE -> p1 * p1
            AreaShape.CIRCLE -> PI * p1 * p1
            AreaShape.TRIANGLE -> 0.5 * p1 * p2
            AreaShape.TRAPEZOID -> 0.5 * (p1 + p2) * p3
            AreaShape.PARALLELOGRAM -> p1 * p2
        }
    }

    fun calculateTimeArithmetic(
        h1: Long, m1: Long, s1: Long,
        h2: Long, m2: Long, s2: Long,
        isAdd: Boolean
    ): TimeDuration {
        val t1 = h1 * 3600L + m1 * 60L + s1
        val t2 = h2 * 3600L + m2 * 60L + s2
        val diff = if (isAdd) t1 + t2 else t1 - t2
        val negative = diff < 0
        val absSec = kotlin.math.abs(diff)
        val hours = absSec / 3600L
        val mins = (absSec % 3600L) / 60L
        val secs = absSec % 60L
        return TimeDuration(negative, hours, mins, secs, diff)
    }

    fun isValidNumberForBase(raw: String, base: NumberBase): Boolean {
        val cleaned = raw.trim().uppercase()
        if (cleaned.isEmpty()) return true
        val body = if (cleaned.startsWith("-")) cleaned.substring(1) else cleaned
        if (body.isEmpty()) return true
        return body.all { ch ->
            when (base) {
                NumberBase.BINARY -> ch == '0' || ch == '1'
                NumberBase.OCTAL -> ch in '0'..'7'
                NumberBase.DECIMAL -> ch in '0'..'9'
                NumberBase.HEX -> ch in '0'..'9' || ch in 'A'..'F'
            }
        }
    }

    fun convertNumberSystem(raw: String, from: NumberBase): Map<NumberBase, String>? {
        val cleaned = raw.trim().uppercase()
        if (cleaned.isEmpty() || cleaned == "-") return null
        if (!isValidNumberForBase(cleaned, from)) return null
        return try {
            val value = BigInteger(cleaned, from.radix)
            mapOf(
                NumberBase.BINARY to value.toString(2),
                NumberBase.OCTAL to value.toString(8),
                NumberBase.DECIMAL to value.toString(10),
                NumberBase.HEX to value.toString(16).uppercase()
            )
        } catch (_: Exception) {
            null
        }
    }
}
