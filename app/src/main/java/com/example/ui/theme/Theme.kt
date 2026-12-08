package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.repository.ThemeMode

@Immutable
data class ZyndxExtendedColors(
    val cardBorder: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val noteBannerStart: Color,
    val noteBannerEnd: Color,
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val subtleSurface: Color,
    val isDark: Boolean
)

val LocalZyndxColors = staticCompositionLocalOf {
    ZyndxExtendedColors(
        cardBorder = LightBorder,
        heroStart = BrandBlue,
        heroEnd = BrandPurple,
        noteBannerStart = Color(0xFFE7EEFF),
        noteBannerEnd = Color(0xFFF1E8FF),
        positive = EmeraldPositive,
        positiveContainer = EmeraldSoft,
        negative = CoralNegative,
        negativeContainer = CoralSoft,
        warning = AmberGold,
        warningContainer = AmberSoft,
        subtleSurface = LightSurfaceVariant,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = BrandBlueDeep,
    secondary = BrandPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = AmberGold,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = CoralNegative,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = BrandPurpleBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = AmberGold,
    onTertiary = Color(0xFF1F1600),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = CoralNegative,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZyndxCalculatorTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) {
        ZyndxExtendedColors(
            cardBorder = DarkBorder,
            heroStart = Color(0xFF1D4ED8),
            heroEnd = Color(0xFF6D28D9),
            noteBannerStart = Color(0xFF172554),
            noteBannerEnd = Color(0xFF2E1065),
            positive = EmeraldPositive,
            positiveContainer = Color(0xFF064E3B),
            negative = Color(0xFFF87171),
            negativeContainer = Color(0xFF7F1D1D),
            warning = AmberGold,
            warningContainer = Color(0xFF78350F),
            subtleSurface = DarkSurfaceVariant,
            isDark = true
        )
    } else {
        ZyndxExtendedColors(
            cardBorder = LightBorder,
            heroStart = BrandBlue,
            heroEnd = BrandPurple,
            noteBannerStart = Color(0xFFE4ECFF),
            noteBannerEnd = Color(0xFFF1E8FF),
            positive = EmeraldPositive,
            positiveContainer = EmeraldSoft,
            negative = CoralNegative,
            negativeContainer = CoralSoft,
            warning = AmberGold,
            warningContainer = AmberSoft,
            subtleSurface = LightSurfaceVariant,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalZyndxColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
