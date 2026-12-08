package com.example.domain.math

import kotlin.math.abs
import kotlin.math.pow

enum class PercentageMode { WHAT_IS_X_OF_Y, X_IS_WHAT_PCT_OF_Y, PCT_CHANGE }

data class PercentageResult(
    val primaryValue: Double,
    val secondaryText: String,
    val isIncrease: Boolean? = null
)

data class DiscountResult(
    val originalPrice: Double,
    val discountAmount: Double,
    val taxAmount: Double,
    val finalPrice: Double
)

enum class GstMode { EXCLUSIVE, INCLUSIVE }

data class GstResult(
    val netAmount: Double,
    val gstAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalAmount: Double
)

data class ProfitLossResult(
    val totalCost: Double,
    val totalSelling: Double,
    val difference: Double,
    val percentageOnCost: Double,
    val marginOnSelling: Double,
    val status: Status
) {
    enum class Status { PROFIT, LOSS, BREAK_EVEN }
}

data class EmiResult(
    val monthlyEmi: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val principalRatio: Float
)

data class LoanResult(
    val baseEmi: Double,
    val baseTotalInterest: Double,
    val processingFeeAmount: Double,
    val totalCostWithFee: Double,
    val actualMonthsWithPrepay: Int,
    val interestWithPrepay: Double,
    val interestSaved: Double,
    val monthsSaved: Int
)

data class SipResult(
    val totalInvested: Double,
    val estimatedReturns: Double,
    val maturityValue: Double,
    val investedRatio: Float
)

object FinancialCalculators {

    fun calculatePercentage(mode: PercentageMode, x: Double, y: Double): PercentageResult? {
        return when (mode) {
            PercentageMode.WHAT_IS_X_OF_Y -> {
                val res = (x / 100.0) * y
                PercentageResult(res, "$x% of $y")
            }
            PercentageMode.X_IS_WHAT_PCT_OF_Y -> {
                if (abs(y) < 1e-15) return null
                val res = (x / y) * 100.0
                PercentageResult(res, "$x out of $y")
            }
            PercentageMode.PCT_CHANGE -> {
                if (abs(x) < 1e-15) return null
                val res = ((y - x) / abs(x)) * 100.0
                PercentageResult(
                    primaryValue = res,
                    secondaryText = if (res >= 0) "Increase from $x to $y" else "Decrease from $x to $y",
                    isIncrease = res >= 0
                )
            }
        }
    }

    fun calculateDiscount(originalPrice: Double, discountPct: Double, taxPct: Double = 0.0): DiscountResult? {
        if (originalPrice < 0 || discountPct < 0 || discountPct > 100 || taxPct < 0) return null
        val discountAmt = originalPrice * (discountPct / 100.0)
        val afterDiscount = originalPrice - discountAmt
        val taxAmt = afterDiscount * (taxPct / 100.0)
        return DiscountResult(
            originalPrice = originalPrice,
            discountAmount = discountAmt,
            taxAmount = taxAmt,
            finalPrice = afterDiscount + taxAmt
        )
    }

    fun calculateGst(amount: Double, gstRatePct: Double, mode: GstMode): GstResult? {
        if (amount < 0 || gstRatePct < 0) return null
        return when (mode) {
            GstMode.EXCLUSIVE -> {
                val gst = amount * (gstRatePct / 100.0)
                val total = amount + gst
                GstResult(
                    netAmount = amount,
                    gstAmount = gst,
                    cgstAmount = gst / 2.0,
                    sgstAmount = gst / 2.0,
                    totalAmount = total
                )
            }
            GstMode.INCLUSIVE -> {
                val net = amount / (1.0 + gstRatePct / 100.0)
                val gst = amount - net
                GstResult(
                    netAmount = net,
                    gstAmount = gst,
                    cgstAmount = gst / 2.0,
                    sgstAmount = gst / 2.0,
                    totalAmount = amount
                )
            }
        }
    }

    fun calculateProfitLoss(costPrice: Double, sellingPrice: Double, quantity: Double = 1.0): ProfitLossResult? {
        if (costPrice <= 0 || sellingPrice < 0 || quantity <= 0) return null
        val totalCost = costPrice * quantity
        val totalSelling = sellingPrice * quantity
        val diff = totalSelling - totalCost
        val pctOnCost = (abs(diff) / totalCost) * 100.0
        val marginOnSell = if (totalSelling > 0) (abs(diff) / totalSelling) * 100.0 else 0.0
        val status = when {
            diff > 1e-9 -> ProfitLossResult.Status.PROFIT
            diff < -1e-9 -> ProfitLossResult.Status.LOSS
            else -> ProfitLossResult.Status.BREAK_EVEN
        }
        return ProfitLossResult(
            totalCost = totalCost,
            totalSelling = totalSelling,
            difference = abs(diff),
            percentageOnCost = pctOnCost,
            marginOnSelling = marginOnSell,
            status = status
        )
    }

    fun calculateEmi(principal: Double, annualRatePct: Double, tenureMonths: Int): EmiResult? {
        if (principal <= 0 || annualRatePct < 0 || tenureMonths <= 0) return null
        val monthlyRate = annualRatePct / 12.0 / 100.0
        val emi = if (monthlyRate == 0.0) {
            principal / tenureMonths
        } else {
            val factor = (1.0 + monthlyRate).pow(tenureMonths)
            (principal * monthlyRate * factor) / (factor - 1.0)
        }
        val totalPayment = emi * tenureMonths
        val totalInterest = (totalPayment - principal).coerceAtLeast(0.0)
        val ratio = if (totalPayment > 0) (principal / totalPayment).toFloat().coerceIn(0f, 1f) else 1f
        return EmiResult(
            monthlyEmi = emi,
            totalInterest = totalInterest,
            totalPayment = totalPayment,
            principalRatio = ratio
        )
    }

    fun calculateLoan(
        principal: Double,
        annualRatePct: Double,
        tenureMonths: Int,
        processingFeePct: Double = 0.0,
        extraMonthlyPrepay: Double = 0.0
    ): LoanResult? {
        val base = calculateEmi(principal, annualRatePct, tenureMonths) ?: return null
        if (processingFeePct < 0 || extraMonthlyPrepay < 0) return null
        val feeAmt = principal * (processingFeePct / 100.0)

        val monthlyRate = annualRatePct / 12.0 / 100.0
        var balance = principal
        var months = 0
        var totalInterestPrepay = 0.0

        if (extraMonthlyPrepay <= 0.0) {
            months = tenureMonths
            totalInterestPrepay = base.totalInterest
        } else {
            while (balance > 1e-6 && months < tenureMonths * 2) {
                val interestForMonth = balance * monthlyRate
                totalInterestPrepay += interestForMonth
                val payment = base.monthlyEmi + extraMonthlyPrepay
                val principalPaid = payment - interestForMonth
                if (principalPaid <= 0.0) {
                    months = tenureMonths
                    totalInterestPrepay = base.totalInterest
                    break
                }
                balance = (balance - principalPaid).coerceAtLeast(0.0)
                months++
            }
        }

        val interestSaved = (base.totalInterest - totalInterestPrepay).coerceAtLeast(0.0)
        val monthsSaved = (tenureMonths - months).coerceAtLeast(0)
        return LoanResult(
            baseEmi = base.monthlyEmi,
            baseTotalInterest = base.totalInterest,
            processingFeeAmount = feeAmt,
            totalCostWithFee = principal + totalInterestPrepay + feeAmt,
            actualMonthsWithPrepay = months,
            interestWithPrepay = totalInterestPrepay,
            interestSaved = interestSaved,
            monthsSaved = monthsSaved
        )
    }

    fun calculateSip(
        monthlyInvestment: Double,
        annualReturnPct: Double,
        years: Int,
        annualStepUpPct: Double = 0.0
    ): SipResult? {
        if (monthlyInvestment <= 0 || annualReturnPct < 0 || years <= 0 || annualStepUpPct < 0) return null
        val monthlyRate = annualReturnPct / 12.0 / 100.0
        var currentMonthly = monthlyInvestment
        var totalInvested = 0.0
        var balance = 0.0

        for (year in 1..years) {
            for (month in 1..12) {
                balance = (balance + currentMonthly) * (1.0 + monthlyRate)
                totalInvested += currentMonthly
            }
            if (annualStepUpPct > 0.0) {
                currentMonthly *= (1.0 + annualStepUpPct / 100.0)
            }
        }

        val gains = (balance - totalInvested).coerceAtLeast(0.0)
        val ratio = if (balance > 0) (totalInvested / balance).toFloat().coerceIn(0f, 1f) else 1f
        return SipResult(
            totalInvested = totalInvested,
            estimatedReturns = gains,
            maturityValue = balance,
            investedRatio = ratio
        )
    }
}
