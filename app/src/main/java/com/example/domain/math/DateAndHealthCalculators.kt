package com.example.domain.math

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class SimpleDate(val year: Int, val month: Int, val day: Int) : Comparable<SimpleDate> {
    override fun compareTo(other: SimpleDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }

    fun formatted(): String {
        val monthNames = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val m = monthNames.getOrElse(month - 1) { "Jan" }
        return String.format(Locale.US, "%02d %s %04d", day, m, year)
    }

    fun dayOfWeekName(): String {
        val cal = toCalendar()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Sunday"
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> ""
        }
    }

    fun toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun toEpochMillisUtc(): Long {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromEpochMillisUtc(millis: Long): SimpleDate {
            val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = millis
            }
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun isLeapYear(year: Int): Boolean {
            return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year)) 29 else 28
                else -> 30
            }
        }
    }
}

data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val nextBirthdayMonths: Int,
    val nextBirthdayDays: Int,
    val nextBirthdayDayOfWeek: String
)

data class DateDiffResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDaysAfterWeeks: Long,
    val weekdaysCount: Long,
    val weekendDaysCount: Long
)

enum class BmiCategory(val label: String) {
    UNDERWEIGHT("Underweight"),
    NORMAL("Normal Weight"),
    OVERWEIGHT("Overweight"),
    OBESE("Obese")
}

data class BmiResult(
    val bmi: Double,
    val category: BmiCategory,
    val minHealthyKg: Double,
    val maxHealthyKg: Double
)

object DateAndHealthCalculators {

    fun calculateDateDiff(start: SimpleDate, end: SimpleDate): DateDiffResult {
        val (from, to) = if (start <= end) start to end else end to start

        var years = to.year - from.year
        var months = to.month - from.month
        var days = to.day - from.day

        if (days < 0) {
            months--
            val prevMonth = if (to.month == 1) 12 else to.month - 1
            val prevYear = if (to.month == 1) to.year - 1 else to.year
            days += SimpleDate.daysInMonth(prevYear, prevMonth)
        }
        if (months < 0) {
            years--
            months += 12
        }

        val totalDays = abs(to.toEpochMillisUtc() - from.toEpochMillisUtc()) / 86_400_000L
        val totalWeeks = totalDays / 7L
        val remDays = totalDays % 7L

        // Exact weekday / weekend count
        val fullWeeks = totalDays / 7L
        var weekdays = fullWeeks * 5L
        var weekends = fullWeeks * 2L
        val cal = from.toCalendar()
        for (i in 0 until remDays.toInt()) {
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                weekends++
            } else {
                weekdays++
            }
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        return DateDiffResult(
            years = years,
            months = months,
            days = days,
            totalDays = totalDays,
            totalWeeks = totalWeeks,
            remainingDaysAfterWeeks = remDays,
            weekdaysCount = weekdays,
            weekendDaysCount = weekends
        )
    }

    fun calculateAge(dob: SimpleDate, asOf: SimpleDate): AgeResult? {
        if (dob > asOf) return null
        val diff = calculateDateDiff(dob, asOf)
        val totalMonths = diff.years.toLong() * 12L + diff.months.toLong()
        val totalHours = diff.totalDays * 24L

        // Next birthday
        var nextYear = asOf.year
        var bDay = dob.day
        if (dob.month == 2 && dob.day == 29 && !SimpleDate.isLeapYear(nextYear)) {
            bDay = 28
        }
        var nextBirthday = SimpleDate(nextYear, dob.month, bDay)
        if (nextBirthday <= asOf) {
            nextYear++
            bDay = if (dob.month == 2 && dob.day == 29 && !SimpleDate.isLeapYear(nextYear)) 28 else dob.day
            nextBirthday = SimpleDate(nextYear, dob.month, bDay)
        }
        val bDiff = calculateDateDiff(asOf, nextBirthday)

        return AgeResult(
            years = diff.years,
            months = diff.months,
            days = diff.days,
            totalMonths = totalMonths,
            totalWeeks = diff.totalWeeks,
            totalDays = diff.totalDays,
            totalHours = totalHours,
            nextBirthdayMonths = bDiff.months + bDiff.years * 12,
            nextBirthdayDays = bDiff.days,
            nextBirthdayDayOfWeek = nextBirthday.dayOfWeekName()
        )
    }

    fun addOrSubtractDate(
        start: SimpleDate,
        years: Int,
        months: Int,
        weeks: Int,
        days: Int,
        isAdd: Boolean
    ): SimpleDate {
        val sign = if (isAdd) 1 else -1
        val cal = start.toCalendar()
        cal.add(Calendar.YEAR, years * sign)
        cal.add(Calendar.MONTH, months * sign)
        cal.add(Calendar.DAY_OF_MONTH, (weeks * 7 + days) * sign)
        return SimpleDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult? {
        if (weightKg <= 0 || heightCm <= 0) return null
        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)
        val category = when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi < 25.0 -> BmiCategory.NORMAL
            bmi < 30.0 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }
        val minKg = 18.5 * heightM * heightM
        val maxKg = 24.9 * heightM * heightM
        return BmiResult(
            bmi = bmi,
            category = category,
            minHealthyKg = minKg,
            maxHealthyKg = maxKg
        )
    }
}
