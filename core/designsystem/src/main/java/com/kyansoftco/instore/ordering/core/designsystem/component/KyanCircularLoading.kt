package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * A responsive, custom-styled circular progress indicator with pulsing animation.
 */
@Composable
fun KyanCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = KioskCircularProgressDefaults.size(),
    strokeWidth: Dp = KioskCircularProgressDefaults.strokeWidth(),
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = color.copy(alpha = 0.2f),
    enablePulse: Boolean = true,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    val animatedModifier = if (enablePulse) modifier.scale(scale) else modifier

    CircularProgressIndicator(
        modifier = animatedModifier.size(size),
        color = color,
        strokeWidth = strokeWidth,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
    )
}

/**
 * A full-screen or container loading overlay with optional blur, card background, and message text.
 */
@Composable
fun KyanLoadingOverlay(
    modifier: Modifier = Modifier,
    message: String? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    showCardBackground: Boolean = true,
    content: @Composable (() -> Unit)? = null,
) {
    val dimens = KyanTheme.dimens

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        val cardModifier = if (showCardBackground) {
            Modifier
                .clip(RoundedCornerShape(dimens.radiusMedium))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                .padding(vertical = dimens.paddingLarge, horizontal = dimens.paddingLarge)
        } else {
            Modifier
        }

        Column(
            modifier = cardModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KyanCircularProgressIndicator(
                size = KioskCircularProgressDefaults.overlayIndicatorSize(),
                strokeWidth = KioskCircularProgressDefaults.overlayStrokeWidth(),
            )

            if (!message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(dimens.paddingMedium))

                Text(
                    text = message,
                    style = KyanTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                )
            }

            content?.invoke()
        }
    }
}

// =============================================================================
// DEFAULTS & CONFIGURATIONS
// =============================================================================

object KioskCircularProgressDefaults {

    @Composable
    fun size(): Dp = KyanTheme.dimens.progressIndicatorSize

    @Composable
    fun strokeWidth(): Dp = KyanTheme.dimens.progressIndicatorStrokeWidth

    @Composable
    fun overlayIndicatorSize(): Dp = KyanTheme.dimens.progressOverlayIndicatorSize

    @Composable
    fun overlayStrokeWidth(): Dp = KyanTheme.dimens.progressOverlayStrokeWidth
}

// =============================================================================
// PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanCircularProgressIndicatorPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            KyanCircularProgressIndicator()
        }
    }
}

@ThemePreviews
@Composable
private fun KyanLoadingOverlayPreview() {
    KyanTheme {
        KyanLoadingOverlay(
            message = "در حال دریافت اطلاعات...",
        )
    }
}
