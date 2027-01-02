package com.deeper.habla.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Habla brand palette. These primitives are private: screens consume semantic
 * roles from MaterialTheme.colorScheme or HablaTheme.colors, never raw colors.
 */
private object Palette {
    val Forest = Color(0xFF073F32)
    val Deep = Color(0xFF0B3028)
    val Cream = Color(0xFFF7F1E6)
    val Terracotta = Color(0xFFE77C48)
    val Mint = Color(0xFFA8D6BD)
    val White = Color(0xFFFFFFFF)
    val Ink = Color(0xFF2B1206)
    val Ivory = Color(0xFFF4EEE2)
}

/** Semantic tokens that Material's ColorScheme has no slot for. */
@Immutable
data class HablaExtraColors(
    val isDark: Boolean,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val heroScrim: Color,
    val onHero: Color,
)

internal val LightExtra = HablaExtraColors(
    isDark = false,
    success = Color(0xFF1F6B48),
    successContainer = Color(0xFFD9EBDF),
    onSuccessContainer = Color(0xFF0B3028),
    warning = Color(0xFF7D5200),
    warningContainer = Color(0xFFF4E3C4),
    onWarningContainer = Color(0xFF4A3100),
    accent = Palette.Terracotta,
    onAccent = Palette.Ink,
    accentContainer = Color(0xFFF7DFD0),
    onAccentContainer = Color(0xFF3A1B0B),
    disabledContainer = Color(0xFFE4DDCF),
    disabledContent = Color(0xFF6F776F),
    heroScrim = Palette.Deep,
    onHero = Palette.Cream,
)

internal val DarkExtra = HablaExtraColors(
    isDark = true,
    success = Color(0xFF9BDDB4),
    successContainer = Color(0xFF1F4A3D),
    onSuccessContainer = Color(0xFFF4EEE2),
    warning = Color(0xFFF0C275),
    warningContainer = Color(0xFF4A3717),
    onWarningContainer = Color(0xFFFCE9C8),
    accent = Color(0xFFF29A6C),
    onAccent = Palette.Ink,
    accentContainer = Color(0xFF4A2A1B),
    onAccentContainer = Color(0xFFFCE4D6),
    disabledContainer = Color(0xFF1C3A32),
    disabledContent = Color(0xFF86998F),
    heroScrim = Palette.Deep,
    onHero = Palette.Ivory,
)

internal val LocalHablaColors = staticCompositionLocalOf { LightExtra }

/**
 * Complete fixed-brand schemes: every M3 role is defined explicitly so no
 * default purple Material 3 slot can leak into the Habla identity.
 */
internal val LightScheme = lightColorScheme(
    primary = Palette.Forest,
    onPrimary = Palette.White,
    primaryContainer = Color(0xFFD9EBDF),
    onPrimaryContainer = Palette.Deep,

    secondary = Palette.Terracotta,
    onSecondary = Palette.Ink,
    secondaryContainer = Color(0xFFF7DFD0),
    onSecondaryContainer = Color(0xFF3A1B0B),

    tertiary = Color(0xFF1F6B48),
    onTertiary = Palette.White,
    tertiaryContainer = Color(0xFFD9EBDF),
    onTertiaryContainer = Palette.Deep,

    error = Color(0xFFA93226),
    onError = Palette.White,
    errorContainer = Color(0xFFF9DDD8),
    onErrorContainer = Color(0xFF5C0A05),

    background = Palette.Cream,
    onBackground = Palette.Deep,
    surface = Palette.White,
    onSurface = Palette.Deep,
    surfaceVariant = Color(0xFFEFE7D8),
    onSurfaceVariant = Color(0xFF4C6159),
    surfaceTint = Palette.Forest,

    surfaceDim = Color(0xFFE4DDCF),
    surfaceBright = Palette.White,
    surfaceContainerLowest = Palette.White,
    surfaceContainerLow = Color(0xFFFBF7F0),
    surfaceContainer = Palette.Cream,
    surfaceContainerHigh = Color(0xFFEFE7D8),
    surfaceContainerHighest = Color(0xFFE4DDCF),

    outline = Color(0xFF8A968C),
    outlineVariant = Color(0xFFDDD3C0),
    scrim = Color(0xFF000000),
    inverseSurface = Palette.Deep,
    inverseOnSurface = Palette.Ivory,
    inversePrimary = Palette.Mint,
)

internal val DarkScheme = darkColorScheme(
    primary = Palette.Mint,
    onPrimary = Palette.Forest,
    primaryContainer = Color(0xFF1F4A3D),
    onPrimaryContainer = Palette.Ivory,

    secondary = Color(0xFFF29A6C),
    onSecondary = Palette.Ink,
    secondaryContainer = Color(0xFF4A2A1B),
    onSecondaryContainer = Color(0xFFFCE4D6),

    tertiary = Color(0xFF9BDDB4),
    onTertiary = Palette.Forest,
    tertiaryContainer = Color(0xFF1F4A3D),
    onTertiaryContainer = Palette.Ivory,

    error = Color(0xFFFFB4A9),
    onError = Color(0xFF5C0A05),
    errorContainer = Color(0xFF5C1A14),
    onErrorContainer = Color(0xFFFFDAD5),

    background = Color(0xFF08201B),
    onBackground = Palette.Ivory,
    surface = Color(0xFF0F2C25),
    onSurface = Palette.Ivory,
    surfaceVariant = Color(0xFF173A31),
    onSurfaceVariant = Color(0xFFB5C7BC),
    surfaceTint = Palette.Mint,

    surfaceDim = Color(0xFF08201B),
    surfaceBright = Color(0xFF173A31),
    surfaceContainerLowest = Color(0xFF061915),
    surfaceContainerLow = Color(0xFF08201B),
    surfaceContainer = Color(0xFF0F2C25),
    surfaceContainerHigh = Color(0xFF173A31),
    surfaceContainerHighest = Color(0xFF1F4A3D),

    outline = Color(0xFF6F8A7F),
    outlineVariant = Color(0xFF2B4C42),
    scrim = Color(0xFF000000),
    inverseSurface = Palette.Ivory,
    inverseOnSurface = Palette.Deep,
    inversePrimary = Palette.Forest,
)
