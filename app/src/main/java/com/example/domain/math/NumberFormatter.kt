package com.example.domain.math

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object NumberFormatter {

    fun formatDecimal(value: Double, precision: Int = 4, useGrouping: Boolean = true): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Infinity"

        val clampedPrecision = precision.coerceIn(0, 10)
        val cleaned = if (abs(value) < 1e-12) 0.0 else value
        val nearestLong = kotlin.math.round(cleaned)
        val finalVal = if (abs(cleaned - nearestLong) < 1e-11 && abs(nearestLong) < 1e14) {
            nearestLong
        } else {
            cleaned
        }

        if (abs(finalVal) >= 1e13 || (finalVal != 0.0 && abs(finalVal) < 1e-7)) {
            return String.format(java.util.Locale.US, "%.${clampedPrecision.coerceAtMost(6)}E", finalVal)
        }

        val bd = BigDecimal.valueOf(finalVal)
            .setScale(clampedPrecision, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = if (bd.compareTo(BigDecimal.ZERO) == 0) "0" else bd.toPlainString()

        if (!useGrouping) return plain

        val parts = plain.split(".")
        val intPart = parts[0]
        val isNegative = intPart.startsWith("-")
        val digits = if (isNegative) intPart.substring(1) else intPart
        val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
        val signed = if (isNegative) "-$grouped" else grouped
        return if (parts.size > 1) "$signed.${parts[1]}" else signed
    }

    fun formatInr(amount: Double, precision: Int = 2): String {
        if (amount.isNaN() || amount.isInfinite()) return "₹0"
        val isNegative = amount < 0
        val absVal = abs(amount)
        val bd = BigDecimal.valueOf(absVal)
            .setScale(precision.coerceIn(0, 4), RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = if (bd.compareTo(BigDecimal.ZERO) == 0) "0" else bd.toPlainString()
        val parts = plain.split(".")
        val grouped = formatIndianDigits(parts[0])
        val decimalSuffix = if (parts.size > 1) ".${parts[1]}" else ""
        return (if (isNegative) "-₹" else "₹") + grouped + decimalSuffix
    }

    fun formatInrWhole(amount: Long): String {
        val isNegative = amount < 0
        val digits = abs(amount).toString()
        val grouped = formatIndianDigits(digits)
        return (if (isNegative) "-₹" else "₹") + grouped
    }

    fun formatIndianDigits(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val pairs = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$pairs,$lastThree"
    }

    fun numberToIndianWords(amount: Long): String {
        if (amount == 0L) return "Zero Rupees Only"
        val prefix = if (amount < 0L) "Minus " else ""
        var n = abs(amount)
        if (n > 99_99_99_999_99L) return "${prefix}${formatInrWhole(n)} Only"

        val units = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf(
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
        )

        fun twoDigits(num: Int): String {
            return when {
                num == 0 -> ""
                num < 20 -> units[num]
                else -> tens[num / 10] + if (num % 10 != 0) " ${units[num % 10]}" else ""
            }
        }

        fun threeDigits(num: Int): String {
            val h = num / 100
            val rem = num % 100
            val hStr = if (h > 0) "${units[h]} Hundred" else ""
            val remStr = twoDigits(rem)
            return listOf(hStr, remStr).filter { it.isNotEmpty() }.joinToString(" ")
        }

        val parts = mutableListOf<String>()
        val arab = n / 1_00_00_00_000L
        n %= 1_00_00_00_000L
        if (arab > 0) parts += "${twoDigits(arab.toInt())} Arab"

        val crore = n / 1_00_00_000L
        n %= 1_00_00_000L
        if (crore > 0) parts += "${twoDigits(crore.toInt())} Crore"

        val lakh = n / 1_00_000L
        n %= 1_00_000L
        if (lakh > 0) parts += "${twoDigits(lakh.toInt())} Lakh"

        val thousand = n / 1000L
        n %= 1000L
        if (thousand > 0) parts += "${twoDigits(thousand.toInt())} Thousand"

        if (n > 0) parts += threeDigits(n.toInt())

        val suffix = if (abs(amount) == 1L) "Rupee Only" else "Rupees Only"
        return "$prefix${parts.joinToString(" ")} $suffix"
    }
}
