package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.repository.ThemeMode
import com.example.data.repository.UserSettings
import com.example.ui.components.BreakdownRow
import com.example.ui.components.GlassCard
import com.example.ui.components.SegmentedChoiceRow
import com.example.ui.components.ToolScreenScaffold
import com.example.ui.components.performIfEnabled
import com.example.ui.theme.LocalZyndxColors

@Composable
fun SettingsScreen(
    settings: UserSettings,
    historyCount: Int,
    onThemeChange: (ThemeMode) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val zyndxColors = LocalZyndxColors.current
    var showConfirmClear by rememberSaveable { mutableStateOf(false) }

    val precisionOptions = listOf(2, 4, 6, 8)
    val precisionIdx = precisionOptions.indexOf(settings.decimalPrecision).let { if (it >= 0) it else 1 }

    ToolScreenScaffold(
        title = "Settings",
        subtitle = "Customize Zyndx Calculator",
        onBack = onBack
    ) {
        // Appearance
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("App Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Light theme is enabled by default",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SegmentedChoiceRow(
                options = ThemeMode.entries.map { it.label },
                selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                onSelect = { idx ->
                    haptics.performIfEnabled(settings.hapticsEnabled)
                    onThemeChange(ThemeMode.entries[idx])
                }
            )
        }

        // Haptics & Precision
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Haptic Feedback", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Subtle vibration on keypad taps",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { enabled ->
                        onHapticsChange(enabled)
                        haptics.performIfEnabled(enabled)
                    },
                    modifier = Modifier.testTag("settings_haptics_switch")
                )
            }

            HorizontalDivider(color = zyndxColors.cardBorder)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PrecisionManufacturing, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Decimal Precision", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Maximum decimal digits shown in results",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SegmentedChoiceRow(
                options = precisionOptions.map { "$it digits" },
                selectedIndex = precisionIdx,
                onSelect = { idx ->
                    haptics.performIfEnabled(settings.hapticsEnabled)
                    onPrecisionChange(precisionOptions[idx])
                }
            )
        }

        // Storage & History
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Local History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "$historyCount saved calculations on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showConfirmClear = true },
                    enabled = historyCount > 0,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = zyndxColors.negativeContainer,
                        contentColor = zyndxColors.negative
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_clear_history_button")
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clear")
                }
            }
        }

        // App Information
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text("App Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            BreakdownRow("App Name", "Zyndx Calculator")
            BreakdownRow("Version", "1.0.1")
            BreakdownRow("Mode", "100% Offline • No Ads")
            BreakdownRow("Developer", "Pravin P", valueColor = MaterialTheme.colorScheme.primary, bold = true)
        }

        Spacer(Modifier.height(12.dp))
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text("Clear Calculation History?") },
            text = { Text("All $historyCount saved calculation records will be deleted from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearHistory()
                    showConfirmClear = false
                    Toast.makeText(context, "History cleared", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Clear", color = zyndxColors.negative)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
