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
 *
 * Sizes follow the Material 3 type scale at the Compact tier and grow gradually per
 * tier. Every style is monotonic: a larger tier never uses a smaller size than a
 * smaller tier. Line heights are ~1.4-1.6x the font size, which suits Persian text
 * (Vazirmatn has tall ascenders/descenders and clips easily with tight line heights).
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

// Handheld POS/PDA and phones - held close, read quickly. Closest to the Material 3 baseline.
val CompactTypography = createTypography(
    displayLargeSize = 40.sp, displayLargeLineHeight = 48.sp,
    displayMediumSize = 34.sp, displayMediumLineHeight = 42.sp,
    headlineLargeSize = 28.sp, headlineLargeLineHeight = 36.sp,
    headlineMediumSize = 24.sp, headlineMediumLineHeight = 32.sp,
    headlineSmallSize = 22.sp, headlineSmallLineHeight = 30.sp,
    titleLargeSize = 20.sp, titleLargeLineHeight = 28.sp,
    titleMediumSize = 16.sp, titleMediumLineHeight = 24.sp,
    titleSmallSize = 14.sp, titleSmallLineHeight = 22.sp,
    bodyLargeSize = 16.sp, bodyLargeLineHeight = 26.sp,
    bodyMediumSize = 14.sp, bodyMediumLineHeight = 22.sp,
    bodySmallSize = 12.sp, bodySmallLineHeight = 18.sp,
    labelLargeSize = 14.sp, labelLargeLineHeight = 20.sp,
    labelMediumSize = 12.sp, labelMediumLineHeight = 18.sp,
    labelSmallSize = 11.sp, labelSmallLineHeight = 16.sp,
)

// Standard Mobile / Tablets / Small Kiosks
val MediumTypography = createTypography(
    displayLargeSize = 48.sp, displayLargeLineHeight = 56.sp,
    displayMediumSize = 40.sp, displayMediumLineHeight = 48.sp,
    headlineLargeSize = 32.sp, headlineLargeLineHeight = 40.sp,
    headlineMediumSize = 28.sp, headlineMediumLineHeight = 36.sp,
    headlineSmallSize = 24.sp, headlineSmallLineHeight = 32.sp,
    titleLargeSize = 22.sp, titleLargeLineHeight = 30.sp,
    titleMediumSize = 17.sp, titleMediumLineHeight = 26.sp,
    titleSmallSize = 15.sp, titleSmallLineHeight = 22.sp,
    bodyLargeSize = 17.sp, bodyLargeLineHeight = 27.sp,
    bodyMediumSize = 15.sp, bodyMediumLineHeight = 24.sp,
    bodySmallSize = 13.sp, bodySmallLineHeight = 20.sp,
    labelLargeSize = 15.sp, labelLargeLineHeight = 22.sp,
    labelMediumSize = 13.sp, labelMediumLineHeight = 18.sp,
    labelSmallSize = 12.sp, labelSmallLineHeight = 16.sp,
)

// Standard Kiosks (15"-17") - read from arm's length
val ExpandedTypography = createTypography(
    displayLargeSize = 54.sp, displayLargeLineHeight = 62.sp,
    displayMediumSize = 44.sp, displayMediumLineHeight = 52.sp,
    headlineLargeSize = 36.sp, headlineLargeLineHeight = 44.sp,
    headlineMediumSize = 30.sp, headlineMediumLineHeight = 38.sp,
    headlineSmallSize = 26.sp, headlineSmallLineHeight = 34.sp,
    titleLargeSize = 24.sp, titleLargeLineHeight = 32.sp,
    titleMediumSize = 19.sp, titleMediumLineHeight = 28.sp,
    titleSmallSize = 16.sp, titleSmallLineHeight = 24.sp,
    bodyLargeSize = 19.sp, bodyLargeLineHeight = 29.sp,
    bodyMediumSize = 17.sp, bodyMediumLineHeight = 26.sp,
    bodySmallSize = 14.sp, bodySmallLineHeight = 22.sp,
    labelLargeSize = 16.sp, labelLargeLineHeight = 24.sp,
    labelMediumSize = 14.sp, labelMediumLineHeight = 20.sp,
    labelSmallSize = 12.sp, labelSmallLineHeight = 18.sp,
)

// Large-format standalone/storefront kiosks (21"+ displays / 4K)
val LargeFormatTypography = createTypography(
    displayLargeSize = 64.sp, displayLargeLineHeight = 72.sp,
    displayMediumSize = 52.sp, displayMediumLineHeight = 60.sp,
    headlineLargeSize = 42.sp, headlineLargeLineHeight = 50.sp,
    headlineMediumSize = 34.sp, headlineMediumLineHeight = 42.sp,
    headlineSmallSize = 30.sp, headlineSmallLineHeight = 38.sp,
    titleLargeSize = 28.sp, titleLargeLineHeight = 36.sp,
    titleMediumSize = 22.sp, titleMediumLineHeight = 32.sp,
    titleSmallSize = 18.sp, titleSmallLineHeight = 26.sp,
    bodyLargeSize = 22.sp, bodyLargeLineHeight = 32.sp,
    bodyMediumSize = 19.sp, bodyMediumLineHeight = 28.sp,
    bodySmallSize = 16.sp, bodySmallLineHeight = 24.sp,
    labelLargeSize = 18.sp, labelLargeLineHeight = 26.sp,
    labelMediumSize = 16.sp, labelMediumLineHeight = 22.sp,
    labelSmallSize = 14.sp, labelSmallLineHeight = 20.sp,
)

// -----------------------------------------------------------------------------
// COMPATIBILITY & LOCAL PROVIDER
// -----------------------------------------------------------------------------

// Kept for compatibility with any code still referencing the old single-tier name.
// Prefer LocalAppTypography.current (screen-size aware) in new code.
val AppTypography = MediumTypography

val LocalAppTypography = staticCompositionLocalOf { MediumTypography }
