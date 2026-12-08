package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.math.EvalResult
import com.example.domain.math.ExpressionEvaluator
import com.example.domain.model.ToolId
import com.example.ui.components.ToolScreenScaffold
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.performIfEnabled
import com.example.ui.components.shareText
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralNegative
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZyndxColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCalculatorScreen(
    precision: Int,
    hapticsEnabled: Boolean,
    recentHistory: List<CalculationHistoryEntity>,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    var expression by rememberSaveable { mutableStateOf("") }
    var lastEvaluatedResult by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isScientific by rememberSaveable { mutableStateOf(false) }
    var isDegreeMode by rememberSaveable { mutableStateOf(true) }
    var isInverseTrig by rememberSaveable { mutableStateOf(false) }
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }

    val exprScrollState = rememberScrollState()
    LaunchedEffect(expression) {
        exprScrollState.animateScrollTo(exprScrollState.maxValue)
    }

    val livePreview: String? = remember(expression, isDegreeMode, precision) {
        if (expression.isBlank()) {
            null
        } else {
            when (val res = ExpressionEvaluator.evaluate(expression, isDegreeMode, precision)) {
                is EvalResult.Success -> res.formatted
                is EvalResult.Error -> null
            }
        }
    }

    fun appendToken(token: String) {
        errorMessage = null
        val operators = setOf("+", "−", "×", "÷", "^")
        if (token in operators) {
            if (expression.isEmpty()) {
                if (token == "−") {
                    expression = "−"
                } else if (lastEvaluatedResult.isNotEmpty() && lastEvaluatedResult != "Error") {
                    expression = lastEvaluatedResult.replace(",", "") + token
                }
                return
            }
            val last = expression.last().toString()
            if (last in operators) {
                expression = expression.dropLast(1) + token
                return
            }
        }
        expression += token
    }

    fun appendSmartBracket() {
        errorMessage = null
        val openCount = expression.count { it == '(' }
        val closeCount = expression.count { it == ')' }
        val lastChar = expression.lastOrNull()
        val shouldClose = openCount > closeCount &&
            lastChar != null &&
            (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e' || lastChar == '%' || lastChar == '!')
        expression += if (shouldClose) ")" else "("
    }

    fun handleBackspace() {
        errorMessage = null
        if (expression.isEmpty()) return
        val funcSuffixes = listOf("asin(", "acos(", "atan(", "sqrt(", "sin(", "cos(", "tan(", "log(", "exp(", "abs(", "ln(")
        val matched = funcSuffixes.firstOrNull { expression.endsWith(it) }
        expression = if (matched != null) {
            expression.dropLast(matched.length)
        } else {
            expression.dropLast(1)
        }
    }

    fun handleEquals() {
        if (expression.isBlank()) return
        when (val res = ExpressionEvaluator.evaluate(expression, isDegreeMode, precision)) {
            is EvalResult.Success -> {
                val prevExpr = expression
                lastEvaluatedResult = res.formatted
                errorMessage = null
                onSaveHistory(ToolId.MAIN_CALCULATOR, prevExpr, res.formatted)
                expression = res.formatted.replace(",", "")
            }
            is EvalResult.Error -> {
                errorMessage = res.message
            }
        }
    }

    val currentCopyValue = livePreview ?: lastEvaluatedResult.ifBlank { expression }

    ToolScreenScaffold(
        title = "Calculator",
        subtitle = if (isScientific) "Scientific • ${if (isDegreeMode) "DEG" else "RAD"}" else "Standard BODMAS",
        onBack = onBack,
        scrollable = false,
        actions = {
            IconButton(
                onClick = {
                    haptics.performIfEnabled(hapticsEnabled)
                    showHistorySheet = true
                },
                modifier = Modifier.testTag("calc_history_button")
            ) {
                Icon(Icons.Rounded.History, contentDescription = "Calculation History")
            }
            IconButton(
                onClick = {
                    if (currentCopyValue.isNotBlank()) {
                        haptics.performIfEnabled(hapticsEnabled)
                        copyTextToClipboard(context, "Calculator Result", currentCopyValue)
                    }
                },
                modifier = Modifier.testTag("calc_copy_button")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Result")
            }
            IconButton(
                onClick = {
                    if (currentCopyValue.isNotBlank()) {
                        haptics.performIfEnabled(hapticsEnabled)
                        val sharePayload = if (expression.isNotBlank() && livePreview != null) {
                            "$expression = $livePreview"
                        } else {
                            currentCopyValue
                        }
                        shareText(context, "Zyndx Calculator Result", sharePayload)
                    }
                },
                modifier = Modifier.testTag("calc_share_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share Result")
            }
        }
    ) {
        // Display Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, zyndxColors.cardBorder),
            shadowElevation = if (zyndxColors.isDark) 0.dp else 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Mode Toggle Chips inside Display header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isScientific,
                            onClick = {
                                haptics.performIfEnabled(hapticsEnabled)
                                isScientific = !isScientific
                            },
                            label = { Text(if (isScientific) "Scientific" else "Scientific Mode") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Functions,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("toggle_scientific_button")
                        )
                        AnimatedVisibility(visible = isScientific) {
                            FilterChip(
                                selected = true,
                                onClick = {
                                    haptics.performIfEnabled(hapticsEnabled)
                                    isDegreeMode = !isDegreeMode
                                },
                                label = { Text(if (isDegreeMode) "DEG" else "RAD") },
                                modifier = Modifier.testTag("toggle_deg_rad_button")
                            )
                        }
                    }
                    if (lastEvaluatedResult.isNotBlank()) {
                        Text(
                            text = "Ans: $lastEvaluatedResult",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                appendToken(lastEvaluatedResult.replace(",", ""))
                            }
                        )
                    }
                }

                // Expression and Result
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScrollState),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = expression.ifEmpty { "0" },
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = if (expression.length > 14) 26.sp else 34.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (expression.isEmpty()) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.testTag("calc_expression_display")
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    when {
                        errorMessage != null -> {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = CoralNegative,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("calc_error_display")
                            )
                        }
                        livePreview != null -> {
                            Text(
                                text = "= $livePreview",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("calc_preview_display")
                            )
                        }
                        else -> {
                            Text(
                                text = " ",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Scientific Pad
        AnimatedVisibility(
            visible = isScientific,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val sciRow1 = listOf(
                    if (isInverseTrig) "asin(" to "sin⁻¹" else "sin(" to "sin",
                    if (isInverseTrig) "acos(" to "cos⁻¹" else "cos(" to "cos",
                    if (isInverseTrig) "atan(" to "tan⁻¹" else "tan(" to "tan",
                    "log(" to "log",
                    "ln(" to "ln"
                )
                val sciRow2 = listOf(
                    "INV" to if (isInverseTrig) "2nd*" else "2nd",
                    "√(" to "√",
                    "^" to "xʸ",
                    "π" to "π",
                    "!" to "n!"
                )
                val sciRow3 = listOf(
                    "e" to "e",
                    "^2" to "x²",
                    "1/(" to "1/x",
                    "abs(" to "|x|",
                    "exp(" to "eˣ"
                )
                listOf(sciRow1, sciRow2, sciRow3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { (token, label) ->
                            SciKeyButton(
                                label = label,
                                isActive = token == "INV" && isInverseTrig,
                                onClick = {
                                    haptics.performIfEnabled(hapticsEnabled)
                                    if (token == "INV") {
                                        isInverseTrig = !isInverseTrig
                                    } else {
                                        appendToken(token)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Standard Keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rows = listOf(
                listOf("AC", "( )", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "DEL", "=")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        CalcKeyButton(
                            key = key,
                            onClick = {
                                haptics.performIfEnabled(hapticsEnabled, strong = key == "=" || key == "AC")
                                when (key) {
                                    "AC" -> {
                                        expression = ""
                                        lastEvaluatedResult = ""
                                        errorMessage = null
                                    }
                                    "( )" -> appendSmartBracket()
                                    "DEL" -> handleBackspace()
                                    "=" -> handleEquals()
                                    else -> appendToken(key)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        val calcHistory = recentHistory.filter { it.toolId == ToolId.MAIN_CALCULATOR.name }
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Recent Calculations",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                if (calcHistory.isEmpty()) {
                    Text(
                        text = "Press = on any calculation to save it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(calcHistory.take(15), key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = zyndxColors.subtleSurface.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        expression = item.result.replace(",", "")
                                        showHistorySheet = false
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = item.expression,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SciKeyButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zyndxColors = LocalZyndxColors.current
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) MaterialTheme.colorScheme.secondary else zyndxColors.subtleSurface,
        border = BorderStroke(1.dp, zyndxColors.cardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CalcKeyButton(
    key: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zyndxColors = LocalZyndxColors.current
    val isEquals = key == "="
    val isClear = key == "AC"
    val isOperator = key in setOf("÷", "×", "−", "+")
    val isUtility = key in setOf("( )", "%")

    val bgColor = when {
        isClear -> zyndxColors.negativeContainer
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isUtility -> zyndxColors.subtleSurface
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        isEquals -> Color.White
        isClear -> zyndxColors.negative
        isOperator -> MaterialTheme.colorScheme.primary
        isUtility -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurface
    }

    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .then(
                if (isEquals) {
                    Modifier
                        .shadow(6.dp, shape, ambientColor = BrandBlue.copy(alpha = 0.35f))
                        .clip(shape)
                        .background(Brush.linearGradient(listOf(BrandBlue, BrandPurple)))
                } else {
                    Modifier
                        .shadow(if (zyndxColors.isDark) 0.dp else 2.dp, shape)
                        .clip(shape)
                        .background(bgColor)
                }
            )
            .clickable(onClick = onClick)
            .testTag("calc_key_$key"),
        contentAlignment = Alignment.Center
    ) {
        if (key == "DEL") {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = key,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = if (key.all { it.isDigit() || it == '.' }) JetBrainsMonoFamily else MaterialTheme.typography.headlineSmall.fontFamily,
                    fontWeight = if (isEquals || isOperator || isClear) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = textColor
            )
        }
    }
}
