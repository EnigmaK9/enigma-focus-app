package com.example.enigmafocus.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EnigmaColors.FocusGreen,
    onPrimary = Color.White,
    primaryContainer = EnigmaColors.FocusGreenTint,
    onPrimaryContainer = EnigmaColors.FocusGreenPale,
    secondary = EnigmaColors.FocusGreenLight,
    onSecondary = EnigmaColors.Background,
    secondaryContainer = EnigmaColors.SurfaceElevated,
    onSecondaryContainer = EnigmaColors.TextPrimary,
    tertiary = EnigmaColors.WarningAmberSoft,
    onTertiary = Color.Black,
    background = EnigmaColors.Background,
    onBackground = EnigmaColors.TextPrimary,
    surface = EnigmaColors.Surface,
    onSurface = EnigmaColors.TextPrimary,
    surfaceVariant = EnigmaColors.SurfaceElevated,
    onSurfaceVariant = EnigmaColors.TextSecondary,
    outline = EnigmaColors.BorderSubtle,
    outlineVariant = EnigmaColors.BorderMuted,
    error = EnigmaColors.DangerRed,
    onError = Color.White,
    errorContainer = EnigmaColors.DangerTint,
    onErrorContainer = EnigmaColors.DangerRedSoft
)

@Composable
fun EnigmaFocusTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
