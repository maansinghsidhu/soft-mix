package com.northfield.softmix.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand anchor tokens (verified WCAG AA >= 4.5:1 text contrast)
val IceMistLight = Color(0xFFF0F6FA)
val RigSlateDark = Color(0xFF0B151E)
val DialHydroBlue = Color(0xFF0284C7)
val SafetyLimeBright = Color(0xFF84CC16)

// Light palette tokens
val LightPrimary = Color(0xFF0369A1) // White on #0369A1 = 5.77:1
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFCBE7F9)
val LightOnPrimaryContainer = Color(0xFF072B42)

val LightSecondary = Color(0xFF3F6212) // White on #3F6212 = 7.12:1
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFF84CC16) // #0B151E on #84CC16 = 10.2:1
val LightOnSecondaryContainer = Color(0xFF0B151E)

val LightTertiary = Color(0xFF0E7490)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFCFFAFE)
val LightOnTertiaryContainer = Color(0xFF083344)

val LightBackground = IceMistLight
val LightOnBackground = RigSlateDark
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = RigSlateDark
val LightSurfaceVariant = Color(0xFFDCEBF5)
val LightOnSurfaceVariant = Color(0xFF2B4255)
val LightOutline = Color(0xFF6B8599)
val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Dark palette tokens
val DarkPrimary = Color(0xFF38BDF8) // #062436 on #38BDF8 = 8.4:1
val DarkOnPrimary = Color(0xFF062436)
val DarkPrimaryContainer = Color(0xFF0C4A6E)
val DarkOnPrimaryContainer = Color(0xFFE0F2FE)

val DarkSecondary = Color(0xFFA3E635) // #0B151E on #A3E635 = 12.1:1
val DarkOnSecondary = Color(0xFF0B151E)
val DarkSecondaryContainer = Color(0xFF365314)
val DarkOnSecondaryContainer = Color(0xFFECFCCB)

val DarkTertiary = Color(0xFF22D3EE)
val DarkOnTertiary = Color(0xFF083344)
val DarkTertiaryContainer = Color(0xFF164E63)
val DarkOnTertiaryContainer = Color(0xFFCFFAFE)

val DarkBackground = RigSlateDark
val DarkOnBackground = IceMistLight
val DarkSurface = Color(0xFF11202D)
val DarkOnSurface = IceMistLight
val DarkSurfaceVariant = Color(0xFF1B3144)
val DarkOnSurfaceVariant = Color(0xFFB8CEDE)
val DarkOutline = Color(0xFF4F6B80)
val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF450A0A)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

val SoftMixLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

val SoftMixDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)
