// Navy and violet palette taken from the design mockup, plus status hues Material 3 has no role for.
package com.gamenotif.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Selected chips and segmented buttons use secondaryContainer, so it is the filled violet as in the mockup.
val DarkColors = darkColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3B1F8F),
    onPrimaryContainer = Color(0xFFE9DDFF),
    inversePrimary = Color(0xFF6D28D9),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1E1065),
    secondaryContainer = Color(0xFF7C3AED),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFFF0ABFC),
    onTertiary = Color(0xFF3B0764),
    tertiaryContainer = Color(0xFF4A1D6B),
    onTertiaryContainer = Color(0xFFFAE8FF),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF1A2236),
    onSurfaceVariant = Color(0xFF9AA3B8),
    surfaceTint = Color(0xFF7C3AED),
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = Color(0xFF0F172A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    outline = Color(0xFF66718F),
    outlineVariant = Color(0xFF2A3350),
    surfaceDim = Color(0xFF0B1220),
    surfaceBright = Color(0xFF2F3A57),
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = Color(0xFF131B2E),
    surfaceContainer = Color(0xFF1A2236),
    surfaceContainerHigh = Color(0xFF212A42),
    surfaceContainerHighest = Color(0xFF29334D),
)

val LightColors = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE5FF),
    onPrimaryContainer = Color(0xFF2E1065),
    inversePrimary = Color(0xFFA78BFA),
    secondary = Color(0xFF6D28D9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF7C3AED),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFFA21CAF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFAE8FF),
    onTertiaryContainer = Color(0xFF4A044E),
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFAF8FF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEDEAF8),
    onSurfaceVariant = Color(0xFF475069),
    surfaceTint = Color(0xFF7C3AED),
    inverseSurface = Color(0xFF1A2236),
    inverseOnSurface = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFF7A829B),
    outlineVariant = Color(0xFFD5D8E6),
    surfaceDim = Color(0xFFDDDAEA),
    surfaceBright = Color(0xFFFAF8FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F3FF),
    surfaceContainer = Color(0xFFF0ECFB),
    surfaceContainerHigh = Color(0xFFEAE5F7),
    surfaceContainerHighest = Color(0xFFE3DEF2),
)

val ActiveGreenDark = Color(0xFF4ADE80)
val ActiveGreenLight = Color(0xFF15803D)
val UpcomingCelesteDark = Color(0xFF38BDF8)
val UpcomingCelesteLight = Color(0xFF0369A1)
val WaitingAmberDark = Color(0xFFFBBF24)
val WaitingAmberLight = Color(0xFFB45309)
