package com.beforeafterreport.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = OutdoorNavy,
    onPrimary = HighContrastWhite,
    primaryContainer = Color(0xFFD6E3F5),
    onPrimaryContainer = OutdoorNavyDark,
    secondary = SafetyAmberDark,
    onSecondary = HighContrastBlack,
    secondaryContainer = Color(0xFFFFE7B0),
    onSecondaryContainer = Color(0xFF3A2A00),
    background = SurfaceLight,
    onBackground = HighContrastBlack,
    surface = CardLight,
    onSurface = HighContrastBlack,
    surfaceVariant = Color(0xFFE4E8ED),
    onSurfaceVariant = Color(0xFF2A3340),
    error = ErrorRed,
    onError = HighContrastWhite,
    outline = OutlineStrong,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EC1F0),
    onPrimary = OutdoorNavyDark,
    primaryContainer = Color(0xFF1B3A63),
    onPrimaryContainer = Color(0xFFD6E3F5),
    secondary = SafetyAmber,
    onSecondary = HighContrastBlack,
    secondaryContainer = Color(0xFF5A4300),
    onSecondaryContainer = Color(0xFFFFE7B0),
    background = SurfaceDark,
    onBackground = HighContrastWhite,
    surface = CardDark,
    onSurface = HighContrastWhite,
    surfaceVariant = Color(0xFF2A333E),
    onSurfaceVariant = Color(0xFFD5DCE4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    outline = Color(0xFF9AA6B4),
)

@Composable
fun BeforeAfterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BeforeAfterTypography,
        content = content,
    )
}
