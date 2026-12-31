package com.deeper.habla.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object HablaColors {
    val LightBackground = Color(0xFFF6F5F1)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFEEECE5)
    val LightPrimary = Color(0xFF245B52)
    val LightPrimarySoft = Color(0xFFE2EEE9)
    val LightSecondary = Color(0xFFB47C45)
    val LightTextPrimary = Color(0xFF202724)
    val LightTextSecondary = Color(0xFF4E5A54)
    val LightBorder = Color(0xFFDDE2DC)
    val LightSuccess = Color(0xFF24734F)
    val LightError = Color(0xFFB33B37)
    val DarkBackground = Color(0xFF141A18)
    val DarkSurface = Color(0xFF1D2622)
    val DarkSurfaceElevated = Color(0xFF27332D)
    val DarkPrimary = Color(0xFF91C5B1)
    val DarkPrimarySoft = Color(0xFF293F36)
    val DarkSecondary = Color(0xFFD2A66F)
    val DarkTextPrimary = Color(0xFFF0F3EF)
    val DarkTextSecondary = Color(0xFFA8B4AC)
    val DarkBorder = Color(0xFF39453F)
    val DarkSuccess = Color(0xFF8BD1A8)
    val DarkError = Color(0xFFF18C86)
}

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
    val buttonHeight = 48.dp
    val optionMinHeight = 56.dp
}

private val HablaTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold, lineHeight = 34.sp),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
)

@Composable
fun HablaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = HablaColors.DarkPrimary,
            primaryContainer = HablaColors.DarkPrimarySoft,
            secondary = HablaColors.DarkSecondary,
            background = HablaColors.DarkBackground,
            surface = HablaColors.DarkSurface,
            surfaceVariant = HablaColors.DarkSurfaceElevated,
            onPrimary = HablaColors.DarkBackground,
            onBackground = HablaColors.DarkTextPrimary,
            onSurface = HablaColors.DarkTextPrimary,
            onSurfaceVariant = HablaColors.DarkTextSecondary,
            outline = HablaColors.DarkBorder,
            error = HablaColors.DarkError,
        )
    } else {
        lightColorScheme(
            primary = HablaColors.LightPrimary,
            primaryContainer = HablaColors.LightPrimarySoft,
            secondary = HablaColors.LightSecondary,
            background = HablaColors.LightBackground,
            surface = HablaColors.LightSurface,
            surfaceVariant = HablaColors.LightSurfaceElevated,
            onPrimary = HablaColors.LightSurface,
            onBackground = HablaColors.LightTextPrimary,
            onSurface = HablaColors.LightTextPrimary,
            onSurfaceVariant = HablaColors.LightTextSecondary,
            outline = HablaColors.LightBorder,
            error = HablaColors.LightError,
        )
    }
    MaterialTheme(colorScheme = colors, typography = HablaTypography, content = content)
}
