package com.example.enigmafocus.theme

import androidx.compose.ui.graphics.Color

object EnigmaColors {
    // Core dark surfaces (high contrast, neutral charcoal for grayscale clarity)
    val Background = Color(0xFF101211)
    val Surface = Color(0xFF181B19)
    val SurfaceElevated = Color(0xFF222624)
    val SurfaceNav = Color(0xFF141715)
    val CodeBackground = Color(0xFF0D100E)

    // Grayscale-safe structural borders (distinct by luminance, not hue alone)
    val BorderSubtle = Color(0xFF2D3330)
    val BorderMuted = Color(0xFF3E4642)
    val BorderActive = Color(0xFF66BB6A)
    val BorderDanger = Color(0xFFE57373)
    val BorderWarning = Color(0xFFFFB74D)
    val BorderSleep = Color(0xFF7986CB)

    // Focus green accent palette
    val FocusGreen = Color(0xFF4CAF50)
    val FocusGreenDark = Color(0xFF2E7D32)
    val FocusGreenLight = Color(0xFF81C784)
    val FocusGreenPale = Color(0xFFA5D6A7)
    val FocusGreenTint = Color(0xFF153121)
    val FocusGreenTintSubtle = Color(0xFF132219)

    // Semantic status colors
    val DangerRed = Color(0xFFD32F2F)
    val DangerRedBright = Color(0xFFE53935)
    val DangerRedSoft = Color(0xFFFF8A80)
    val DangerRedPale = Color(0xFFFFCDD2)
    val DangerTint = Color(0xFF2B1717)

    val WarningAmber = Color(0xFFFF9800)
    val WarningAmberSoft = Color(0xFFFFB74D)
    val WarningAmberPale = Color(0xFFFFCC80)
    val WarningTint = Color(0xFF2B2114)

    val InfoCyan = Color(0xFF80DEEA)
    val InfoBlue = Color(0xFF81D4FA)
    val InfoTeal = Color(0xFF80CBC4)

    // Sleep mode indigo palette
    val SleepBackground = Color(0xF5070A12)
    val SleepSurface = Color(0xFF172036)
    val SleepIndigo = Color(0xFF3F51B5)
    val SleepIndigoDark = Color(0xFF1A237E)
    val SleepIndigoSoft = Color(0xFF9FA8DA)
    val SleepIndigoPale = Color(0xFFC5CAE9)
    val SleepMoon = Color(0xFFFFE082)

    // Block screen background
    val BlockBackground = Color(0xFF0E1311)

    // Typography hierarchy
    val TextPrimary = Color(0xFFF5F7F6)
    val TextSecondary = Color(0xFFB4BDB8)
    val TextMuted = Color(0xFF87928C)
    val TextDisabled = Color(0xFF96A1A8)
}
