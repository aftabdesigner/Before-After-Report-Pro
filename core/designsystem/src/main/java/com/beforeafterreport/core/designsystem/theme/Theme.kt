package com.beforeafterreport.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class WorkReportColors(
    val bg: Color,
    val ink: Color,
    val paper: Color,
    val mut: Color,
    val line: Color,
    val deep: Color,
    val lime: Color,
    val soft: Color,
    val accent: Color,
    val isDark: Boolean,
)

val LocalWorkReportColors = staticCompositionLocalOf {
    WorkReportColors(
        bg = LightBg,
        ink = LightInk,
        paper = LightPaper,
        mut = LightMut,
        line = LightLine,
        deep = DeepBrand,
        lime = ElectricLime,
        soft = LightSoft,
        accent = AccentTeal,
        isDark = false,
    )
}

private val LightScheme = lightColorScheme(
    primary = DeepBrand,
    onPrimary = Color.White,
    primaryContainer = LightSoft,
    onPrimaryContainer = DeepBrand,
    secondary = ElectricLime,
    onSecondary = DeepBrand,
    secondaryContainer = LightSoft,
    onSecondaryContainer = LightInk,
    background = LightBg,
    onBackground = LightInk,
    surface = LightPaper,
    onSurface = LightInk,
    surfaceVariant = LightSoft,
    onSurfaceVariant = LightMut,
    error = ErrorRed,
    onError = Color.White,
    outline = LightLine,
)

private val DarkScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = DeepBrand,
    primaryContainer = DarkSoft,
    onPrimaryContainer = DarkInk,
    secondary = ElectricLime,
    onSecondary = DeepBrand,
    secondaryContainer = DarkSoft,
    onSecondaryContainer = DarkInk,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkPaper,
    onSurface = DarkInk,
    surfaceVariant = DarkSoft,
    onSurfaceVariant = DarkMut,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    outline = DarkLine,
)

@Composable
fun BeforeAfterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val tokens = if (darkTheme) {
        WorkReportColors(DarkBg, DarkInk, DarkPaper, DarkMut, DarkLine, DeepBrand, ElectricLime, DarkSoft, AccentTeal, true)
    } else {
        WorkReportColors(LightBg, LightInk, LightPaper, LightMut, LightLine, DeepBrand, ElectricLime, LightSoft, AccentTeal, false)
    }
    CompositionLocalProvider(LocalWorkReportColors provides tokens) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = WorkReportTypography,
            content = content,
        )
    }
}

@Composable
fun workColors(): WorkReportColors = LocalWorkReportColors.current
