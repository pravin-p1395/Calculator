package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ToolId
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBright
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleBright
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZyndxColors
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.TealAccent

fun HapticFeedback.performIfEnabled(enabled: Boolean, strong: Boolean = false) {
    if (enabled) {
        performHapticFeedback(
            if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
    }
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

data class ToolVisualStyle(
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

fun toolVisualStyle(tool: ToolId): ToolVisualStyle {
    return when (tool) {
        ToolId.MAIN_CALCULATOR -> ToolVisualStyle(Icons.Rounded.Calculate, BrandBlueBright, BrandBlue)
        ToolId.NOTE_CALCULATOR -> ToolVisualStyle(Icons.Rounded.CurrencyRupee, BrandIndigo, BrandPurple)
        ToolId.PERCENTAGE -> ToolVisualStyle(Icons.Rounded.Percent, Color(0xFFF59E0B), Color(0xFFEA580C))
        ToolId.DISCOUNT -> ToolVisualStyle(Icons.Rounded.LocalOffer, Color(0xFF22C55E), Color(0xFF15803D))
        ToolId.GST -> ToolVisualStyle(Icons.AutoMirrored.Rounded.TrendingUp, BrandBlue, BrandPurple)
        ToolId.PROFIT_LOSS -> ToolVisualStyle(Icons.Rounded.AccountBalanceWallet, EmeraldPositive, Color(0xFF047857))
        ToolId.CURRENCY -> ToolVisualStyle(Icons.Rounded.CurrencyExchange, CyanAccent, BrandPurple)
        ToolId.EMI -> ToolVisualStyle(Icons.AutoMirrored.Rounded.ReceiptLong, BrandBlue, BrandIndigo)
        ToolId.LOAN -> ToolVisualStyle(Icons.Rounded.AccountBalance, Color(0xFF16A34A), Color(0xFF0F766E))
        ToolId.SIP -> ToolVisualStyle(Icons.Rounded.Savings, BrandIndigo, BrandPurpleBright)
        ToolId.AGE -> ToolVisualStyle(Icons.Rounded.Cake, AmberGold, Color(0xFFEA580C))
        ToolId.DATE -> ToolVisualStyle(Icons.Rounded.CalendarMonth, PinkAccent, Color(0xFFE11D48))
        ToolId.BMI -> ToolVisualStyle(Icons.Rounded.MonitorWeight, BrandBlueBright, CyanAccent)
        ToolId.AREA -> ToolVisualStyle(Icons.Rounded.CropSquare, TealAccent, BrandBlue)
        ToolId.LENGTH -> ToolVisualStyle(Icons.Rounded.Straighten, AmberGold, Color(0xFFD97706))
        ToolId.MASS -> ToolVisualStyle(Icons.Rounded.Scale, Color(0xFF6366F1), BrandPurple)
        ToolId.TEMPERATURE -> ToolVisualStyle(Icons.Rounded.Thermostat, BrandBlue, Color(0xFFEF4444))
        ToolId.SPEED -> ToolVisualStyle(Icons.Rounded.Speed, BrandPurple, Color(0xFF6D28D9))
        ToolId.TIME -> ToolVisualStyle(Icons.Rounded.AccessTime, Color(0xFFF59E0B), Color(0xFFEA580C))
        ToolId.VOLUME -> ToolVisualStyle(Icons.Rounded.ViewInAr, BrandPurpleBright, Color(0xFF6D28D9))
        ToolId.DATA_STORAGE -> ToolVisualStyle(Icons.Rounded.Storage, BrandPurple, PinkAccent)
        ToolId.NUMBER_SYSTEM -> ToolVisualStyle(Icons.Rounded.Tag, TealAccent, BrandIndigo)
    }
}

@Composable
fun ToolBadgeIcon(
    tool: ToolId,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val style = toolVisualStyle(tool)
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(14.dp), ambientColor = style.gradientStart.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(listOf(style.gradientStart, style.gradientEnd))
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolScreenScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    scrollable: Boolean = true,
    actions: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val zyndxColors = LocalZyndxColors.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = { actions() },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                    )
                )
                HorizontalDivider(color = zyndxColors.cardBorder.copy(alpha = 0.7f))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val baseModifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
            if (scrollable) {
                Column(
                    modifier = baseModifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content
                )
            } else {
                Column(
                    modifier = baseModifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val zyndxColors = LocalZyndxColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, zyndxColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (zyndxColors.isDark) 0.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun GradientResultCard(
    title: String,
    primaryValue: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    extraContent: @Composable ColumnScope.() -> Unit = {}
) {
    val zyndxColors = LocalZyndxColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = zyndxColors.heroStart.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(listOf(zyndxColors.heroStart, zyndxColors.heroEnd))
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            extraContent()
        }
    }
}

@Composable
fun ToolNumberInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    suffix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    testTag: String? = null
) {
    val zyndxColors = LocalZyndxColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        prefix = prefix?.let { { Text(it, fontWeight = FontWeight.SemiBold) } },
        suffix = suffix?.let { { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = zyndxColors.cardBorder,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = zyndxColors.subtleSurface.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
fun SegmentedChoiceRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val zyndxColors = LocalZyndxColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(zyndxColors.subtleSurface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(index) },
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BreakdownRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = valueColor
        )
    }
}

@Composable
fun ResultActionBar(
    onCopy: () -> Unit,
    onShare: (() -> Unit)? = null,
    onSaveHistory: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = onCopy,
            enabled = enabled,
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("copy_result_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Copy", maxLines = 1)
        }
        if (onShare != null) {
            FilledTonalButton(
                onClick = onShare,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("share_result_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share", maxLines = 1)
            }
        }
        if (onSaveHistory != null) {
            Button(
                onClick = onSaveHistory,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("save_history_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save", maxLines = 1)
            }
        }
        if (onReset != null) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun ClearResetCopyBar(
    onClearAll: () -> Unit,
    onReset: () -> Unit,
    onCopy: () -> Unit,
    copyEnabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onClearAll,
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("note_clear_all_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Clear All", maxLines = 1, fontSize = 12.sp)
        }
        FilledTonalButton(
            onClick = onReset,
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("note_reset_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Reset", maxLines = 1, fontSize = 12.sp)
        }
        Button(
            onClick = onCopy,
            enabled = copyEnabled,
            modifier = Modifier
                .weight(1.1f)
                .minimumInteractiveComponentSize()
                .testTag("note_copy_result_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Copy Result", maxLines = 1, fontSize = 12.sp)
        }
    }
}

@Composable
fun HeroCalculatorIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        rotate(degrees = -12f, pivot = Offset(w * 0.55f, h * 0.52f)) {
            val bodyLeft = w * 0.14f
            val bodyTop = h * 0.08f
            val bodyW = w * 0.72f
            val bodyH = h * 0.84f
            drawRoundRect(
                color = Color(0xFF1E40AF),
                topLeft = Offset(bodyLeft + 4f, bodyTop + 8f),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = Color(0xFF60A5FA),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Display screen
            drawRoundRect(
                color = Color(0xFFDBEAFE),
                topLeft = Offset(bodyLeft + bodyW * 0.12f, bodyTop + bodyH * 0.11f),
                size = Size(bodyW * 0.76f, bodyH * 0.22f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Keypad dots
            val cols = 3
            val rows = 3
            val startX = bodyLeft + bodyW * 0.22f
            val startY = bodyTop + bodyH * 0.45f
            val stepX = bodyW * 0.28f
            val stepY = bodyH * 0.16f
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val isAccent = r == 2 && c == 2
                    drawCircle(
                        color = if (isAccent) AmberGold else Color.White,
                        radius = bodyW * 0.095f,
                        center = Offset(startX + c * stepX, startY + r * stepY)
                    )
                }
            }
        }
    }
}

@Composable
fun RupeeNotesIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Back note (purple ₹100)
        rotate(-8f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawRoundRect(
                color = Color(0xFFC4B5FD),
                topLeft = Offset(w * 0.08f, h * 0.16f),
                size = Size(w * 0.84f, h * 0.56f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }
        // Middle note (orange ₹200)
        rotate(4f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawRoundRect(
                color = Color(0xFFFDBA74),
                topLeft = Offset(w * 0.08f, h * 0.22f),
                size = Size(w * 0.84f, h * 0.56f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }
        // Front note (clean warm stone ₹500)
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(w * 0.08f, h * 0.28f),
            size = Size(w * 0.84f, h * 0.56f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Color(0xFF94A3B8).copy(alpha = 0.45f),
            topLeft = Offset(w * 0.15f, h * 0.36f),
            size = Size(w * 0.70f, h * 0.40f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCircle(
            color = Color(0xFF475569).copy(alpha = 0.35f),
            radius = h * 0.13f,
            center = Offset(w * 0.34f, h * 0.56f)
        )
        drawCircle(
            color = EmeraldPositive,
            radius = h * 0.07f,
            center = Offset(w * 0.74f, h * 0.45f)
        )
    }
}
