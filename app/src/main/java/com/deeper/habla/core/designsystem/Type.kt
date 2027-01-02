package com.deeper.habla.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.deeper.habla.R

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
    val metric = spanish(24, 32, FontWeight.Bold).copy(fontFeatureSettings = "tnum")
}

/** Changing numbers (progress, summaries) stay aligned without jumping. */
val TabularStyle = arabic(21, 32, FontWeight.SemiBold).copy(fontFeatureSettings = "tnum")

internal val HablaTypography = Typography(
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
