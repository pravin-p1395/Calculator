package com.example.ui.screens.tools

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.math.FinancialCalculators
import com.example.domain.math.NumberFormatter
import com.example.domain.model.ToolId
import com.example.ui.components.BreakdownRow
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientResultCard
import com.example.ui.components.ResultActionBar
import com.example.ui.components.SegmentedChoiceRow
import com.example.ui.components.ToolNumberInput
import com.example.ui.components.ToolScreenScaffold
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.performIfEnabled
import com.example.ui.components.shareText
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.LocalZyndxColors

@Composable
fun EmiCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var principalText by rememberSaveable { mutableStateOf("500000") }
    var rateText by rememberSaveable { mutableStateOf("9.5") }
    var tenureText by rememberSaveable { mutableStateOf("5") }
    var tenureUnitIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Years, 1 = Months

    val principal = principalText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val rawTenure = tenureText.toIntOrNull()
    val tenureMonths = if (rawTenure != null) {
        if (tenureUnitIdx == 0) rawTenure * 12 else rawTenure
    } else null

    val res = if (principal != null && rate != null && tenureMonths != null) {
        FinancialCalculators.calculateEmi(principal, rate, tenureMonths)
    } else null

    ToolScreenScaffold(
        title = "EMI Calculator",
        subtitle = "Monthly Loan Installment",
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = principalText,
                onValueChange = { principalText = sanitizeDecimalInput(it) },
                label = "Loan Amount",
                prefix = "₹",
                testTag = "emi_principal_input"
            )
            ToolNumberInput(
                value = rateText,
                onValueChange = { rateText = sanitizeDecimalInput(it) },
                label = "Annual Interest Rate",
                suffix = "% p.a.",
                testTag = "emi_rate_input"
            )
            SegmentedChoiceRow(
                options = listOf("Tenure in Years", "Tenure in Months"),
                selectedIndex = tenureUnitIdx,
                onSelect = {
                    haptics.performIfEnabled(hapticsEnabled)
                    tenureUnitIdx = it
                }
            )
            ToolNumberInput(
                value = tenureText,
                onValueChange = { tenureText = it.filter { c -> c.isDigit() }.take(4) },
                label = if (tenureUnitIdx == 0) "Loan Tenure (Years)" else "Loan Tenure (Months)",
                testTag = "emi_tenure_input"
            )
        }

        GradientResultCard(
            title = "Monthly EMI",
            primaryValue = res?.let { NumberFormatter.formatInr(it.monthlyEmi, 2) } ?: "Enter valid loan details",
            subtitle = res?.let { "Total Payable: ${NumberFormatter.formatInr(it.totalPayment, 0)}" }
        )

        if (res != null && principal != null) {
            GlassCard {
                Text("Payment Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StackedSplitBar(
                    leftRatio = res.principalRatio,
                    leftLabel = "Principal",
                    rightLabel = "Interest",
                    leftColor = BrandBlue,
                    rightColor = BrandPurple
                )
                BreakdownRow("Principal Amount", NumberFormatter.formatInr(principal, 0), valueColor = BrandBlue)
                BreakdownRow("Total Interest", NumberFormatter.formatInr(res.totalInterest, 0), valueColor = BrandPurple)
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Total Payment ($tenureMonths mo)", NumberFormatter.formatInr(res.totalPayment, 0), bold = true)
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(context, "Monthly EMI", NumberFormatter.formatInr(it.monthlyEmi, 2))
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "EMI Breakdown",
                        "Loan: ₹$principalText @ $rateText% for $tenureMonths months\nMonthly EMI: ${NumberFormatter.formatInr(it.monthlyEmi, 2)}\nTotal Interest: ${NumberFormatter.formatInr(it.totalInterest, 0)}\nTotal Payment: ${NumberFormatter.formatInr(it.totalPayment, 0)}"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    onSaveHistory(
                        ToolId.EMI,
                        "₹$principalText @ $rateText% ($tenureMonths mo)",
                        "EMI ${NumberFormatter.formatInr(it.monthlyEmi, 2)}"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                principalText = ""
                rateText = ""
                tenureText = ""
            }
        )
    }
}

@Composable
fun LoanCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var principalText by rememberSaveable { mutableStateOf("1000000") }
    var rateText by rememberSaveable { mutableStateOf("8.75") }
    var yearsText by rememberSaveable { mutableStateOf("10") }
    var feePctText by rememberSaveable { mutableStateOf("1.0") }
    var prepayText by rememberSaveable { mutableStateOf("2500") }

    val principal = principalText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val years = yearsText.toIntOrNull()
    val feePct = feePctText.toDoubleOrNull() ?: 0.0
    val prepay = prepayText.toDoubleOrNull() ?: 0.0

    val res = if (principal != null && rate != null && years != null && years > 0) {
        FinancialCalculators.calculateLoan(principal, rate, years * 12, feePct, prepay)
    } else null

    ToolScreenScaffold(
        title = "Loan Calculator",
        subtitle = "Fees & Prepayment Savings",
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = principalText,
                onValueChange = { principalText = sanitizeDecimalInput(it) },
                label = "Loan Amount",
                prefix = "₹"
            )
            ToolNumberInput(
                value = rateText,
                onValueChange = { rateText = sanitizeDecimalInput(it) },
                label = "Interest Rate (% p.a.)",
                suffix = "%"
            )
            ToolNumberInput(
                value = yearsText,
                onValueChange = { yearsText = it.filter { c -> c.isDigit() }.take(3) },
                label = "Loan Term (Years)"
            )
            ToolNumberInput(
                value = feePctText,
                onValueChange = { feePctText = sanitizeDecimalInput(it) },
                label = "Processing Fee (Optional)",
                suffix = "%"
            )
            ToolNumberInput(
                value = prepayText,
                onValueChange = { prepayText = sanitizeDecimalInput(it) },
                label = "Extra Monthly Prepayment",
                prefix = "₹"
            )
        }

        GradientResultCard(
            title = "Effective Monthly Outflow",
            primaryValue = res?.let { NumberFormatter.formatInr(it.baseEmi + prepay, 2) } ?: "Enter valid loan terms",
            subtitle = res?.let {
                if (it.interestSaved > 0) {
                    "You save ${NumberFormatter.formatInr(it.interestSaved, 0)} & ${it.monthsSaved} months!"
                } else {
                    "Base EMI: ${NumberFormatter.formatInr(it.baseEmi, 2)}"
                }
            }
        )

        if (res != null) {
            GlassCard {
                BreakdownRow("Standard Monthly EMI", NumberFormatter.formatInr(res.baseEmi, 2))
                BreakdownRow("Processing Fee", NumberFormatter.formatInr(res.processingFeeAmount, 0))
                BreakdownRow("Interest Without Prepay", NumberFormatter.formatInr(res.baseTotalInterest, 0))
                BreakdownRow("Interest With Prepay", NumberFormatter.formatInr(res.interestWithPrepay, 0), valueColor = zyndxColors.positive)
                BreakdownRow("Interest Saved", NumberFormatter.formatInr(res.interestSaved, 0), valueColor = zyndxColors.positive, bold = true)
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Payoff Duration", "${res.actualMonthsWithPrepay} months (${res.monthsSaved} mo saved)")
                BreakdownRow("Total Cost (incl. Fee)", NumberFormatter.formatInr(res.totalCostWithFee, 0), bold = true)
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(
                        context,
                        "Loan Summary",
                        "EMI: ${NumberFormatter.formatInr(it.baseEmi, 2)}, Saved: ${NumberFormatter.formatInr(it.interestSaved, 0)}, Total Cost: ${NumberFormatter.formatInr(it.totalCostWithFee, 0)}"
                    )
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "Loan Calculation",
                        "Loan: ₹$principalText @ $rateText% for $yearsText yrs\nBase EMI: ${NumberFormatter.formatInr(it.baseEmi, 2)}\nInterest Saved: ${NumberFormatter.formatInr(it.interestSaved, 0)}\nTotal Cost: ${NumberFormatter.formatInr(it.totalCostWithFee, 0)}"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    haptics.performIfEnabled(hapticsEnabled)
                    onSaveHistory(
                        ToolId.LOAN,
                        "₹$principalText @ $rateText% ($yearsText yr)",
                        "EMI ${NumberFormatter.formatInr(it.baseEmi, 0)} • Saved ${NumberFormatter.formatInr(it.interestSaved, 0)}"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                principalText = ""
                rateText = ""
                yearsText = ""
                feePctText = "0"
                prepayText = "0"
            }
        )
    }
}

@Composable
fun SipCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var monthlyText by rememberSaveable { mutableStateOf("5000") }
    var returnText by rememberSaveable { mutableStateOf("12") }
    var yearsText by rememberSaveable { mutableStateOf("10") }
    var stepUpText by rememberSaveable { mutableStateOf("0") }

    val monthly = monthlyText.toDoubleOrNull()
    val expectedReturn = returnText.toDoubleOrNull()
    val years = yearsText.toIntOrNull()
    val stepUp = stepUpText.toDoubleOrNull() ?: 0.0

    val res = if (monthly != null && expectedReturn != null && years != null) {
        FinancialCalculators.calculateSip(monthly, expectedReturn, years, stepUp)
    } else null

    ToolScreenScaffold(
        title = "SIP Calculator",
        subtitle = "Wealth Growth & Step-Up",
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = monthlyText,
                onValueChange = { monthlyText = sanitizeDecimalInput(it) },
                label = "Monthly Investment",
                prefix = "₹",
                testTag = "sip_monthly_input"
            )
            ToolNumberInput(
                value = returnText,
                onValueChange = { returnText = sanitizeDecimalInput(it) },
                label = "Expected Return Rate (% p.a.)",
                suffix = "%",
                testTag = "sip_return_input"
            )
            ToolNumberInput(
                value = yearsText,
                onValueChange = { yearsText = it.filter { c -> c.isDigit() }.take(2) },
                label = "Investment Duration (Years)",
                testTag = "sip_years_input"
            )
            ToolNumberInput(
                value = stepUpText,
                onValueChange = { stepUpText = sanitizeDecimalInput(it) },
                label = "Annual Step-Up (Optional)",
                suffix = "% / yr"
            )
        }

        GradientResultCard(
            title = "Estimated Maturity Value",
            primaryValue = res?.let { NumberFormatter.formatInr(it.maturityValue, 0) } ?: "Enter valid SIP inputs",
            subtitle = res?.let { "Est. Returns: +${NumberFormatter.formatInr(it.estimatedReturns, 0)}" }
        )

        if (res != null) {
            GlassCard {
                Text("Wealth Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StackedSplitBar(
                    leftRatio = res.investedRatio,
                    leftLabel = "Invested",
                    rightLabel = "Returns",
                    leftColor = BrandBlue,
                    rightColor = EmeraldPositive
                )
                BreakdownRow("Total Invested", NumberFormatter.formatInr(res.totalInvested, 0), valueColor = BrandBlue)
                BreakdownRow("Estimated Wealth Gain", NumberFormatter.formatInr(res.estimatedReturns, 0), valueColor = zyndxColors.positive)
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Total Value", NumberFormatter.formatInr(res.maturityValue, 0), bold = true)
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(context, "SIP Maturity", NumberFormatter.formatInr(it.maturityValue, 0))
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "SIP Investment Projection",
                        "Monthly SIP: ₹$monthlyText @ $returnText% for $yearsText yrs\nInvested: ${NumberFormatter.formatInr(it.totalInvested, 0)}\nReturns: ${NumberFormatter.formatInr(it.estimatedReturns, 0)}\nMaturity: ${NumberFormatter.formatInr(it.maturityValue, 0)}"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    haptics.performIfEnabled(hapticsEnabled)
                    onSaveHistory(
                        ToolId.SIP,
                        "₹$monthlyText/mo × ${yearsText}y @ $returnText%",
                        NumberFormatter.formatInr(it.maturityValue, 0)
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                monthlyText = ""
                returnText = ""
                yearsText = ""
                stepUpText = "0"
            }
        )
    }
}

@Composable
private fun StackedSplitBar(
    leftRatio: Float,
    leftLabel: String,
    rightLabel: String,
    leftColor: Color,
    rightColor: Color
) {
    val safeLeft = leftRatio.coerceIn(0.05f, 0.95f)
    val safeRight = 1f - safeLeft
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
    ) {
        Box(
            modifier = Modifier
                .weight(safeLeft)
                .fillMaxHeight()
                .background(leftColor)
        )
        Box(
            modifier = Modifier
                .weight(safeRight)
                .fillMaxHeight()
                .background(rightColor)
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(leftColor))
            Spacer(Modifier.width(6.dp))
            Text("$leftLabel (${(leftRatio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(rightColor))
            Spacer(Modifier.width(6.dp))
            Text("$rightLabel (${100 - (leftRatio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
        }
    }
}
