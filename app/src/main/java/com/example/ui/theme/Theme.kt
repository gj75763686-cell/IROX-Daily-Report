package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class IroxExtendedColors(
    val headerBg: Color,
    val headerBgPressed: Color,
    val headerText: Color,
    val headerSubtitle: Color,
    val pageBackground: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val inputBackground: Color,
    val inputBorder: Color,
    val labelText: Color,
    val placeholderText: Color,
    val mutedText: Color,
    val accentLime: Color,
    val limeSoftBg: Color,
    val limeSoftBorder: Color,
    val limeSoftText: Color,
    val limeIcon: Color,
    val danger: Color,
    val ok: Color,
    val toastBg: Color,
    val toastText: Color
)

private val LightExtendedColors = IroxExtendedColors(
    headerBg = IroxInk,
    headerBgPressed = IroxInk2,
    headerText = IroxHeaderText,
    headerSubtitle = IroxHeaderSubtitle,
    pageBackground = IroxIvory,
    cardBackground = IroxCard,
    cardBorder = IroxLine,
    inputBackground = Color.White,
    inputBorder = IroxLine2,
    labelText = IroxLabel,
    placeholderText = IroxPlaceholder,
    mutedText = IroxMuted,
    accentLime = IroxLime,
    limeSoftBg = IroxLimeSoft,
    limeSoftBorder = IroxLimeBorder,
    limeSoftText = IroxLimeText,
    limeIcon = IroxLimeIcon,
    danger = IroxDanger,
    ok = IroxOk,
    toastBg = IroxInk,
    toastText = IroxHeaderText
)

private val DarkExtendedColors = IroxExtendedColors(
    headerBg = IroxInk,
    headerBgPressed = IroxInk2,
    headerText = IroxHeaderText,
    headerSubtitle = IroxHeaderSubtitle,
    pageBackground = IroxDarkBg,
    cardBackground = IroxDarkCard,
    cardBorder = IroxDarkLine,
    inputBackground = Color(0xFF122017),
    inputBorder = IroxDarkLine2,
    labelText = IroxDarkMuted,
    placeholderText = Color(0xFF697D6E),
    mutedText = IroxDarkMuted,
    accentLime = IroxLime,
    limeSoftBg = IroxDarkLimeSoft,
    limeSoftBorder = IroxDarkLimeBorder,
    limeSoftText = IroxDarkLimeText,
    limeIcon = IroxLime,
    danger = Color(0xFFEF5350),
    ok = Color(0xFF2EA967),
    toastBg = Color(0xFF1F3828),
    toastText = IroxHeaderText
)

val LocalIroxColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = IroxInk,
    onPrimary = IroxHeaderText,
    primaryContainer = IroxLimeSoft,
    onPrimaryContainer = IroxLimeText,
    secondary = IroxLime,
    onSecondary = IroxInk,
    background = IroxIvory,
    onBackground = IroxText,
    surface = IroxCard,
    onSurface = IroxText,
    surfaceVariant = IroxIvory,
    onSurfaceVariant = IroxLabel,
    outline = IroxLine2,
    outlineVariant = IroxLine,
    error = IroxDanger,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = IroxLime,
    onPrimary = IroxInk,
    primaryContainer = IroxDarkLimeSoft,
    onPrimaryContainer = IroxDarkLimeText,
    secondary = IroxLime,
    onSecondary = IroxInk,
    background = IroxDarkBg,
    onBackground = IroxDarkText,
    surface = IroxDarkCard,
    onSurface = IroxDarkText,
    surfaceVariant = Color(0xFF1C3023),
    onSurfaceVariant = IroxDarkMuted,
    outline = IroxDarkLine2,
    outlineVariant = IroxDarkLine,
    error = Color(0xFFEF5350),
    onError = Color.Black
)

object IroxTheme {
    val colors: IroxExtendedColors
        @Composable get() = LocalIroxColors.current
}

@Composable
fun IroxDailyReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalIroxColors provides extendedColors,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IroxTypography,
            content = content
        )
    }
}
