package com.astronex.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.astronex.app.R

/**
 * Primary global font family: Inter (bundled locally in res/font/inter.ttf).
 * Registering only FontWeight.Normal allows Android/Skia FontSynthesis.Weight to produce
 * distinct Regular (400), Medium (500), SemiBold (600), and Bold (700) weights while
 * automatically falling back to system Roboto / Noto Sans fonts for Indic, Urdu, and Arabic.
 */
val FontInter = FontFamily(
    Font(R.font.inter, FontWeight.Normal)
)

// Unified font family aliases so every screen and legacy token uses Inter + system fallback.
val FontSans = FontInter
val FontOutfit = FontInter
val FontDisplay = FontInter
val FontSacred = FontInter
val FontSerif = FontInter
val FontMono = FontInter

/**
 * Centralized reusable AstroRashi mobile typography tokens:
 * - Main page titles: 24sp Bold (700)
 * - Section headings: 20sp Bold (700)
 * - Card headings: 18sp Bold (700)
 * - Subheadings: 16sp Bold (700)
 * - Normal body text / detailed explanations: 16sp SemiBold (600)
 * - Supporting descriptions / labels: 14sp SemiBold (600)
 * - Button text: 16sp Bold (700)
 * - Input fields: 16sp SemiBold (600)
 * - Navigation labels: 13sp SemiBold (600)
 * - Important numerical values: 20–24sp Bold (700)
 */
object AstroTextStyles {
    val pageHeading = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.2).sp
    )
    val sectionHeading = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    )
    val cardHeading = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    )
    val subheading = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
    val body = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp
    )
    val description = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp
    )
    val importantInfo = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
    val importantInfoLarge = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    )
    val metricValue = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    )
    val metricValueLarge = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    )
    val button = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.sp
    )
    val input = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
    val bottomNavLabel = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp
    )
    val supportingLabel = TextStyle(
        fontFamily = FontInter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    )
}

val Typography = Typography(
    displayLarge = AstroTextStyles.pageHeading,
    displayMedium = AstroTextStyles.pageHeading,
    displaySmall = AstroTextStyles.pageHeading,
    headlineLarge = AstroTextStyles.pageHeading,
    headlineMedium = AstroTextStyles.sectionHeading,
    headlineSmall = AstroTextStyles.sectionHeading,
    titleLarge = AstroTextStyles.cardHeading,
    titleMedium = AstroTextStyles.subheading,
    titleSmall = AstroTextStyles.supportingLabel.copy(fontWeight = FontWeight.Bold),
    bodyLarge = AstroTextStyles.body,
    bodyMedium = AstroTextStyles.description,
    bodySmall = AstroTextStyles.supportingLabel,
    labelLarge = AstroTextStyles.button,
    labelMedium = AstroTextStyles.supportingLabel,
    labelSmall = AstroTextStyles.bottomNavLabel
)
