package com.example.ui.screens.tools

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.math.AreaShape
import com.example.domain.math.NumberBase
import com.example.domain.math.NumberFormatter
import com.example.domain.math.TempUnit
import com.example.domain.math.UnitConverters
import com.example.domain.math.UnitDef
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
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZyndxColors

@Composable
fun CurrencyConverterScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    val list = UnitConverters.currencies
    var fromIdx by rememberSaveable { mutableIntStateOf(1) } // USD
    var toIdx by rememberSaveable { mutableIntStateOf(0) }   // INR
    var amountText by rememberSaveable { mutableStateOf("100") }

    val fromCur = list[fromIdx]
    val toCur = list[toIdx]
    val amount = amountText.toDoubleOrNull()
    val converted = amount?.let { UnitConverters.convertCurrency(it, fromCur, toCur) }
    val unitRate = UnitConverters.convertCurrency(1.0, fromCur, toCur)

    ToolScreenScaffold(
        title = "Currency Converter",
        subtitle = "Offline Fixed-Rate Mode",
        onBack = onBack
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, zyndxColors.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = UnitConverters.CURRENCY_RATE_DATE,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        GlassCard {
            ToolNumberInput(
                value = amountText,
                onValueChange = { amountText = sanitizeDecimalInput(it) },
                label = "Amount (${fromCur.code})",
                prefix = fromCur.symbol,
                testTag = "currency_amount_input"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DropdownSelector(
                    label = "From",
                    selectedText = "${fromCur.code} (${fromCur.symbol})",
                    options = list.map { "${it.code} • ${it.name}" },
                    onSelect = { fromIdx = it },
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = {
                        haptics.performIfEnabled(hapticsEnabled)
                        val tmp = fromIdx
                        fromIdx = toIdx
                        toIdx = tmp
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("currency_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap currencies")
                }
                DropdownSelector(
                    label = "To",
                    selectedText = "${toCur.code} (${toCur.symbol})",
                    options = list.map { "${it.code} • ${it.name}" },
                    onSelect = { toIdx = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        GradientResultCard(
            title = "${toCur.name} (${toCur.code})",
            primaryValue = converted?.let {
                "${toCur.symbol}${NumberFormatter.formatDecimal(it, precision.coerceAtMost(2))}"
            } ?: "Enter amount",
            subtitle = "1 ${fromCur.code} = ${NumberFormatter.formatDecimal(unitRate, 4)} ${toCur.code}"
        )

        ResultActionBar(
            enabled = converted != null,
            onCopy = {
                converted?.let {
                    copyTextToClipboard(context, "Currency", "${toCur.symbol}${NumberFormatter.formatDecimal(it, 2)}")
                }
            },
            onShare = {
                converted?.let {
                    shareText(
                        context,
                        "Currency Conversion",
                        "${fromCur.symbol}$amountText ${fromCur.code} = ${toCur.symbol}${NumberFormatter.formatDecimal(it, 2)} ${toCur.code}\n(${UnitConverters.CURRENCY_RATE_DATE})"
                    )
                }
            },
            onSaveHistory = {
                converted?.let {
                    onSaveHistory(
                        ToolId.CURRENCY,
                        "${fromCur.symbol}$amountText ${fromCur.code} → ${toCur.code}",
                        "${toCur.symbol}${NumberFormatter.formatDecimal(it, 2)}"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun GenericUnitConverterScreen(
    tool: ToolId,
    units: List<UnitDef>,
    defaultFromIdx: Int,
    defaultToIdx: Int,
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var fromIdx by rememberSaveable(tool.name) { mutableIntStateOf(defaultFromIdx.coerceIn(units.indices)) }
    var toIdx by rememberSaveable(tool.name) { mutableIntStateOf(defaultToIdx.coerceIn(units.indices)) }
    var inputText by rememberSaveable(tool.name) { mutableStateOf("1") }

    val fromUnit = units[fromIdx]
    val toUnit = units[toIdx]
    val value = inputText.toDoubleOrNull()
    val converted = value?.let { UnitConverters.convertUnit(it, fromUnit, toUnit) }

    ToolScreenScaffold(
        title = tool.title,
        subtitle = tool.subtitle,
        onBack = onBack
    ) {
        GlassCard {
            ToolNumberInput(
                value = inputText,
                onValueChange = { inputText = sanitizeDecimalInput(it, allowNegative = false) },
                label = "Value (${fromUnit.symbol})",
                suffix = fromUnit.symbol,
                testTag = "unit_input"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DropdownSelector(
                    label = "From",
                    selectedText = "${fromUnit.label} (${fromUnit.symbol})",
                    options = units.map { "${it.label} (${it.symbol})" },
                    onSelect = { fromIdx = it },
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = {
                        haptics.performIfEnabled(hapticsEnabled)
                        val t = fromIdx
                        fromIdx = toIdx
                        toIdx = t
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap units")
                }
                DropdownSelector(
                    label = "To",
                    selectedText = "${toUnit.label} (${toUnit.symbol})",
                    options = units.map { "${it.label} (${it.symbol})" },
                    onSelect = { toIdx = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        GradientResultCard(
            title = toUnit.label,
            primaryValue = converted?.let { "${NumberFormatter.formatDecimal(it, precision)} ${toUnit.symbol}" } ?: "Enter value",
            subtitle = converted?.let {
                "1 ${fromUnit.symbol} = ${NumberFormatter.formatDecimal(UnitConverters.convertUnit(1.0, fromUnit, toUnit), precision)} ${toUnit.symbol}"
            }
        )

        if (value != null) {
            GlassCard {
                Text("All Equivalents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                units.forEach { u ->
                    val v = UnitConverters.convertUnit(value, fromUnit, u)
                    BreakdownRow(u.label, "${NumberFormatter.formatDecimal(v, precision)} ${u.symbol}")
                }
            }
        }

        ResultActionBar(
            enabled = converted != null,
            onCopy = {
                converted?.let {
                    copyTextToClipboard(context, tool.shortTitle, "${NumberFormatter.formatDecimal(it, precision)} ${toUnit.symbol}")
                }
            },
            onShare = {
                converted?.let {
                    shareText(context, tool.title, "$inputText ${fromUnit.symbol} = ${NumberFormatter.formatDecimal(it, precision)} ${toUnit.symbol}")
                }
            },
            onSaveHistory = {
                converted?.let {
                    onSaveHistory(tool, "$inputText ${fromUnit.symbol} → ${toUnit.symbol}", "${NumberFormatter.formatDecimal(it, precision)} ${toUnit.symbol}")
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            }
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun TemperatureConverterScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var unitIdx by rememberSaveable { mutableIntStateOf(0) }
    var inputText by rememberSaveable { mutableStateOf("25") }

    val fromUnit = TempUnit.entries[unitIdx]
    val value = inputText.toDoubleOrNull()

    val celsius = value?.let { UnitConverters.convertTemperature(it, fromUnit, TempUnit.CELSIUS) }
    val fahrenheit = value?.let { UnitConverters.convertTemperature(it, fromUnit, TempUnit.FAHRENHEIT) }
    val kelvin = value?.let { UnitConverters.convertTemperature(it, fromUnit, TempUnit.KELVIN) }

    ToolScreenScaffold(
        title = "Temperature Converter",
        subtitle = "°C • °F • Kelvin",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = TempUnit.entries.map { "${it.label} (${it.symbol})" },
            selectedIndex = unitIdx,
            onSelect = {
                haptics.performIfEnabled(hapticsEnabled)
                unitIdx = it
            }
        )
        GlassCard {
            ToolNumberInput(
                value = inputText,
                onValueChange = { inputText = sanitizeDecimalInput(it, allowNegative = true) },
                label = "Temperature in ${fromUnit.label}",
                suffix = fromUnit.symbol,
                testTag = "temp_input"
            )
        }
        GradientResultCard(
            title = "Converted Temperatures",
            primaryValue = fahrenheit?.let {
                if (fromUnit == TempUnit.FAHRENHEIT) {
                    "${NumberFormatter.formatDecimal(celsius ?: 0.0, precision)} °C"
                } else {
                    "${NumberFormatter.formatDecimal(it, precision)} °F"
                }
            } ?: "Enter temperature",
            subtitle = kelvin?.let { "Kelvin: ${NumberFormatter.formatDecimal(it, precision)} K" }
        )

        if (celsius != null && fahrenheit != null && kelvin != null) {
            GlassCard {
                BreakdownRow("Celsius (°C)", "${NumberFormatter.formatDecimal(celsius, precision)} °C")
                BreakdownRow("Fahrenheit (°F)", "${NumberFormatter.formatDecimal(fahrenheit, precision)} °F")
                BreakdownRow("Kelvin (K)", "${NumberFormatter.formatDecimal(kelvin, precision)} K")
            }
        }

        ResultActionBar(
            enabled = celsius != null,
            onCopy = {
                if (celsius != null && fahrenheit != null && kelvin != null) {
                    copyTextToClipboard(
                        context,
                        "Temperature",
                        "${NumberFormatter.formatDecimal(celsius, 2)} °C | ${NumberFormatter.formatDecimal(fahrenheit, 2)} °F | ${NumberFormatter.formatDecimal(kelvin, 2)} K"
                    )
                }
            },
            onSaveHistory = {
                if (celsius != null && fahrenheit != null) {
                    onSaveHistory(
                        ToolId.TEMPERATURE,
                        "$inputText ${fromUnit.symbol}",
                        "${NumberFormatter.formatDecimal(celsius, 2)}°C / ${NumberFormatter.formatDecimal(fahrenheit, 2)}°F"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun AreaCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var tabIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Unit Converter, 1 = Shape Area
    var shapeIdx by rememberSaveable { mutableIntStateOf(0) }
    var p1Text by rememberSaveable { mutableStateOf("10") }
    var p2Text by rememberSaveable { mutableStateOf("6") }
    var p3Text by rememberSaveable { mutableStateOf("4") }

    if (tabIndex == 0) {
        val units = UnitConverters.areaUnits
        var fromIdx by rememberSaveable { mutableIntStateOf(1) } // m²
        var toIdx by rememberSaveable { mutableIntStateOf(3) } // ft²
        var valueText by rememberSaveable { mutableStateOf("100") }

        val fromU = units[fromIdx]
        val toU = units[toIdx]
        val valNum = valueText.toDoubleOrNull()
        val res = valNum?.let { UnitConverters.convertUnit(it, fromU, toU) }

        ToolScreenScaffold(title = "Area Calculator", subtitle = "Units & Geometry Shapes", onBack = onBack) {
            SegmentedChoiceRow(
                options = listOf("Area Units", "Shape Area"),
                selectedIndex = tabIndex,
                onSelect = { tabIndex = it }
            )
            GlassCard {
                ToolNumberInput(
                    value = valueText,
                    onValueChange = { valueText = sanitizeDecimalInput(it) },
                    label = "Area (${fromU.symbol})",
                    suffix = fromU.symbol
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownSelector("From", fromU.label, units.map { "${it.label} (${it.symbol})" }, { fromIdx = it }, Modifier.weight(1f))
                    FilledTonalIconButton(onClick = { val t = fromIdx; fromIdx = toIdx; toIdx = t }, modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap")
                    }
                    DropdownSelector("To", toU.label, units.map { "${it.label} (${it.symbol})" }, { toIdx = it }, Modifier.weight(1f))
                }
            }
            GradientResultCard(
                title = toU.label,
                primaryValue = res?.let { "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}" } ?: "Enter area"
            )
            ResultActionBar(
                enabled = res != null,
                onCopy = { res?.let { copyTextToClipboard(context, "Area", "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}") } },
                onSaveHistory = {
                    res?.let {
                        onSaveHistory(ToolId.AREA, "$valueText ${fromU.symbol} → ${toU.symbol}", "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}")
                        Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    } else {
        val shape = AreaShape.entries[shapeIdx]
        val p1 = p1Text.toDoubleOrNull()
        val p2 = p2Text.toDoubleOrNull() ?: 0.0
        val p3 = p3Text.toDoubleOrNull() ?: 0.0
        val area = if (p1 != null) UnitConverters.calculateShapeArea(shape, p1, p2, p3) else null

        ToolScreenScaffold(title = "Area Calculator", subtitle = "Units & Geometry Shapes", onBack = onBack) {
            SegmentedChoiceRow(
                options = listOf("Area Units", "Shape Area"),
                selectedIndex = tabIndex,
                onSelect = { tabIndex = it }
            )
            GlassCard {
                DropdownSelector(
                    label = "Geometry Shape",
                    selectedText = shape.label,
                    options = AreaShape.entries.map { it.label },
                    onSelect = {
                        haptics.performIfEnabled(hapticsEnabled)
                        shapeIdx = it
                    }
                )
                ToolNumberInput(p1Text, { p1Text = sanitizeDecimalInput(it) }, shape.param1)
                shape.param2?.let { l2 ->
                    ToolNumberInput(p2Text, { p2Text = sanitizeDecimalInput(it) }, l2)
                }
                shape.param3?.let { l3 ->
                    ToolNumberInput(p3Text, { p3Text = sanitizeDecimalInput(it) }, l3)
                }
            }
            GradientResultCard(
                title = "${shape.label} Area",
                primaryValue = area?.let { "${NumberFormatter.formatDecimal(it, precision)} sq. units" } ?: "Enter dimensions"
            )
            ResultActionBar(
                enabled = area != null,
                onCopy = { area?.let { copyTextToClipboard(context, "${shape.label} Area", NumberFormatter.formatDecimal(it, precision)) } },
                onSaveHistory = {
                    area?.let {
                        onSaveHistory(ToolId.AREA, "${shape.label} Area", NumberFormatter.formatDecimal(it, precision))
                        Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

@Composable
fun TimeCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var tabIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Arithmetic, 1 = Unit Converter
    var isAddIdx by rememberSaveable { mutableIntStateOf(0) }
    var h1 by rememberSaveable { mutableStateOf("2") }
    var m1 by rememberSaveable { mutableStateOf("45") }
    var s1 by rememberSaveable { mutableStateOf("30") }
    var h2 by rememberSaveable { mutableStateOf("1") }
    var m2 by rememberSaveable { mutableStateOf("30") }
    var s2 by rememberSaveable { mutableStateOf("45") }

    if (tabIndex == 1) {
        val units = UnitConverters.timeUnits
        var fromIdx by rememberSaveable { mutableIntStateOf(3) } // hr
        var toIdx by rememberSaveable { mutableIntStateOf(2) }   // min
        var valText by rememberSaveable { mutableStateOf("2.5") }

        val fromU = units[fromIdx]
        val toU = units[toIdx]
        val num = valText.toDoubleOrNull()
        val res = num?.let { UnitConverters.convertUnit(it, fromU, toU) }

        ToolScreenScaffold(title = "Time Calculator", subtitle = "Arithmetic & Time Units", onBack = onBack) {
            SegmentedChoiceRow(
                options = listOf("Add / Subtract", "Time Units"),
                selectedIndex = tabIndex,
                onSelect = { tabIndex = it }
            )
            GlassCard {
                ToolNumberInput(valText, { valText = sanitizeDecimalInput(it) }, "Duration (${fromU.symbol})", suffix = fromU.symbol)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownSelector("From", fromU.label, units.map { it.label }, { fromIdx = it }, Modifier.weight(1f))
                    FilledTonalIconButton(onClick = { val t = fromIdx; fromIdx = toIdx; toIdx = t }, modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap")
                    }
                    DropdownSelector("To", toU.label, units.map { it.label }, { toIdx = it }, Modifier.weight(1f))
                }
            }
            GradientResultCard(
                title = toU.label,
                primaryValue = res?.let { "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}" } ?: "Enter value"
            )
            ResultActionBar(
                enabled = res != null,
                onCopy = { res?.let { copyTextToClipboard(context, "Time", "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}") } },
                onSaveHistory = {
                    res?.let {
                        onSaveHistory(ToolId.TIME, "$valText ${fromU.symbol} → ${toU.symbol}", "${NumberFormatter.formatDecimal(it, precision)} ${toU.symbol}")
                        Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    } else {
        val duration = UnitConverters.calculateTimeArithmetic(
            h1.toLongOrNull() ?: 0L, m1.toLongOrNull() ?: 0L, s1.toLongOrNull() ?: 0L,
            h2.toLongOrNull() ?: 0L, m2.toLongOrNull() ?: 0L, s2.toLongOrNull() ?: 0L,
            isAdd = isAddIdx == 0
        )
        val sign = if (duration.isNegative) "-" else ""
        val formatted = "${sign}${duration.hours}h ${duration.minutes}m ${duration.seconds}s"

        ToolScreenScaffold(title = "Time Calculator", subtitle = "Arithmetic & Time Units", onBack = onBack) {
            SegmentedChoiceRow(
                options = listOf("Add / Subtract", "Time Units"),
                selectedIndex = tabIndex,
                onSelect = {
                    haptics.performIfEnabled(hapticsEnabled)
                    tabIndex = it
                }
            )
            SegmentedChoiceRow(
                options = listOf("Add (+)", "Subtract (−)"),
                selectedIndex = isAddIdx,
                onSelect = { isAddIdx = it }
            )

            GlassCard {
                Text("First Duration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolNumberInput(h1, { h1 = it.filter { c -> c.isDigit() }.take(5) }, "Hrs", Modifier.weight(1f))
                    ToolNumberInput(m1, { m1 = it.filter { c -> c.isDigit() }.take(4) }, "Min", Modifier.weight(1f))
                    ToolNumberInput(s1, { s1 = it.filter { c -> c.isDigit() }.take(4) }, "Sec", Modifier.weight(1f))
                }
                HorizontalDivider()
                Text("Second Duration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolNumberInput(h2, { h2 = it.filter { c -> c.isDigit() }.take(5) }, "Hrs", Modifier.weight(1f))
                    ToolNumberInput(m2, { m2 = it.filter { c -> c.isDigit() }.take(4) }, "Min", Modifier.weight(1f))
                    ToolNumberInput(s2, { s2 = it.filter { c -> c.isDigit() }.take(4) }, "Sec", Modifier.weight(1f))
                }
            }

            GradientResultCard(
                title = "Resulting Duration",
                primaryValue = formatted,
                subtitle = "Total: ${duration.totalSeconds} seconds"
            )

            ResultActionBar(
                onCopy = { copyTextToClipboard(context, "Time Result", formatted) },
                onShare = { shareText(context, "Time Calculation", "Result: $formatted (${duration.totalSeconds}s)") },
                onSaveHistory = {
                    onSaveHistory(
                        ToolId.TIME,
                        "${h1}h${m1}m${s1}s ${if (isAddIdx == 0) "+" else "-"} ${h2}h${m2}m${s2}s",
                        formatted
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun NumberSystemConverterScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var baseIdx by rememberSaveable { mutableIntStateOf(2) } // Decimal
    var rawInput by rememberSaveable { mutableStateOf("255") }

    val activeBase = NumberBase.entries[baseIdx]
    val valid = UnitConverters.isValidNumberForBase(rawInput, activeBase)
    val convertedMap = if (valid) UnitConverters.convertNumberSystem(rawInput, activeBase) else null

    ToolScreenScaffold(
        title = "Number System",
        subtitle = "Binary • Octal • Decimal • Hex",
        onBack = onBack
    ) {
        SegmentedChoiceRow(
            options = listOf("BIN", "OCT", "DEC", "HEX"),
            selectedIndex = baseIdx,
            onSelect = { nextIdx ->
                haptics.performIfEnabled(hapticsEnabled)
                val nextBase = NumberBase.entries[nextIdx]
                val currentConverted = convertedMap?.get(nextBase)
                baseIdx = nextIdx
                if (currentConverted != null) {
                    rawInput = currentConverted
                } else {
                    rawInput = ""
                }
            }
        )

        GlassCard {
            OutlinedTextField(
                value = rawInput,
                onValueChange = { candidate ->
                    val upper = candidate.uppercase().take(32)
                    if (UnitConverters.isValidNumberForBase(upper, activeBase)) {
                        rawInput = upper
                    }
                },
                label = { Text("Enter ${activeBase.label}") },
                isError = !valid,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = zyndxColors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("number_system_input")
            )
            Text(
                text = when (activeBase) {
                    NumberBase.BINARY -> "Allowed digits: 0, 1"
                    NumberBase.OCTAL -> "Allowed digits: 0–7"
                    NumberBase.DECIMAL -> "Allowed digits: 0–9"
                    NumberBase.HEX -> "Allowed characters: 0–9, A–F"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        NumberBase.entries.forEach { base ->
            val valStr = convertedMap?.get(base) ?: "—"
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(base.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = valStr,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    IconButton(
                        onClick = {
                            if (valStr != "—") {
                                copyTextToClipboard(context, base.label, valStr)
                            }
                        },
                        enabled = valStr != "—"
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ${base.label}")
                    }
                }
            }
        }

        ResultActionBar(
            enabled = convertedMap != null,
            onCopy = {
                convertedMap?.let { m ->
                    val summary = NumberBase.entries.joinToString("\n") { "${it.name}: ${m[it]}" }
                    copyTextToClipboard(context, "Number Bases", summary)
                }
            },
            onSaveHistory = {
                convertedMap?.let { m ->
                    onSaveHistory(
                        ToolId.NUMBER_SYSTEM,
                        "${activeBase.prefix}$rawInput (${activeBase.name})",
                        "DEC ${m[NumberBase.DECIMAL]} / HEX ${m[NumberBase.HEX]}"
                    )
                    Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                }
            },
            onReset = { rawInput = "" }
        )
    }
}

@Composable
private fun DropdownSelector(
    label: String,
    selectedText: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val zyndxColors = LocalZyndxColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = zyndxColors.subtleSurface.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, zyndxColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(selectedText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select $label")
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEachIndexed { idx, opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        expanded = false
                        onSelect(idx)
                    }
                )
            }
        }
    }
}
