package com.example

import com.example.domain.math.AreaShape
import com.example.domain.math.BmiCategory
import com.example.domain.math.DateAndHealthCalculators
import com.example.domain.math.EvalResult
import com.example.domain.math.ExpressionEvaluator
import com.example.domain.math.FinancialCalculators
import com.example.domain.math.GstMode
import com.example.domain.math.NoteCalculatorEngine
import com.example.domain.math.NumberBase
import com.example.domain.math.NumberFormatter
import com.example.domain.math.PercentageMode
import com.example.domain.math.ProfitLossResult
import com.example.domain.math.SimpleDate
import com.example.domain.math.TempUnit
import com.example.domain.math.UnitConverters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEnginesTest {

    @Test
    fun `expression evaluator handles BODMAS brackets decimals and scientific functions`() {
        val r1 = ExpressionEvaluator.evaluate("2+3×4") as EvalResult.Success
        assertEquals(14.0, r1.value, 1e-9)

        val r2 = ExpressionEvaluator.evaluate("(2+3)×(10−4)÷2") as EvalResult.Success
        assertEquals(15.0, r2.value, 1e-9)

        val r3 = ExpressionEvaluator.evaluate("0.1+0.2", precision = 4) as EvalResult.Success
        assertEquals("0.3", r3.formatted)

        val r4 = ExpressionEvaluator.evaluate("sin(30)+cos(60)", isDegreeMode = true) as EvalResult.Success
        assertEquals(1.0, r4.value, 1e-9)

        val r5 = ExpressionEvaluator.evaluate("5!+√(144)") as EvalResult.Success
        assertEquals(132.0, r5.value, 1e-9)

        val divZero = ExpressionEvaluator.evaluate("10÷0")
        assertTrue(divZero is EvalResult.Error)

        val negSqrt = ExpressionEvaluator.evaluate("√(-9)")
        assertTrue(negSqrt is EvalResult.Error)
    }

    @Test
    fun `note calculator computes ₹500 x 10 + ₹100 x 5 accurately`() {
        val summary = NoteCalculatorEngine.calculate(
            mapOf(500 to 10L, 100 to 5L)
        )
        assertEquals(5500L, summary.grandTotal)
        assertEquals(15L, summary.totalNotes)
        assertEquals("₹5,500", NumberFormatter.formatInrWhole(summary.grandTotal))
        assertEquals("Five Thousand Five Hundred Rupees Only", summary.amountInWords)
        assertTrue(summary.toFormattedReport().contains("₹500 × 10 = ₹5,000"))
        assertTrue(summary.toFormattedReport().contains("Grand Total = ₹5,500"))
        assertTrue(summary.toFormattedReport().contains("Total Notes = 15"))
    }

    @Test
    fun `financial calculators compute percentage discount gst profit loss emi loan and sip`() {
        val pct = FinancialCalculators.calculatePercentage(PercentageMode.WHAT_IS_X_OF_Y, 15.0, 200.0)!!
        assertEquals(30.0, pct.primaryValue, 1e-9)
        assertNull(FinancialCalculators.calculatePercentage(PercentageMode.X_IS_WHAT_PCT_OF_Y, 10.0, 0.0))

        val disc = FinancialCalculators.calculateDiscount(1000.0, 20.0, 10.0)!!
        assertEquals(200.0, disc.discountAmount, 1e-9)
        assertEquals(80.0, disc.taxAmount, 1e-9)
        assertEquals(880.0, disc.finalPrice, 1e-9)

        val gstExcl = FinancialCalculators.calculateGst(1000.0, 18.0, GstMode.EXCLUSIVE)!!
        assertEquals(180.0, gstExcl.gstAmount, 1e-9)
        assertEquals(1180.0, gstExcl.totalAmount, 1e-9)

        val gstIncl = FinancialCalculators.calculateGst(1180.0, 18.0, GstMode.INCLUSIVE)!!
        assertEquals(1000.0, gstIncl.netAmount, 1e-6)
        assertEquals(180.0, gstIncl.gstAmount, 1e-6)

        val pl = FinancialCalculators.calculateProfitLoss(800.0, 1000.0, 2.0)!!
        assertEquals(ProfitLossResult.Status.PROFIT, pl.status)
        assertEquals(400.0, pl.difference, 1e-9)
        assertEquals(25.0, pl.percentageOnCost, 1e-9)

        val emi = FinancialCalculators.calculateEmi(120_000.0, 0.0, 12)!!
        assertEquals(10_000.0, emi.monthlyEmi, 1e-9)

        val loan = FinancialCalculators.calculateLoan(500_000.0, 10.0, 60, 1.0, 2000.0)!!
        assertTrue(loan.interestSaved > 0.0)
        assertTrue(loan.monthsSaved > 0)

        val sip = FinancialCalculators.calculateSip(1000.0, 12.0, 1)!!
        assertEquals(12_000.0, sip.totalInvested, 1e-9)
        assertTrue(sip.maturityValue > 12_500.0)
    }

    @Test
    fun `date age and bmi calculators handle leap years and ranges`() {
        val diff = DateAndHealthCalculators.calculateDateDiff(
            SimpleDate(2024, 2, 28),
            SimpleDate(2024, 3, 1)
        )
        assertEquals(2L, diff.totalDays) // 2024 is leap year

        val age = DateAndHealthCalculators.calculateAge(
            SimpleDate(2000, 1, 1),
            SimpleDate(2026, 1, 1)
        )!!
        assertEquals(26, age.years)
        assertEquals(0, age.months)
        assertEquals(0, age.days)

        assertNull(DateAndHealthCalculators.calculateAge(SimpleDate(2030, 1, 1), SimpleDate(2026, 1, 1)))

        val bmi = DateAndHealthCalculators.calculateBmi(70.0, 175.0)!!
        assertEquals(BmiCategory.NORMAL, bmi.category)
        assertEquals(22.857, bmi.bmi, 1e-2)
    }

    @Test
    fun `unit converters currency temperature area time and number systems are accurate`() {
        assertEquals(212.0, UnitConverters.convertTemperature(100.0, TempUnit.CELSIUS, TempUnit.FAHRENHEIT), 1e-9)
        assertEquals(273.15, UnitConverters.convertTemperature(0.0, TempUnit.CELSIUS, TempUnit.KELVIN), 1e-9)

        val kmToM = UnitConverters.convertUnit(2.5, UnitConverters.lengthUnits[3], UnitConverters.lengthUnits[2])
        assertEquals(2500.0, kmToM, 1e-9)

        val circleArea = UnitConverters.calculateShapeArea(AreaShape.CIRCLE, 10.0)!!
        assertEquals(314.159265, circleArea, 1e-4)

        val timeAdd = UnitConverters.calculateTimeArithmetic(1, 45, 50, 0, 30, 20, isAdd = true)
        assertEquals(2L, timeAdd.hours)
        assertEquals(16L, timeAdd.minutes)
        assertEquals(10L, timeAdd.seconds)

        val bases = UnitConverters.convertNumberSystem("FF", NumberBase.HEX)!!
        assertEquals("255", bases[NumberBase.DECIMAL])
        assertEquals("11111111", bases[NumberBase.BINARY])
        assertEquals("377", bases[NumberBase.OCTAL])

        val usdToInr = UnitConverters.convertCurrency(10.0, UnitConverters.currencies[1], UnitConverters.currencies[0])
        assertNotNull(usdToInr)
        assertTrue(usdToInr > 800.0)
    }
}
