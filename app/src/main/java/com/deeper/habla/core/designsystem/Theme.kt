package com.deeper.habla.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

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

object HablaTheme {
    val colors: HablaExtraColors
        @Composable get() = LocalHablaColors.current
}

/**
 * Fixed brand theme: dynamicColor is intentionally off so wallpaper colours
 * never dilute the forest / cream / terracotta identity. Full light and dark
 * schemes, complete shape scale and bundled Arabic + Latin fonts.
 */
@Composable
fun HablaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHablaColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = HablaTypography,
            shapes = HablaShapes,
            content = content,
        )
    }
}

