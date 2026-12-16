package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.R.string
import com.kyansoftco.instore.ordering.core.ui.util.KioskScreenPreviews
import kotlinx.coroutines.launch

// -----------------------------------------------------------------------------
// CONSTANTS
// Every size comes from KyanTheme.dimens (so it follows the size tier). These are only
// ratios, alphas and durations the design system has no token for.
// -----------------------------------------------------------------------------

/** The card is at most this share of dimens.maxContentWidth wide. */
private const val CARD_MAX_WIDTH_RATIO = 0.6f
private const val CARD_VERTICAL_PADDING_FACTOR = 1.5f
private const val CARD_ALPHA = 0.4f

/** Outer ring / inner core of the icon, as multiples of dimens.iconSizeExtraLarge. */
private const val HALO_SIZE_FACTOR = 3f
private const val CORE_SIZE_FACTOR = 2f
private const val HALO_FILL_ALPHA = 0.35f
private const val HALO_BORDER_ALPHA = 0.2f
private val HaloBorderWidth = 1.dp

/** The outer ring slowly "breathes" between its size and this scale. */
private const val HALO_PULSE_SCALE = 1.08f
private const val HALO_PULSE_DURATION_MS = 1600

private const val ENTER_FADE_DURATION_MS = 300
private const val ICON_INITIAL_SCALE = 0.7f

/** The retry button is at least this many default button heights wide. */
private const val BUTTON_MIN_WIDTH_FACTOR = 4f

/**
 * Reusable full-area error state: a soft card with an animated icon, a message and ONE retry button.
 *
 * - Centered when it fits, scrolls when the content is taller than the space (e.g. phone landscape).
 * - Fades in, with the icon popping in and its outer ring breathing slowly.
 * - Announced to screen readers when it appears.
 * - Follows the ambient layout direction (wrap it in RtlContent where the screen needs RTL).
 *
 * @param message What went wrong. Shown as the main text, or under [title] when there is one.
 * @param retryText Label of the retry button (pass a localized string).
 * @param onRetryClick Called when the retry button is pressed.
 * @param title Optional bold heading above [message].
 * @param icon Icon in the middle of the halo.
 * @param retryIcon Icon before the retry label; null for a text-only button.
 * @param isRetrying While true the button shows its loading state and ignores clicks.
 */
@Composable
fun KyanErrorState(
    message: String? = null,
    retryText: String? = null,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector = AppIcons.ErrorOutline,
    retryIcon: ImageVector? = AppIcons.Refresh,
    isRetrying: Boolean = false,
    isDisabled: Boolean = false,
    scrollable: Boolean = true,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    val contentAlpha = remember { Animatable(0f) }
    val iconScale = remember { Animatable(ICON_INITIAL_SCALE) }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ENTER_FADE_DURATION_MS),
            )
        }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
    }

    val scrollModifier = if (scrollable) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = contentAlpha.value }
            .then(scrollModifier)
            .padding(dimens.paddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth * CARD_MAX_WIDTH_RATIO)
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
            shape = RoundedCornerShape(dimens.radiusExtraLarge),
            color = colorScheme.surfaceVariant.copy(alpha = CARD_ALPHA),
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = dimens.paddingLarge,
                    vertical = dimens.paddingLarge * CARD_VERTICAL_PADDING_FACTOR,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
            ) {
                ErrorIconHalo(
                    icon = icon,
                    // A lambda, so the animated value is read at draw time, not while composing.
                    scale = { iconScale.value },
                )

                ErrorTexts(
                    title = title,
                    message = message
                        ?: stringResource(string.core_ui_session_orders_error_message),
                )

                Spacer(modifier = Modifier.height(dimens.paddingSmall))

                RetryButton(
                    text = retryText ?: stringResource(string.core_ui_session_retry_button),
                    icon = retryIcon,
                    isRetrying = isRetrying,
                    isDisabled = isDisabled,
                    onClick = onRetryClick,
                )
            }
        }
    }
}

// =============================================================================
// PIECES
// =============================================================================

/** Icon on a solid core, inside a soft outer ring that breathes. */
@Composable
private fun ErrorIconHalo(
    icon: ImageVector,
    scale: () -> Float,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    val haloSize = dimens.iconSizeExtraLarge * HALO_SIZE_FACTOR
    val coreSize = dimens.iconSizeExtraLarge * CORE_SIZE_FACTOR

    val pulse by rememberInfiniteTransition(label = "ErrorHaloPulse").animateFloat(
        initialValue = 1f,
        targetValue = HALO_PULSE_SCALE,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = HALO_PULSE_DURATION_MS,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ErrorHaloPulseScale",
    )

    Box(
        modifier = modifier
            .size(haloSize)
            .graphicsLayer {
                scaleX = scale()
                scaleY = scale()
            },
        contentAlignment = Alignment.Center,
    ) {
        // Outer ring: only this layer breathes, the core stays still.
        Box(
            modifier = Modifier
                .size(haloSize)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .background(
                    color = colorScheme.errorContainer.copy(alpha = HALO_FILL_ALPHA),
                    shape = CircleShape,
                )
                .border(
                    width = HaloBorderWidth,
                    color = colorScheme.error.copy(alpha = HALO_BORDER_ALPHA),
                    shape = CircleShape,
                ),
        )

        Box(
            modifier = Modifier
                .size(coreSize)
                .background(color = colorScheme.errorContainer, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSizeExtraLarge),
                tint = colorScheme.onErrorContainer,
            )
        }
    }
}

/** With a title: bold heading + softer message. Without: the message alone, as the heading. */
@Composable
private fun ErrorTexts(
    title: String?,
    message: String,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RetryButton(
    text: String,
    icon: ImageVector?,
    isRetrying: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    KyanButton(
        onClick = onClick,
        enabled = !isDisabled || isRetrying,
        container = KyanButtonDefaults.navyGradient(),

        loading = isRetrying,
        modifier = modifier.widthIn(min = dimens.defaultButtonHeight * BUTTON_MIN_WIDTH_FACTOR),
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(dimens.iconSizeSmall),
                    )
                }
                Text(text = text)
            }
        },
    )
}

// =============================================================================
// PREVIEWS
// =============================================================================

@KioskScreenPreviews
@Composable
private fun KyanErrorStatePreview() {
    KyanTheme {
        RtlContent {
            KyanErrorState(
                message = "دریافت اطلاعات با خطا مواجه شد",
                retryText = "تلاش مجدد",
                onRetryClick = {},
            )
        }
    }
}

@KioskScreenPreviews
@Composable
private fun KyanErrorStateWithTitleRetryingPreview() {
    KyanTheme {
        RtlContent {
            KyanErrorState(
                title = "اتصال برقرار نشد",
                message = "اینترنت خود را بررسی کنید و دوباره تلاش کنید.",
                retryText = "تلاش مجدد",
                onRetryClick = {},
                isRetrying = true,
            )
        }
    }
}
