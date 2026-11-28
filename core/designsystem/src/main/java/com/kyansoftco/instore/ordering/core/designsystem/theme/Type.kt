package com.kyansoftco.instore.ordering.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Project typography.
 *
 * Four tiers mirror AppDimensions (Compact/Medium/Expanded/LargeFormat), because
 * viewing distance changes with device class: a handheld POS/PDA is read from
 * ~20-30cm like a phone, a standard tablet/kiosk from arm's length, and a large
 * standalone/storefront kiosk (21"+) often from a few steps away while standing.
 * Font sizes scale up per tier to stay legible at that distance, not just to
 * fill space.
 */

// -----------------------------------------------------------------------------
// HELPER CREATOR
// -----------------------------------------------------------------------------

private fun createTypography(
    displayLargeSize: TextUnit,
    displayLargeLineHeight: TextUnit,
    displayMediumSize: TextUnit,
    displayMediumLineHeight: TextUnit,
    headlineLargeSize: TextUnit,
    headlineLargeLineHeight: TextUnit,
    headlineMediumSize: TextUnit,
    headlineMediumLineHeight: TextUnit,
    headlineSmallSize: TextUnit,
    headlineSmallLineHeight: TextUnit,
    titleLargeSize: TextUnit,
    titleLargeLineHeight: TextUnit,
    titleMediumSize: TextUnit,
    titleMediumLineHeight: TextUnit,
    titleSmallSize: TextUnit,
    titleSmallLineHeight: TextUnit,
    bodyLargeSize: TextUnit,
    bodyLargeLineHeight: TextUnit,
    bodyMediumSize: TextUnit,
    bodyMediumLineHeight: TextUnit,
    bodySmallSize: TextUnit,
    bodySmallLineHeight: TextUnit,
    labelLargeSize: TextUnit,
    labelLargeLineHeight: TextUnit,
    labelMediumSize: TextUnit,
    labelMediumLineHeight: TextUnit,
    labelSmallSize: TextUnit,
    labelSmallLineHeight: TextUnit,
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = displayLargeSize,
        lineHeight = displayLargeLineHeight,
    ),
    displayMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = displayMediumSize,
        lineHeight = displayMediumLineHeight,
    ),
    headlineLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = headlineLargeSize,
        lineHeight = headlineLargeLineHeight,
    ),
    headlineMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = headlineMediumSize,
        lineHeight = headlineMediumLineHeight,
    ),
    headlineSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = headlineSmallSize,
        lineHeight = headlineSmallLineHeight,
    ),
    titleLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = titleLargeSize,
        lineHeight = titleLargeLineHeight,
    ),
    titleMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = titleMediumSize,
        lineHeight = titleMediumLineHeight,
    ),
    titleSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = titleSmallSize,
        lineHeight = titleSmallLineHeight,
    ),
    bodyLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = bodyLargeSize,
        lineHeight = bodyLargeLineHeight,
    ),
    bodyMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = bodyMediumSize,
        lineHeight = bodyMediumLineHeight,
    ),
    bodySmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = bodySmallSize,
        lineHeight = bodySmallLineHeight,
    ),
    labelLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = labelLargeSize,
        lineHeight = labelLargeLineHeight,
    ),
    labelMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = labelMediumSize,
        lineHeight = labelMediumLineHeight,
    ),
    labelSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = labelSmallSize,
        lineHeight = labelSmallLineHeight,
    ),
)

// -----------------------------------------------------------------------------
// TYPOGRAPHY TIERS
// -----------------------------------------------------------------------------

// Handheld POS/PDA - held close like a phone, but often read quickly on the move
val CompactTypography = createTypography(
    displayLargeSize = 46.sp, displayLargeLineHeight = 54.sp,
    displayMediumSize = 37.sp, displayMediumLineHeight = 47.sp,
    headlineLargeSize = 46.sp, headlineLargeLineHeight = 54.sp,
    headlineMediumSize = 38.sp, headlineMediumLineHeight = 46.sp,
    headlineSmallSize = 34.sp, headlineSmallLineHeight = 42.sp,
    titleLargeSize = 30.sp, titleLargeLineHeight = 38.sp,
    titleMediumSize = 31.sp, titleMediumLineHeight = 39.sp,
    titleSmallSize = 23.sp, titleSmallLineHeight = 31.sp,
    bodyLargeSize = 25.sp, bodyLargeLineHeight = 35.sp,
    bodyMediumSize = 21.sp, bodyMediumLineHeight = 29.sp,
    bodySmallSize = 20.sp, bodySmallLineHeight = 25.sp,
    labelLargeSize = 19.sp, labelLargeLineHeight = 22.sp,
    labelMediumSize = 20.sp, labelMediumLineHeight = 24.sp,
    labelSmallSize = 19.sp, labelSmallLineHeight = 23.sp,
)

// Standard Mobile / Tablets / Small Kiosks
val MediumTypography = createTypography(
    displayLargeSize = 54.sp, displayLargeLineHeight = 62.sp,
    displayMediumSize = 44.sp, displayMediumLineHeight = 52.sp,
    headlineLargeSize = 54.sp, headlineLargeLineHeight = 62.sp,
    headlineMediumSize = 44.sp, headlineMediumLineHeight = 52.sp,
    headlineSmallSize = 38.sp, headlineSmallLineHeight = 46.sp,
    titleLargeSize = 34.sp, titleLargeLineHeight = 42.sp,
    titleMediumSize = 28.sp, titleMediumLineHeight = 36.sp,
    titleSmallSize = 22.sp, titleSmallLineHeight = 30.sp,
    bodyLargeSize = 27.sp, bodyLargeLineHeight = 37.sp,
    bodyMediumSize = 23.sp, bodyMediumLineHeight = 31.sp,
    bodySmallSize = 18.sp, bodySmallLineHeight = 26.sp,
    labelLargeSize = 17.sp, labelLargeLineHeight = 22.sp,
    labelMediumSize = 16.sp, labelMediumLineHeight = 20.sp,
    labelSmallSize = 15.sp, labelSmallLineHeight = 19.sp,
)

// Standard Kiosks (15"-17") - read from arm's length
val ExpandedTypography = createTypography(
    displayLargeSize = 64.sp, displayLargeLineHeight = 72.sp,
    displayMediumSize = 52.sp, displayMediumLineHeight = 60.sp,
    headlineLargeSize = 64.sp, headlineLargeLineHeight = 72.sp,
    headlineMediumSize = 52.sp, headlineMediumLineHeight = 60.sp,
    headlineSmallSize = 44.sp, headlineSmallLineHeight = 52.sp,
    titleLargeSize = 38.sp, titleLargeLineHeight = 46.sp,
    titleMediumSize = 30.sp, titleMediumLineHeight = 40.sp,
    titleSmallSize = 23.sp, titleSmallLineHeight = 33.sp,
    bodyLargeSize = 31.sp, bodyLargeLineHeight = 41.sp,
    bodyMediumSize = 26.sp, bodyMediumLineHeight = 34.sp,
    bodySmallSize = 19.sp, bodySmallLineHeight = 27.sp,
    labelLargeSize = 17.sp, labelLargeLineHeight = 23.sp,
    labelMediumSize = 15.sp, labelMediumLineHeight = 20.sp,
    labelSmallSize = 13.sp, labelSmallLineHeight = 17.sp,
)

// Large-format standalone/storefront kiosks (21"+ displays / 4K)
val LargeFormatTypography = createTypography(
    displayLargeSize = 76.sp, displayLargeLineHeight = 86.sp,
    displayMediumSize = 62.sp, displayMediumLineHeight = 72.sp,
    headlineLargeSize = 76.sp, headlineLargeLineHeight = 86.sp,
    headlineMediumSize = 62.sp, headlineMediumLineHeight = 72.sp,
    headlineSmallSize = 52.sp, headlineSmallLineHeight = 62.sp,
    titleLargeSize = 44.sp, titleLargeLineHeight = 52.sp,
    titleMediumSize = 34.sp, titleMediumLineHeight = 44.sp,
    titleSmallSize = 25.sp, titleSmallLineHeight = 35.sp,
    bodyLargeSize = 36.sp, bodyLargeLineHeight = 46.sp,
    bodyMediumSize = 30.sp, bodyMediumLineHeight = 38.sp,
    bodySmallSize = 21.sp, bodySmallLineHeight = 29.sp,
    labelLargeSize = 19.sp, labelLargeLineHeight = 25.sp,
    labelMediumSize = 17.sp, labelMediumLineHeight = 22.sp,
    labelSmallSize = 14.sp, labelSmallLineHeight = 18.sp,
)

// -----------------------------------------------------------------------------
// COMPATIBILITY & LOCAL PROVIDER
// -----------------------------------------------------------------------------

// Kept for compatibility with any code still referencing the old single-tier name.
// Prefer LocalAppTypography.current (screen-size aware) in new code.
val AppTypography = MediumTypography

val LocalAppTypography = staticCompositionLocalOf { MediumTypography }
