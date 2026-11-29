package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/**
 * Custom Wave Loading Indicator
 */
@Composable
fun KyanDotsLoadingIndicator(
    modifier: Modifier = Modifier,
    dotSize: Dp = KioskLoadingDefaults.dotSize(),
    dotColor: Color = KioskLoadingDefaults.dotColor(),
    travelDistance: Dp = KioskLoadingDefaults.travelDistance(),
    spacing: Dp = KioskLoadingDefaults.spacing(),
) {
    val density = LocalDensity.current

    // Convert travel distance to pixels safely based on screen density
    val travelDistancePx = remember(travelDistance, density) {
        with(density) { travelDistance.toPx() }
    }

    val dots = remember {
        listOf(
            Animatable(0f),
            Animatable(0f),
            Animatable(0f),
        )
    }

    dots.forEachIndexed { index, animatable ->
        LaunchedEffect(animatable) {
            delay((index * 150L).milliseconds)
            animatable.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            )
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        dots.forEach { animatable ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .offset {
                        IntOffset(
                            x = 0,
                            y = (-travelDistancePx * animatable.value).roundToInt(),
                        )
                    }
                    .background(
                        color = dotColor.copy(alpha = 0.3f + (animatable.value * 0.7f)),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

// =============================================================================
// 2. KIOSK OVERLAY LOADING
// =============================================================================

/**
 * Floating loading container suitable for dialogs and content overlays.
 */
@Composable
fun KyanDotsLoadingOverlay(
    modifier: Modifier = Modifier,
    containerSize: Dp = KioskLoadingDefaults.overlayContainerSize(),
) {
    Surface(
        shape = CircleShape,
        shadowElevation = KyanTheme.dimens.cardElevation,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        modifier = modifier.size(containerSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            KyanDotsLoadingIndicator()
        }
    }
}

// =============================================================================
// 3. DEFAULTS & CONFIGURATIONS
// =============================================================================

object KioskLoadingDefaults {

    @Composable
    fun dotSize(): Dp = KyanTheme.dimens.paddingMedium * 0.75f // Scales dynamically with screen tier

    @Composable
    fun travelDistance(): Dp = KyanTheme.dimens.paddingSmall * 1.25f

    @Composable
    fun spacing(): Dp = KyanTheme.dimens.paddingSmall

    @Composable
    fun overlayContainerSize(): Dp = KyanTheme.dimens.overlayLoadingContainerSize * 1.2f

    @Composable
    fun dotColor(): Color = MaterialTheme.colorScheme.primary
}

// =============================================================================
// 4. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanDotsLoadingIndicatorPreview() {
    KyanTheme {
        Surface {
            Box(
                modifier = Modifier.padding(KyanTheme.dimens.paddingLarge),
                contentAlignment = Alignment.Center,
            ) {
                KyanDotsLoadingIndicator()
            }
        }
    }
}

@ThemePreviews
@Composable
private fun KyanDotsLoadingOverlayPreview() {
    KyanTheme {
        Surface {
            Box(
                modifier = Modifier.padding(KyanTheme.dimens.paddingLarge),
                contentAlignment = Alignment.Center,
            ) {
                KyanDotsLoadingOverlay()
            }
        }
    }
}
