package com.kyansoftco.instore.ordering.core.designsystem.modifier

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tint alpha applied on top of the blurred content while waiting for payment. */
private const val PAYMENT_WAIT_OVERLAY_ALPHA = 0.3f

/** Blur radius applied to the checkout content while a payment is in progress. */
private val PAYMENT_WAIT_BLUR_RADIUS: Dp = 14.dp

/**
 * Applies a blur effect along with a semi-transparent color overlay based on [enabled] flag.
 * Used when a modal dialog or payment wait overlay is active.
 */
@Composable
fun Modifier.kyanBlurOverlay(
    enabled: Boolean,
    blurRadius: Dp = PAYMENT_WAIT_BLUR_RADIUS,
    overlayColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = PAYMENT_WAIT_OVERLAY_ALPHA),
): Modifier = if (enabled) {
    this
        .blur(blurRadius)
        .drawWithContent {
            drawContent()
            drawRect(color = overlayColor)
        }
} else {
    this
}
