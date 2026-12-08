package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.math.NoteCalculatorEngine
import com.example.domain.math.NumberFormatter
import com.example.domain.model.ToolId
import com.example.ui.components.ClearResetCopyBar
import com.example.ui.components.GradientResultCard
import com.example.ui.components.ToolScreenScaffold
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.performIfEnabled
import com.example.ui.components.shareText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZyndxColors
import com.example.ui.theme.Note100Color
import com.example.ui.theme.Note10Color
import com.example.ui.theme.Note200Color
import com.example.ui.theme.Note20Color
import com.example.ui.theme.Note2Color
import com.example.ui.theme.Note500Color
import com.example.ui.theme.Note50Color
import com.example.ui.theme.Note5Color

@Composable
fun NoteCalculatorScreen(
    hapticsEnabled: Boolean,
    onSaveHistory: (ToolId, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current

    val textInputs = remember {
        mutableStateMapOf<Int, String>().apply {
            NoteCalculatorEngine.supportedDenominations.forEach { put(it, "") }
        }
    }

    val numericQuantities = NoteCalculatorEngine.supportedDenominations.associateWith { denom ->
        textInputs[denom]?.toLongOrNull()?.coerceIn(0L, 9_999_999L) ?: 0L
    }

    val summary = remember(numericQuantities.toMap()) {
        NoteCalculatorEngine.calculate(numericQuantities)
    }

    fun clearAll() {
        NoteCalculatorEngine.supportedDenominations.forEach { textInputs[it] = "" }
    }

    fun resetToDefault() {
        clearAll()
        Toast.makeText(context, "Note counter reset", Toast.LENGTH_SHORT).show()
    }

    ToolScreenScaffold(
        title = "Note Calculator",
        subtitle = "Indian Currency Counter (₹2 – ₹500)",
        onBack = onBack,
        actions = {
            IconButton(
                onClick = {
                    if (summary.totalNotes > 0) {
                        haptics.performIfEnabled(hapticsEnabled)
                        onSaveHistory(
                            ToolId.NOTE_CALCULATOR,
                            "${summary.totalNotes} notes",
                            NumberFormatter.formatInrWhole(summary.grandTotal)
                        )
                        Toast.makeText(context, "Saved to history", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = summary.totalNotes > 0,
                modifier = Modifier.testTag("note_save_button")
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save to History")
            }
            IconButton(
                onClick = {
                    if (summary.totalNotes > 0) {
                        haptics.performIfEnabled(hapticsEnabled)
                        shareText(context, "Indian Currency Note Count", summary.toFormattedReport())
                    }
                },
                enabled = summary.totalNotes > 0,
                modifier = Modifier.testTag("note_share_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share Result")
            }
        }
    ) {
        // Grand Total Summary Banner
        GradientResultCard(
            title = "Grand Total",
            primaryValue = NumberFormatter.formatInrWhole(summary.grandTotal),
            subtitle = summary.amountInWords,
            modifier = Modifier
                .animateContentSize()
                .testTag("note_grand_total_card")
        ) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Total Notes: ${summary.totalNotes}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                        color = Color.White,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("note_total_count_text")
                    )
                }
                Text(
                    text = "${summary.items.count { it.quantity > 0 }} active denominations",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Clear All, Reset, Copy Result Bar
        ClearResetCopyBar(
            onClearAll = {
                haptics.performIfEnabled(hapticsEnabled, strong = true)
                clearAll()
            },
            onReset = {
                haptics.performIfEnabled(hapticsEnabled, strong = true)
                resetToDefault()
            },
            onCopy = {
                haptics.performIfEnabled(hapticsEnabled)
                copyTextToClipboard(context, "Note Calculator Result", summary.toFormattedReport())
            },
            copyEnabled = summary.totalNotes > 0
        )

        // Denomination Rows
        summary.items.forEach { item ->
            val denom = item.denomination
            val inputVal = textInputs[denom] ?: ""
            val accentColor = noteAccentColor(denom)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_row_$denom"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (item.quantity > 0) 1.5.dp else 1.dp,
                    color = if (item.quantity > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else zyndxColors.cardBorder
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (zyndxColors.isDark) 0.dp else 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Note value badge
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹$denom",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accentColor
                        )
                    }

                    // Minus stepper
                    FilledTonalIconButton(
                        onClick = {
                            haptics.performIfEnabled(hapticsEnabled)
                            val next = (item.quantity - 1L).coerceAtLeast(0L)
                            textInputs[denom] = if (next == 0L) "" else next.toString()
                        },
                        enabled = item.quantity > 0,
                        modifier = Modifier
                            .size(44.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("note_minus_$denom")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease ₹$denom notes")
                    }

                    // Quantity Input
                    OutlinedTextField(
                        value = inputVal,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(7)
                            textInputs[denom] = digits
                        },
                        placeholder = {
                            Text(
                                "0",
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = zyndxColors.cardBorder,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_input_$denom")
                    )

                    // Plus stepper
                    FilledTonalIconButton(
                        onClick = {
                            haptics.performIfEnabled(hapticsEnabled)
                            val next = (item.quantity + 1L).coerceAtMost(9_999_999L)
                            textInputs[denom] = next.toString()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("note_plus_$denom")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase ₹$denom notes")
                    }

                    // Subtotal
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.width(86.dp)
                    ) {
                        Text(
                            text = NumberFormatter.formatInrWhole(item.subtotal),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (item.subtotal > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.testTag("note_subtotal_$denom")
                        )
                        Text(
                            text = "${item.quantity} pcs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private fun noteAccentColor(denom: Int): Color {
    return when (denom) {
        500 -> Note500Color
        200 -> Note200Color
        100 -> Note100Color
        50 -> Note50Color
        20 -> Note20Color
        10 -> Note10Color
        5 -> Note5Color
        else -> Note2Color
    }
}
