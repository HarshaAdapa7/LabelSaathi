package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

// Atkinson Hyperlegible is designed specifically for low-vision & elderly readers
val BodyFontFamily = FontFamily(
    Font(R.font.atkinson_hyperlegible, FontWeight.Normal),
    Font(R.font.atkinson_hyperlegible, FontWeight.Bold),
)

val LabelSaathiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
)

fun scaledTypography(largeTextEnabled: Boolean): Typography {
    if (!largeTextEnabled) return LabelSaathiTypography
    val factor = 1.18f
    return LabelSaathiTypography.copy(
        headlineMedium = LabelSaathiTypography.headlineMedium.copy(
            fontSize = LabelSaathiTypography.headlineMedium.fontSize * factor,
            lineHeight = LabelSaathiTypography.headlineMedium.lineHeight * factor,
        ),
        headlineSmall = LabelSaathiTypography.headlineSmall.copy(
            fontSize = LabelSaathiTypography.headlineSmall.fontSize * factor,
            lineHeight = LabelSaathiTypography.headlineSmall.lineHeight * factor,
        ),
        titleLarge = LabelSaathiTypography.titleLarge.copy(
            fontSize = LabelSaathiTypography.titleLarge.fontSize * factor,
            lineHeight = LabelSaathiTypography.titleLarge.lineHeight * factor,
        ),
        titleMedium = LabelSaathiTypography.titleMedium.copy(
            fontSize = LabelSaathiTypography.titleMedium.fontSize * factor,
            lineHeight = LabelSaathiTypography.titleMedium.lineHeight * factor,
        ),
        bodyLarge = LabelSaathiTypography.bodyLarge.copy(
            fontSize = LabelSaathiTypography.bodyLarge.fontSize * factor,
            lineHeight = LabelSaathiTypography.bodyLarge.lineHeight * factor,
        ),
        bodyMedium = LabelSaathiTypography.bodyMedium.copy(
            fontSize = LabelSaathiTypography.bodyMedium.fontSize * factor,
            lineHeight = LabelSaathiTypography.bodyMedium.lineHeight * factor,
        ),
        labelLarge = LabelSaathiTypography.labelLarge.copy(
            fontSize = LabelSaathiTypography.labelLarge.fontSize * factor,
            lineHeight = LabelSaathiTypography.labelLarge.lineHeight * factor,
        ),
    )
}
