package com.kyansoftco.instore.ordering.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AppDimensions(
    val paddingExtraSmall: Dp = 4.dp,
    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 16.dp,
    val paddingLarge: Dp = 24.dp,
    val minTouchTargetSize: Dp = 48.dp, // Standard touch target, larger for gloved/industrial use
    val defaultButtonHeight: Dp = 48.dp,
    val isScrollableByDefault: Boolean = false,
)

// Compact screens (POS/PDA handhelds) - taller buttons for easier scanning, smaller paddings
val CompactDimensions = AppDimensions(
    paddingExtraSmall = 2.dp,
    paddingSmall = 6.dp,
    paddingMedium = 12.dp,
    paddingLarge = 16.dp,
    minTouchTargetSize = 52.dp,
    defaultButtonHeight = 56.dp,
    isScrollableByDefault = true, // Prevent content cut-off on low-resolution screens
)

// Standard mobile phone dimensions
val MediumDimensions = AppDimensions()

// Expanded screens (tablets, large storefront POS terminals)
val ExpandedDimensions = AppDimensions(
    paddingExtraSmall = 4.dp,
    paddingSmall = 8.dp,
    paddingMedium = 24.dp,
    paddingLarge = 32.dp,
    minTouchTargetSize = 48.dp,
    defaultButtonHeight = 52.dp,
    isScrollableByDefault = false,
)

val LargeFormatDimensions = AppDimensions(
    paddingExtraSmall = 4.dp,
    paddingSmall = 8.dp,
    paddingMedium = 24.dp,
    paddingLarge = 32.dp,
    minTouchTargetSize = 48.dp,
    defaultButtonHeight = 52.dp,
    isScrollableByDefault = false,
)

val LocalAppDimensions = staticCompositionLocalOf { MediumDimensions }
