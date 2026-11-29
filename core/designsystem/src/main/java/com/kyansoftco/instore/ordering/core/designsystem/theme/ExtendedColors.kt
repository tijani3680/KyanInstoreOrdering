package com.kyansoftco.instore.ordering.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic colors that don't map to a default Material3 color scheme role
 * (e.g. success/progress green), following the same pattern as GradientColors
 * and TintTheme.
 */
@Immutable
data class ExtendedColors(
    val cardWarm: Color = SurfaceCardCustomWarm,
    val cardLight: Color = SurfaceCardLight,
    val shadowColor: Color = ShadowCardNavy,
    val progressIndicator: Color = Color.Unspecified,
    val success: Color = Color.Unspecified,
    val warning: Color = Color.Unspecified,
    val white: Color = Color.Unspecified,
    val disableRadioButton: Color = Color.Unspecified,
    val paymentCardBackground: Color = Color.Unspecified,
    val messageSuccess: MessageTypeColors = MessageTypeColors(),
    val messageError: MessageTypeColors = MessageTypeColors(),
    val messageWarning: MessageTypeColors = MessageTypeColors(),
    val messageInfo: MessageTypeColors = MessageTypeColors(),
)

@Immutable
data class MessageTypeColors(
    val container: Color = Color.Unspecified,
    val onContainer: Color = Color.Unspecified,
    val accent: Color = Color.Unspecified,
)

internal val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }
