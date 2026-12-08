package com.example.ui.screens.tools

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.domain.math.FinancialCalculators
import com.example.domain.math.GstMode
import com.example.domain.math.NumberFormatter
import com.example.domain.math.PercentageMode
import com.example.domain.math.ProfitLossResult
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
import com.example.ui.theme.LocalZyndxColors

@Composable
fun PercentageCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    var xText by rememberSaveable { mutableStateOf("15") }
    var yText by rememberSaveable { mutableStateOf("2000") }

    val mode = PercentageMode.entries[modeIndex]
    val xVal = xText.toDoubleOrNull()
    val yVal = yText.toDoubleOrNull()
    val result = if (xVal != null && yVal != null) {
        FinancialCalculators.calculatePercentage(mode, xVal, yVal)
    } else {
        null
    }

    val (xLabel, yLabel) = when (mode) {
        PercentageMode.WHAT_IS_X_OF_Y -> "Percentage (%)" to "Total Value"
        PercentageMode.X_IS_WHAT_PCT_OF_Y -> "Part Value (X)" to "Total Value (Y)"
        PercentageMode.PCT_CHANGE -> "Original Value" to "New Value"
    }

    val formattedValue = result?.let {
        val num = NumberFormatter.formatDecimal(it.primaryValue, precision)
        if (mode == PercentageMode.WHAT_IS_X_OF_Y) num else "$num%"
    }

    ToolScreenScaffold(
        title = "Percentage Calculator",
        subtitle = "Quick % Ratios & Changes",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = listOf("X% of Y", "X / Y %", "% Change"),
            selectedIndex = modeIndex,
            onSelect = {
                haptics.performIfEnabled(hapticsEnabled)
                modeIndex = it
            }
        )

        GlassCard {
            ToolNumberInput(
                value = xText,
                onValueChange = { xText = sanitizeDecimalInput(it) },
                label = xLabel,
                suffix = if (mode == PercentageMode.WHAT_IS_X_OF_Y) "%" else null,
                testTag = "pct_x_input"
            )
            ToolNumberInput(
                value = yText,
                onValueChange = { yText = sanitizeDecimalInput(it) },
                label = yLabel,
                testTag = "pct_y_input"
            )
        }

        GradientResultCard(
            title = "Calculated Result",
            primaryValue = formattedValue ?: if (yVal == 0.0 || xVal == 0.0) "Cannot divide by 0" else "Enter valid numbers",
            subtitle = result?.secondaryText ?: "Provide both inputs above"
        )

        ResultActionBar(
            enabled = formattedValue != null,
            onCopy = {
                formattedValue?.let {
                    haptics.performIfEnabled(hapticsEnabled)
                    copyTextToClipboard(context, "Percentage", it)
                }
            },
            onShare = {
                if (formattedValue != null && result != null) {
                    haptics.performIfEnabled(hapticsEnabled)
                    shareText(context, "Percentage Result", "${result.secondaryText} = $formattedValue")
                }
            },
            onSaveHistory = {
                if (formattedValue != null && result != null) {
                    haptics.performIfEnabled(hapticsEnabled)
                    onSaveHistory(ToolId.PERCENTAGE, result.secondaryText, formattedValue)
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                xText = ""
                yText = ""
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscountCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var priceText by rememberSaveable { mutableStateOf("1499") }
    var discountText by rememberSaveable { mutableStateOf("20") }
    var taxText by rememberSaveable { mutableStateOf("0") }

    val price = priceText.toDoubleOrNull()
    val discount = discountText.toDoubleOrNull()
    val tax = taxText.toDoubleOrNull() ?: 0.0
    val res = if (price != null && discount != null) {
        FinancialCalculators.calculateDiscount(price, discount, tax)
    } else {
        null
    }

    ToolScreenScaffold(
        title = "Discount Calculator",
        subtitle = "Sale Price & Savings",
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = priceText,
                onValueChange = { priceText = sanitizeDecimalInput(it) },
                label = "Original Price",
                prefix = "₹",
                testTag = "discount_price_input"
            )
            ToolNumberInput(
                value = discountText,
                onValueChange = { discountText = sanitizeDecimalInput(it) },
                label = "Discount Percentage (0–100)",
                suffix = "%",
                testTag = "discount_pct_input"
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("5", "10", "15", "20", "25", "50").forEach { preset ->
                    FilterChip(
                        selected = discountText == preset,
                        onClick = {
                            haptics.performIfEnabled(hapticsEnabled)
                            discountText = preset
                        },
                        label = { Text("$preset%") }
                    )
                }
            }
            ToolNumberInput(
                value = taxText,
                onValueChange = { taxText = sanitizeDecimalInput(it) },
                label = "Extra Tax / GST (Optional)",
                suffix = "%"
            )
        }

        GradientResultCard(
            title = "Final Payable Price",
            primaryValue = res?.let { NumberFormatter.formatInr(it.finalPrice, precision.coerceAtMost(2)) } ?: "Invalid input",
            subtitle = res?.let { "You save ${NumberFormatter.formatInr(it.discountAmount, 2)}" }
                ?: "Discount must be between 0% and 100%"
        )

        if (res != null) {
            GlassCard {
                BreakdownRow("Original Price", NumberFormatter.formatInr(res.originalPrice, 2))
                BreakdownRow("Discount Savings", "-${NumberFormatter.formatInr(res.discountAmount, 2)}", valueColor = zyndxColors.positive)
                if (res.taxAmount > 0) {
                    BreakdownRow("Added Tax", "+${NumberFormatter.formatInr(res.taxAmount, 2)}")
                }
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Final Price", NumberFormatter.formatInr(res.finalPrice, 2), bold = true)
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(context, "Final Price", NumberFormatter.formatInr(it.finalPrice, 2))
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "Discount Calculation",
                        "Original: ${NumberFormatter.formatInr(it.originalPrice, 2)}\nSaved: ${NumberFormatter.formatInr(it.discountAmount, 2)}\nFinal Price: ${NumberFormatter.formatInr(it.finalPrice, 2)}"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    onSaveHistory(
                        ToolId.DISCOUNT,
                        "${NumberFormatter.formatInr(it.originalPrice, 0)} - $discountText%",
                        NumberFormatter.formatInr(it.finalPrice, 2)
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                priceText = ""
                discountText = ""
                taxText = "0"
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GstCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    var amountText by rememberSaveable { mutableStateOf("1000") }
    var rateText by rememberSaveable { mutableStateOf("18") }

    val mode = if (modeIndex == 0) GstMode.EXCLUSIVE else GstMode.INCLUSIVE
    val amount = amountText.toDoubleOrNull()
    val rate = rateText.toDoubleOrNull()
    val res = if (amount != null && rate != null) {
        FinancialCalculators.calculateGst(amount, rate, mode)
    } else {
        null
    }

    ToolScreenScaffold(
        title = "GST Calculator",
        subtitle = "CGST + SGST Split",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = listOf("Add GST (Exclusive)", "Remove GST (Inclusive)"),
            selectedIndex = modeIndex,
            onSelect = {
                haptics.performIfEnabled(hapticsEnabled)
                modeIndex = it
            }
        )

        GlassCard {
            ToolNumberInput(
                value = amountText,
                onValueChange = { amountText = sanitizeDecimalInput(it) },
                label = if (mode == GstMode.EXCLUSIVE) "Net Amount" else "Gross Amount (Incl. GST)",
                prefix = "₹",
                testTag = "gst_amount_input"
            )
            ToolNumberInput(
                value = rateText,
                onValueChange = { rateText = sanitizeDecimalInput(it) },
                label = "GST Rate (%)",
                suffix = "%",
                testTag = "gst_rate_input"
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("3", "5", "12", "18", "28").forEach { slab ->
                    FilterChip(
                        selected = rateText == slab,
                        onClick = {
                            haptics.performIfEnabled(hapticsEnabled)
                            rateText = slab
                        },
                        label = { Text("$slab%") }
                    )
                }
            }
        }

        GradientResultCard(
            title = if (mode == GstMode.EXCLUSIVE) "Total Amount (Incl. GST)" else "Net Amount (Excl. GST)",
            primaryValue = res?.let {
                val target = if (mode == GstMode.EXCLUSIVE) it.totalAmount else it.netAmount
                NumberFormatter.formatInr(target, precision.coerceAtMost(2))
            } ?: "Enter valid amount",
            subtitle = res?.let { "Total GST (${rateText}%): ${NumberFormatter.formatInr(it.gstAmount, 2)}" }
        )

        if (res != null) {
            GlassCard {
                BreakdownRow("Net Price", NumberFormatter.formatInr(res.netAmount, 2))
                BreakdownRow("CGST (${NumberFormatter.formatDecimal((rate ?: 0.0) / 2, 2)}%)", NumberFormatter.formatInr(res.cgstAmount, 2))
                BreakdownRow("SGST (${NumberFormatter.formatDecimal((rate ?: 0.0) / 2, 2)}%)", NumberFormatter.formatInr(res.sgstAmount, 2))
                BreakdownRow("Total GST", NumberFormatter.formatInr(res.gstAmount, 2), valueColor = MaterialTheme.colorScheme.primary)
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Gross Total", NumberFormatter.formatInr(res.totalAmount, 2), bold = true)
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(
                        context,
                        "GST Result",
                        "Net: ${NumberFormatter.formatInr(it.netAmount, 2)}, GST: ${NumberFormatter.formatInr(it.gstAmount, 2)}, Total: ${NumberFormatter.formatInr(it.totalAmount, 2)}"
                    )
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "GST Breakdown",
                        "Net: ${NumberFormatter.formatInr(it.netAmount, 2)}\nCGST: ${NumberFormatter.formatInr(it.cgstAmount, 2)}\nSGST: ${NumberFormatter.formatInr(it.sgstAmount, 2)}\nGross Total: ${NumberFormatter.formatInr(it.totalAmount, 2)}"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    onSaveHistory(
                        ToolId.GST,
                        "₹$amountText (${rateText}% ${if (mode == GstMode.EXCLUSIVE) "Excl" else "Incl"})",
                        NumberFormatter.formatInr(it.totalAmount, 2)
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                amountText = ""
                rateText = "18"
            }
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun ProfitLossCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var cpText by rememberSaveable { mutableStateOf("800") }
    var spText by rememberSaveable { mutableStateOf("1000") }
    var qtyText by rememberSaveable { mutableStateOf("1") }

    val cp = cpText.toDoubleOrNull()
    val sp = spText.toDoubleOrNull()
    val qty = qtyText.toDoubleOrNull() ?: 1.0
    val res = if (cp != null && sp != null) {
        FinancialCalculators.calculateProfitLoss(cp, sp, qty)
    } else {
        null
    }

    val statusTitle = when (res?.status) {
        ProfitLossResult.Status.PROFIT -> "Net Profit"
        ProfitLossResult.Status.LOSS -> "Net Loss"
        ProfitLossResult.Status.BREAK_EVEN -> "Break-Even"
        null -> "Profit / Loss"
    }

    ToolScreenScaffold(
        title = "Profit & Loss",
        subtitle = "Margin & Markup Calculator",
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = cpText,
                onValueChange = { cpText = sanitizeDecimalInput(it) },
                label = "Cost Price (per unit)",
                prefix = "₹",
                testTag = "pl_cp_input"
            )
            ToolNumberInput(
                value = spText,
                onValueChange = { spText = sanitizeDecimalInput(it) },
                label = "Selling Price (per unit)",
                prefix = "₹",
                testTag = "pl_sp_input"
            )
            ToolNumberInput(
                value = qtyText,
                onValueChange = { qtyText = sanitizeDecimalInput(it) },
                label = "Quantity"
            )
        }

        GradientResultCard(
            title = statusTitle,
            primaryValue = res?.let { NumberFormatter.formatInr(it.difference, 2) } ?: "Enter CP > 0",
            subtitle = res?.let {
                "${NumberFormatter.formatDecimal(it.percentageOnCost, precision.coerceAtMost(2))}% on Cost • ${NumberFormatter.formatDecimal(it.marginOnSelling, 2)}% Margin"
            } ?: "Cost price must be greater than zero"
        )

        if (res != null) {
            val statusColor = when (res.status) {
                ProfitLossResult.Status.PROFIT -> zyndxColors.positive
                ProfitLossResult.Status.LOSS -> zyndxColors.negative
                ProfitLossResult.Status.BREAK_EVEN -> MaterialTheme.colorScheme.onSurface
            }
            GlassCard {
                BreakdownRow("Total Cost Price", NumberFormatter.formatInr(res.totalCost, 2))
                BreakdownRow("Total Selling Price", NumberFormatter.formatInr(res.totalSelling, 2))
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow(statusTitle, NumberFormatter.formatInr(res.difference, 2), valueColor = statusColor, bold = true)
                BreakdownRow("Markup (% on Cost)", "${NumberFormatter.formatDecimal(res.percentageOnCost, 2)}%", valueColor = statusColor)
                BreakdownRow("Profit Margin (% on Sale)", "${NumberFormatter.formatDecimal(res.marginOnSelling, 2)}%")
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(
                        context,
                        statusTitle,
                        "$statusTitle: ${NumberFormatter.formatInr(it.difference, 2)} (${NumberFormatter.formatDecimal(it.percentageOnCost, 2)}%)"
                    )
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "Profit & Loss Result",
                        "Cost: ${NumberFormatter.formatInr(it.totalCost, 2)}\nSelling: ${NumberFormatter.formatInr(it.totalSelling, 2)}\n$statusTitle: ${NumberFormatter.formatInr(it.difference, 2)} (${NumberFormatter.formatDecimal(it.percentageOnCost, 2)}%)"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    haptics.performIfEnabled(hapticsEnabled)
                    onSaveHistory(
                        ToolId.PROFIT_LOSS,
                        "CP ₹$cpText → SP ₹$spText",
                        "$statusTitle ${NumberFormatter.formatInr(it.difference, 2)}"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = {
                cpText = ""
                spText = ""
                qtyText = "1"
            }
        )
    }
}

internal fun sanitizeDecimalInput(raw: String, allowNegative: Boolean = false): String {
    val sb = StringBuilder()
    var hasDot = false
    raw.forEachIndexed { index, ch ->
        when {
            ch.isDigit() -> sb.append(ch)
            ch == '.' && !hasDot -> {
                hasDot = true
                sb.append(ch)
            }
            ch == '-' && allowNegative && index == 0 -> sb.append(ch)
        }
    }
    return sb.toString().take(16)
}
