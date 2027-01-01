package com.deeper.habla.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deeper.habla.R

/** Brand palette. Screens use MaterialTheme / HablaTheme tokens, never these directly. */
private object Palette {
    val Forest = Color(0xFF073F32)
    val Deep = Color(0xFF0B3028)
    val Cream = Color(0xFFF7F1E6)
    val Terracotta = Color(0xFFE77C48)
    val Mint = Color(0xFFA8D6BD)
    val White = Color(0xFFFFFFFF)
}

/** Semantic tokens that Material's ColorScheme has no slot for. */

@Immutable
data class HablaExtraColors(
    val isDark: Boolean,
    val success: Color,
    val warning: Color,
    val accent: Color,
    val onAccent: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
)

private val LightExtra = HablaExtraColors(
    isDark = false,
    success = Color(0xFF1F6B48),
    warning = Color(0xFF7D5200),
    accent = Palette.Terracotta,

    onAccent = Color(0xFF2B1206),
    disabledContainer = Color(0xFFE4DDCF),
    disabledContent = Color(0xFF6F776F),
)

private val DarkExtra = HablaExtraColors(
    isDark = true,
    success = Color(0xFF9BDDB4),
    warning = Color(0xFFF0C275),
    accent = Color(0xFFF29A6C),
    onAccent = Color(0xFF2B1206),
    disabledContainer = Color(0xFF1C3A32),
    disabledContent = Color(0xFF86998F),
)

private val LocalHablaColors = staticCompositionLocalOf { LightExtra }


private val LightScheme = lightColorScheme(
    primary = Palette.Forest,
    onPrimary = Palette.White,
    primaryContainer = Color(0xFFD9EBDF),
    onPrimaryContainer = Palette.Deep,
    secondary = Palette.Terracotta,
    onSecondary = Color(0xFF2B1206),
    secondaryContainer = Color(0xFFD9EBDF),
    onSecondaryContainer = Palette.Deep,
    background = Palette.Cream,
    onBackground = Palette.Deep,
    surface = Palette.White,
    onSurface = Palette.Deep,
    surfaceVariant = Color(0xFFEFE7D8),
    onSurfaceVariant = Color(0xFF4C6159),

    surfaceContainerLowest = Palette.White,
    surfaceContainerLow = Palette.White,
    surfaceContainer = Palette.White,
    surfaceContainerHigh = Color(0xFFEFE7D8),
    surfaceContainerHighest = Color(0xFFEFE7D8),
    outline = Color(0xFF8A968C),
    outlineVariant = Color(0xFFDDD3C0),
    error = Color(0xFFA93226),
    onError = Palette.White,
)

private val DarkScheme = darkColorScheme(
    primary = Palette.Mint,
    onPrimary = Palette.Forest,
    primaryContainer = Color(0xFF1F4A3D),
    onPrimaryContainer = Color(0xFFF4EEE2),

    secondary = Color(0xFFF29A6C),
    onSecondary = Color(0xFF2B1206),
    secondaryContainer = Color(0xFF1F4A3D),
    onSecondaryContainer = Color(0xFFF4EEE2),
    background = Color(0xFF08201B),
    onBackground = Color(0xFFF4EEE2),
    surface = Color(0xFF0F2C25),
    onSurface = Color(0xFFF4EEE2),
    surfaceVariant = Color(0xFF173A31),
    onSurfaceVariant = Color(0xFFB5C7BC),
    surfaceContainerLowest = Color(0xFF08201B),
    surfaceContainerLow = Color(0xFF0F2C25),
    surfaceContainer = Color(0xFF0F2C25),
    surfaceContainerHigh = Color(0xFF173A31),
    surfaceContainerHighest = Color(0xFF173A31),
    outline = Color(0xFF6F8A7F),

    outlineVariant = Color(0xFF2B4C42),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF5C0A05),
)

/** 8dp grid with 4/12 half steps (DECISIONS.md). */
object HablaSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
    val screenPadding = 16.dp
    val cardRadius = 16.dp

    val optionRadius = 12.dp
    val buttonHeight = 56.dp
    val optionMinHeight = 56.dp
}

val ArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.noto_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic_bold, FontWeight.Bold),
)

val SpanishFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),

    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun arabic(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = ArabicFamily, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
)

private fun spanish(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = SpanishFamily, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
    textDirection = TextDirection.Ltr,
)

/** Spanish is always set in these, so it stays visually distinct from Arabic. */
object SpanishType {
    val display = spanish(34, 44, FontWeight.Bold)
    val vocabulary = spanish(28, 36, FontWeight.SemiBold)

    val body = spanish(17, 26, FontWeight.Normal)
}

private val HablaTypography = Typography(
    displaySmall = arabic(32, 48, FontWeight.Bold),
    headlineMedium = arabic(26, 40, FontWeight.SemiBold),
    titleLarge = arabic(21, 32, FontWeight.SemiBold),
    titleMedium = arabic(20, 30, FontWeight.Medium),
    titleSmall = arabic(16, 24, FontWeight.SemiBold),
    bodyLarge = arabic(16, 24, FontWeight.Normal),
    bodyMedium = arabic(14, 22, FontWeight.Normal),
    bodySmall = arabic(12, 18, FontWeight.Normal),
    labelLarge = arabic(15, 22, FontWeight.SemiBold),
    labelMedium = arabic(12, 18, FontWeight.Medium),
    labelSmall = arabic(11, 16, FontWeight.Medium),
)


object HablaTheme {
    val colors: HablaExtraColors
        @Composable get() = LocalHablaColors.current
}

@Composable
fun HablaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHablaColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = HablaTypography,
            content = content,
        )
    }
}

