package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import java.math.BigDecimal
import java.text.NumberFormat

private const val MAX_FRACTION_DIGITS = 3
private const val TWO_DIGIT_SAMPLE = 99

private const val DISABLED_BRUSH_ALPHA = 0.20f
private const val DISABLED_CONTENT_ALPHA = 0.38f

// Rounded track behind the three controls.
private const val TRACK_ALPHA = 0.55f
private const val TRACK_BORDER_ALPHA = 0.60f

// Tonal containers of the decrease / delete button.
private const val MINUS_CONTAINER_ALPHA = 0.12f
private const val DELETE_CONTAINER_ALPHA = 0.12f

// Press feedback.
private const val PRESSED_SCALE = 0.90f

// Responsiveness: below this width the selector shrinks its buttons, padding and type.
private val CompactMaxWidth = 128.dp
private const val COMPACT_BUTTON_RATIO = 0.82f

/**
 * Quantity stepper: a rounded track holding "+" / count / "−" (turns into a red trash button at
 * quantity <= 1).
 *
 * Responsive by design:
 * - The count slot reserves the width of a two-digit number, so 9 -> 10 never shifts the layout.
 * - When the available width is below [CompactMaxWidth] the buttons, padding and text shrink.
 * - Under extreme width or font scale, the count slot is the one that gives way (clipped),
 *   never the buttons.
 * - Layout direction and locale digits (e.g. Persian) are respected automatically.
 */
@Composable
fun KyanQuantitySelector(
    quantity: BigDecimal,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
    isIncreaseEnabled: Boolean = true,
    increaseTestTag: String? = null,
    decreaseTestTag: String? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier) {
        val isCompact = maxWidth < CompactMaxWidth
        val buttonSize = if (isCompact) {
            dimens.minTouchTargetSize * COMPACT_BUTTON_RATIO
        } else {
            dimens.minTouchTargetSize
        }
        val iconSize = if (isCompact) dimens.iconSizeExtraSmall else dimens.iconSizeSmall
        val trackPadding = if (isCompact) dimens.paddingExtraSmall / 2 else dimens.paddingExtraSmall

        // Concentric with the buttons: outer radius = button radius + track padding, so the
        // corners never clip the buttons and the gap stays even.
        val trackShape = RoundedCornerShape(dimens.radiusMedium + trackPadding)

        // ---- colors --------------------------------------------------------------------------
        val navyContainer = KyanButtonDefaults.navyGradient()
        val increaseBrush: Brush =
            remember(isIncreaseEnabled, navyContainer, colorScheme.outline) {
                if (isIncreaseEnabled) {
                    navyContainer.toBrush()
                } else {
                    SolidColor(colorScheme.outline.copy(alpha = DISABLED_BRUSH_ALPHA))
                }
            }
        val increaseIconColor =
            remember(isIncreaseEnabled, navyContainer.contentColor, colorScheme.onSurface) {
                if (isIncreaseEnabled) {
                    navyContainer.contentColor
                } else {
                    colorScheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
                }
            }

        val isDeleteState = quantity <= BigDecimal.ONE
        val decreaseContainerColor by animateColorAsState(
            targetValue = if (isDeleteState) {
                colorScheme.error.copy(alpha = DELETE_CONTAINER_ALPHA)
            } else {
                colorScheme.primary.copy(alpha = MINUS_CONTAINER_ALPHA)
            },
            label = "DecreaseContainer",
        )
        val decreaseIconColor by animateColorAsState(
            targetValue = if (isDeleteState) colorScheme.error else colorScheme.primary,
            label = "DecreaseIcon",
        )

        // ---- count text ----------------------------------------------------------------------
        val numberFormat = remember(locale) {
            NumberFormat.getNumberInstance(locale).apply {
                isGroupingUsed = false
                maximumFractionDigits = MAX_FRACTION_DIGITS
            }
        }
        val formattedCount = remember(quantity, numberFormat) { numberFormat.format(quantity) }

        val countTextStyle: TextStyle =
            (if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
                .copy(fontWeight = FontWeight.Bold)

        val reservedCountWidth: Dp =
            remember(numberFormat, countTextStyle, density, dimens.paddingExtraSmall) {
                val measuredPx = textMeasurer.measure(
                    text = numberFormat.format(TWO_DIGIT_SAMPLE),
                    style = countTextStyle,
                    maxLines = 1,
                    softWrap = false,
                ).size.width
                with(density) { measuredPx.toDp() } + dimens.paddingExtraSmall
            }

        // ---- layout --------------------------------------------------------------------------
        Row(
            modifier = Modifier
                .clip(trackShape)
                .background(colorScheme.surfaceVariant.copy(alpha = TRACK_ALPHA), trackShape)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.outlineVariant.copy(alpha = TRACK_BORDER_ALPHA),
                    shape = trackShape,
                )
                .padding(trackPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 0.dp else dimens.paddingExtraSmall),
        ) {
            // 1. Increase
            QuantityButton(
                onClick = onIncrease,
                size = buttonSize,
                background = increaseBrush,
                enabled = isIncreaseEnabled,
                testTag = increaseTestTag,
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    tint = increaseIconColor,
                    modifier = Modifier.size(iconSize),
                )
            }

            // 2. Count: reserved width for two digits; this slot yields first when space runs out.
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(min = reservedCountWidth)
                    .padding(horizontal = dimens.paddingExtraSmall / 2),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = formattedCount,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn()) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut())
                    },
                    label = "QuantityCount",
                ) { text ->
                    Text(
                        text = text,
                        style = countTextStyle,
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                    )
                }
            }

            // 3. Decrease / delete
            QuantityButton(
                onClick = onDecrease,
                size = buttonSize,
                background = SolidColor(decreaseContainerColor),
                testTag = decreaseTestTag,
            ) {
                AnimatedContent(
                    targetState = isDeleteState,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.6f)) togetherWith
                            (fadeOut() + scaleOut(targetScale = 0.6f))
                    },
                    label = "DecreaseOrDeleteIcon",
                ) { isDelete ->
                    Icon(
                        imageVector = if (isDelete) AppIcons.DeleteOutline else AppIcons.Remove,
                        contentDescription = null,
                        tint = decreaseIconColor,
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        }
    }
}

/** Rounded-square button with a springy press-scale. */
@Composable
private fun QuantityButton(
    onClick: () -> Unit,
    size: Dp,
    background: Brush,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null,
    content: @Composable () -> Unit,
) {
    val dimens = LocalAppDimensions.current
    val buttonShape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) PRESSED_SCALE else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "QuantityButtonScale",
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = size, minHeight = size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(buttonShape)
            .background(brush = background, shape = buttonShape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@ThemePreviews
@Composable
private fun KyanQuantitySelectorPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
                horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
            ) {
                KyanQuantitySelector(quantity = BigDecimal.ONE, onIncrease = {}, onDecrease = {})
                KyanQuantitySelector(quantity = BigDecimal(12), onIncrease = {}, onDecrease = {})
                KyanQuantitySelector(quantity = BigDecimal("2.5"), onIncrease = {}, onDecrease = {})
                KyanQuantitySelector(
                    quantity = BigDecimal(5),
                    isIncreaseEnabled = false,
                    onIncrease = {},
                    onDecrease = {},
                )
            }
        }
    }
}

/** عرض کم: دکمه‌ها و فاصله‌ها فشرده می‌شوند و عدد اولین جزئی است که جا می‌دهد. */
@ThemePreviews
@Composable
private fun KyanQuantitySelectorCompactPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
                horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
            ) {
                KyanQuantitySelector(
                    modifier = Modifier.widthIn(max = 110.dp),
                    quantity = BigDecimal(12),
                    onIncrease = {},
                    onDecrease = {},
                )
                KyanQuantitySelector(
                    modifier = Modifier.widthIn(max = 90.dp),
                    quantity = BigDecimal(1),
                    onIncrease = {},
                    onDecrease = {},
                )
            }
        }
    }
}
