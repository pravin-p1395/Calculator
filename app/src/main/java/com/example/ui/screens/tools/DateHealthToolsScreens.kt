package com.example.ui.screens.tools

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.math.BmiCategory
import com.example.domain.math.DateAndHealthCalculators
import com.example.domain.math.NumberFormatter
import com.example.domain.math.SimpleDate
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
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CoralNegative
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.LocalZyndxColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    val today = remember { SimpleDate.today() }
    var dobYear by rememberSaveable { mutableIntStateOf(2000) }
    var dobMonth by rememberSaveable { mutableIntStateOf(1) }
    var dobDay by rememberSaveable { mutableIntStateOf(1) }

    var asOfYear by rememberSaveable { mutableIntStateOf(today.year) }
    var asOfMonth by rememberSaveable { mutableIntStateOf(today.month) }
    var asOfDay by rememberSaveable { mutableIntStateOf(today.day) }

    var pickingTarget by rememberSaveable { mutableIntStateOf(0) } // 0=none, 1=dob, 2=asOf

    val dob = SimpleDate(dobYear, dobMonth, dobDay)
    val asOf = SimpleDate(asOfYear, asOfMonth, asOfDay)
    val age = DateAndHealthCalculators.calculateAge(dob, asOf)

    ToolScreenScaffold(
        title = "Age Calculator",
        subtitle = "Exact Age & Next Birthday",
        onBack = onBack
    ) {
        GlassCard {
            DateSelectorField(
                label = "Date of Birth",
                dateText = dob.formatted(),
                dayOfWeek = dob.dayOfWeekName(),
                onClick = { pickingTarget = 1 }
            )
            DateSelectorField(
                label = "Calculate Age On",
                dateText = asOf.formatted(),
                dayOfWeek = asOf.dayOfWeekName(),
                onClick = { pickingTarget = 2 }
            )
        }

        GradientResultCard(
            title = "Your Exact Age",
            primaryValue = age?.let { "${it.years}y ${it.months}m ${it.days}d" } ?: "Invalid Date Range",
            subtitle = age?.let {
                "Next birthday in ${it.nextBirthdayMonths}m ${it.nextBirthdayDays}d (${it.nextBirthdayDayOfWeek})"
            } ?: "Date of birth must be before target date"
        )

        if (age != null) {
            GlassCard {
                Text("Life Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                BreakdownRow("Total Months", NumberFormatter.formatDecimal(age.totalMonths.toDouble(), 0))
                BreakdownRow("Total Weeks", NumberFormatter.formatDecimal(age.totalWeeks.toDouble(), 0))
                BreakdownRow("Total Days", NumberFormatter.formatDecimal(age.totalDays.toDouble(), 0))
                BreakdownRow("Total Hours", NumberFormatter.formatDecimal(age.totalHours.toDouble(), 0))
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow("Born On", dob.dayOfWeekName(), bold = true)
            }
        }

        ResultActionBar(
            enabled = age != null,
            onCopy = {
                age?.let {
                    copyTextToClipboard(context, "Age", "${it.years} years, ${it.months} months, ${it.days} days")
                }
            },
            onShare = {
                age?.let {
                    shareText(
                        context,
                        "Age Calculation",
                        "DOB: ${dob.formatted()}\nAge: ${it.years} yrs ${it.months} mos ${it.days} days\nTotal Days: ${it.totalDays}"
                    )
                }
            },
            onSaveHistory = {
                age?.let {
                    haptics.performIfEnabled(hapticsEnabled)
                    onSaveHistory(
                        ToolId.AGE,
                        "DOB ${dob.formatted()}",
                        "${it.years}y ${it.months}m ${it.days}d"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (pickingTarget != 0) {
        val initialDate = if (pickingTarget == 1) dob else asOf
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate.toEpochMillisUtc())
        DatePickerDialog(
            onDismissRequest = { pickingTarget = 0 },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = SimpleDate.fromEpochMillisUtc(millis)
                        if (pickingTarget == 1) {
                            dobYear = picked.year
                            dobMonth = picked.month
                            dobDay = picked.day
                        } else {
                            asOfYear = picked.year
                            asOfMonth = picked.month
                            asOfDay = picked.day
                        }
                    }
                    pickingTarget = 0
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingTarget = 0 }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    val today = remember { SimpleDate.today() }
    var modeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Between, 1 = Add/Sub

    var startY by rememberSaveable { mutableIntStateOf(today.year) }
    var startM by rememberSaveable { mutableIntStateOf(today.month) }
    var startD by rememberSaveable { mutableIntStateOf(today.day) }

    val defaultEnd = remember { DateAndHealthCalculators.addOrSubtractDate(today, 0, 1, 0, 0, true) }
    var endY by rememberSaveable { mutableIntStateOf(defaultEnd.year) }
    var endM by rememberSaveable { mutableIntStateOf(defaultEnd.month) }
    var endD by rememberSaveable { mutableIntStateOf(defaultEnd.day) }

    var isAddOp by rememberSaveable { mutableIntStateOf(0) } // 0 = Add, 1 = Subtract
    var addYears by rememberSaveable { mutableStateOf("0") }
    var addMonths by rememberSaveable { mutableStateOf("0") }
    var addWeeks by rememberSaveable { mutableStateOf("0") }
    var addDays by rememberSaveable { mutableStateOf("30") }

    var pickingTarget by rememberSaveable { mutableIntStateOf(0) } // 0=none, 1=start, 2=end

    val startDate = SimpleDate(startY, startM, startD)
    val endDate = SimpleDate(endY, endM, endD)
    val diff = DateAndHealthCalculators.calculateDateDiff(startDate, endDate)

    val calculatedDate = DateAndHealthCalculators.addOrSubtractDate(
        start = startDate,
        years = addYears.toIntOrNull() ?: 0,
        months = addMonths.toIntOrNull() ?: 0,
        weeks = addWeeks.toIntOrNull() ?: 0,
        days = addDays.toIntOrNull() ?: 0,
        isAdd = isAddOp == 0
    )

    ToolScreenScaffold(
        title = "Date Calculator",
        subtitle = "Duration & Date Offset",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = listOf("Between Dates", "Add / Subtract"),
            selectedIndex = modeIndex,
            onSelect = {
                haptics.performIfEnabled(hapticsEnabled)
                modeIndex = it
            }
        )

        if (modeIndex == 0) {
            GlassCard {
                DateSelectorField("Start Date", startDate.formatted(), startDate.dayOfWeekName()) {
                    pickingTarget = 1
                }
                DateSelectorField("End Date", endDate.formatted(), endDate.dayOfWeekName()) {
                    pickingTarget = 2
                }
            }

            GradientResultCard(
                title = "Duration Between Dates",
                primaryValue = "${diff.totalDays} Days",
                subtitle = "${diff.years} yrs, ${diff.months} mos, ${diff.days} days"
            )

            GlassCard {
                BreakdownRow("Weeks + Days", "${diff.totalWeeks} weeks, ${diff.remainingDaysAfterWeeks} days")
                BreakdownRow("Weekdays (Mon–Fri)", "${diff.weekdaysCount}")
                BreakdownRow("Weekends (Sat–Sun)", "${diff.weekendDaysCount}")
            }

            ResultActionBar(
                onCopy = {
                    copyTextToClipboard(context, "Date Duration", "${diff.totalDays} days (${diff.years}y ${diff.months}m ${diff.days}d)")
                },
                onShare = {
                    shareText(
                        context,
                        "Date Duration",
                        "From ${startDate.formatted()} to ${endDate.formatted()}: ${diff.totalDays} days (${diff.years}y ${diff.months}m ${diff.days}d)"
                    )
                },
                onSaveHistory = {
                    onSaveHistory(ToolId.DATE, "${startDate.formatted()} → ${endDate.formatted()}", "${diff.totalDays} days")
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            GlassCard {
                DateSelectorField("Start Date", startDate.formatted(), startDate.dayOfWeekName()) {
                    pickingTarget = 1
                }
                SegmentedChoiceRow(
                    options = listOf("Add (+)", "Subtract (−)"),
                    selectedIndex = isAddOp,
                    onSelect = { isAddOp = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolNumberInput(
                        value = addYears,
                        onValueChange = { addYears = it.filter { c -> c.isDigit() }.take(3) },
                        label = "Years",
                        modifier = Modifier.weight(1f)
                    )
                    ToolNumberInput(
                        value = addMonths,
                        onValueChange = { addMonths = it.filter { c -> c.isDigit() }.take(4) },
                        label = "Months",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolNumberInput(
                        value = addWeeks,
                        onValueChange = { addWeeks = it.filter { c -> c.isDigit() }.take(4) },
                        label = "Weeks",
                        modifier = Modifier.weight(1f)
                    )
                    ToolNumberInput(
                        value = addDays,
                        onValueChange = { addDays = it.filter { c -> c.isDigit() }.take(5) },
                        label = "Days",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            GradientResultCard(
                title = "Resulting Date",
                primaryValue = calculatedDate.formatted(),
                subtitle = calculatedDate.dayOfWeekName()
            )

            ResultActionBar(
                onCopy = { copyTextToClipboard(context, "Calculated Date", "${calculatedDate.formatted()} (${calculatedDate.dayOfWeekName()})") },
                onShare = { shareText(context, "Date Result", "${startDate.formatted()} → ${calculatedDate.formatted()} (${calculatedDate.dayOfWeekName()})") },
                onSaveHistory = {
                    onSaveHistory(ToolId.DATE, "${startDate.formatted()} ${if (isAddOp == 0) "+" else "-"} ${addDays}d", calculatedDate.formatted())
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    if (pickingTarget != 0) {
        val initialDate = if (pickingTarget == 1) startDate else endDate
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate.toEpochMillisUtc())
        DatePickerDialog(
            onDismissRequest = { pickingTarget = 0 },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = SimpleDate.fromEpochMillisUtc(millis)
                        if (pickingTarget == 1) {
                            startY = picked.year; startM = picked.month; startD = picked.day
                        } else {
                            endY = picked.year; endM = picked.month; endD = picked.day
                        }
                    }
                    pickingTarget = 0
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { pickingTarget = 0 }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun BmiCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var unitMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Metric, 1 = Imperial
    var weightText by rememberSaveable { mutableStateOf("68") }
    var heightCmText by rememberSaveable { mutableStateOf("172") }
    var feetText by rememberSaveable { mutableStateOf("5") }
    var inchesText by rememberSaveable { mutableStateOf("8") }

    val weightKg = if (unitMode == 0) {
        weightText.toDoubleOrNull()
    } else {
        weightText.toDoubleOrNull()?.times(0.45359237)
    }
    val heightCm = if (unitMode == 0) {
        heightCmText.toDoubleOrNull()
    } else {
        val ft = feetText.toDoubleOrNull() ?: 0.0
        val inch = inchesText.toDoubleOrNull() ?: 0.0
        (ft * 12.0 + inch) * 2.54
    }

    val res = if (weightKg != null && heightCm != null) {
        DateAndHealthCalculators.calculateBmi(weightKg, heightCm)
    } else null

    val categoryColor = when (res?.category) {
        BmiCategory.UNDERWEIGHT -> BrandBlue
        BmiCategory.NORMAL -> EmeraldPositive
        BmiCategory.OVERWEIGHT -> AmberGold
        BmiCategory.OBESE -> CoralNegative
        null -> MaterialTheme.colorScheme.onSurface
    }

    ToolScreenScaffold(
        title = "BMI Calculator",
        subtitle = "Body Mass Index & Healthy Range",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = listOf("Metric (kg / cm)", "Imperial (lbs / ft)"),
            selectedIndex = unitMode,
            onSelect = {
                haptics.performIfEnabled(hapticsEnabled)
                unitMode = it
            }
        )

        GlassCard {
            ToolNumberInput(
                value = weightText,
                onValueChange = { weightText = sanitizeDecimalInput(it) },
                label = if (unitMode == 0) "Weight (kg)" else "Weight (lbs)",
                suffix = if (unitMode == 0) "kg" else "lbs",
                testTag = "bmi_weight_input"
            )
            if (unitMode == 0) {
                ToolNumberInput(
                    value = heightCmText,
                    onValueChange = { heightCmText = sanitizeDecimalInput(it) },
                    label = "Height (cm)",
                    suffix = "cm",
                    testTag = "bmi_height_input"
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolNumberInput(
                        value = feetText,
                        onValueChange = { feetText = sanitizeDecimalInput(it) },
                        label = "Feet",
                        suffix = "ft",
                        modifier = Modifier.weight(1f)
                    )
                    ToolNumberInput(
                        value = inchesText,
                        onValueChange = { inchesText = sanitizeDecimalInput(it) },
                        label = "Inches",
                        suffix = "in",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        GradientResultCard(
            title = "Your BMI Score",
            primaryValue = res?.let { NumberFormatter.formatDecimal(it.bmi, 1) } ?: "Enter valid measurements",
            subtitle = res?.category?.label ?: "Height and weight must be greater than 0"
        )

        if (res != null) {
            GlassCard {
                Text("BMI Scale", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                ) {
                    Box(Modifier.weight(1f).fillMaxHeight().background(BrandBlue))
                    Box(Modifier.weight(1.2f).fillMaxHeight().background(EmeraldPositive))
                    Box(Modifier.weight(1f).fillMaxHeight().background(AmberGold))
                    Box(Modifier.weight(1f).fillMaxHeight().background(CoralNegative))
                }
                BreakdownRow("Category", res.category.label, valueColor = categoryColor, bold = true)
                HorizontalDivider(color = zyndxColors.cardBorder)
                BreakdownRow(
                    "Healthy Weight Range",
                    "${NumberFormatter.formatDecimal(res.minHealthyKg, 1)} – ${NumberFormatter.formatDecimal(res.maxHealthyKg, 1)} kg"
                )
            }
        }

        ResultActionBar(
            enabled = res != null,
            onCopy = {
                res?.let {
                    copyTextToClipboard(context, "BMI", "BMI: ${NumberFormatter.formatDecimal(it.bmi, 1)} (${it.category.label})")
                }
            },
            onShare = {
                res?.let {
                    shareText(
                        context,
                        "BMI Result",
                        "BMI: ${NumberFormatter.formatDecimal(it.bmi, 1)} (${it.category.label})\nHealthy Weight: ${NumberFormatter.formatDecimal(it.minHealthyKg, 1)}–${NumberFormatter.formatDecimal(it.maxHealthyKg, 1)} kg"
                    )
                }
            },
            onSaveHistory = {
                res?.let {
                    onSaveHistory(
                        ToolId.BMI,
                        "W ${NumberFormatter.formatDecimal(weightKg ?: 0.0, 1)}kg, H ${NumberFormatter.formatDecimal(heightCm ?: 0.0, 0)}cm",
                        "BMI ${NumberFormatter.formatDecimal(it.bmi, 1)} (${it.category.label})"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
private fun DateSelectorField(
    label: String,
    dateText: String,
    dayOfWeek: String,
    onClick: () -> Unit
) {
    val zyndxColors = LocalZyndxColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = zyndxColors.subtleSurface.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(dateText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(dayOfWeek, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick $label", tint = MaterialTheme.colorScheme.primary)
        }
    }
}
