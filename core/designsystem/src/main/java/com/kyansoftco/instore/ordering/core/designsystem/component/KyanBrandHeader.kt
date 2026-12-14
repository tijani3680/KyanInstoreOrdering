package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

// =============================================================================
// CONSTANTS
// =============================================================================

private const val SUBTITLE_ALPHA = 0.85f

// Decorative glass orbs drawn behind the brand header
private const val DECORATION_ALPHA = 0.06f
private const val DECORATION_LARGE_RADIUS_FRACTION = 0.45f
private const val DECORATION_SMALL_RADIUS_FRACTION = 0.3f
private const val DECORATION_LARGE_X = 0.9f
private const val DECORATION_LARGE_Y = 0.05f
private const val DECORATION_SMALL_X = 0.05f
private const val DECORATION_SMALL_Y = 0.78f // بالاتر، تا زیر کارت پنهان نشود

// Multipliers applied to the decoration color's alpha
private const val DECORATION_GLOW_STRENGTH = 1.6f
private const val DECORATION_FILL_STRENGTH = 1.8f
private const val DECORATION_RIM_STRENGTH = 5f
private const val DECORATION_RING_STRENGTH = 1.5f
private const val DECORATION_DOT_STRENGTH = 6f

private const val DECORATION_GLOW_SCALE = 1.7f
private const val DECORATION_RING_SCALE = 1.3f
private const val DIAGONAL = 0.7071f
private const val SIN_60 = 0.866f
private const val COS_60 = 0.5f

private val DECORATION_STROKE_WIDTH = 1.dp
private val DECORATION_DOT_RADIUS = 3.dp

// =============================================================================
// COMPONENTS
// =============================================================================

/**
 * Brand header: the primary gradient with soft decorative glass orbs, and a centered content
 * column that is as wide as the form card ([formMaxWidth]) so it stays aligned on large screens.
 *
 * Put the card that should overlap the header right under it with [kyanPullUp], passing the same
 * [cardOverlap]: the header reserves that much extra bottom space for the card.
 *
 * Typical content: a logo or badge, then [KyanBrandHeaderTitle] and [KyanBrandHeaderSubtitle].
 *
 * @param cardOverlap how far the next card is pulled up over this header.
 * @param verticalArrangement spacing between the content's children.
 * @param decorationColor color of the orbs (already faint by default).
 */
@Composable
fun KyanBrandHeader(
    modifier: Modifier = Modifier,
    cardOverlap: Dp = 0.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
    decorationColor: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = DECORATION_ALPHA),
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = KyanTheme.dimens
    // One modifier instance per color: a new lambda on every recomposition would invalidate
    // the drawWithCache cache each time.
    val decoration = remember(decorationColor) { Modifier.kyanBrandDecoration(decorationColor) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(kyanPrimaryGradientBrush())
            .then(decoration),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.formMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingLarge)
                .padding(
                    top = dimens.paddingExtraLarge,
                    bottom = cardOverlap + dimens.paddingLarge,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/**
 * Header title, centered. It is not stretched: a long text scrolls (marquee) instead of wrapping.
 */
@Composable
fun KyanBrandHeaderTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        KyanMarqueeText(
            text = text,
            style = KyanTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

/** Header subtitle, centered, slightly dimmed. */
@Composable
fun KyanBrandHeaderSubtitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        KyanMarqueeText(
            text = text,
            style = KyanTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = SUBTITLE_ALPHA),
        )
    }
}

// =============================================================================
// MODIFIERS
// =============================================================================

/**
 * Lays the element out as if it were [amount] shorter and draws it [amount] higher,
 * so it overlaps the previous sibling (used for the card overlapping [KyanBrandHeader]).
 */
fun Modifier.kyanPullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = amount.roundToPx().coerceIn(0, placeable.height)
    layout(placeable.width, placeable.height - pull) {
        placeable.place(0, -pull)
    }
}

/**
 * Soft glass orbs over a brand gradient; clipped to the element's bounds. Already used by
 * [KyanBrandHeader]; use it directly on any other element that has the brand gradient behind it.
 *
 * @param color the orbs' base color (use a very low alpha of a color that contrasts the gradient).
 */
fun Modifier.kyanBrandDecoration(color: Color): Modifier = this
    .clipToBounds()
    .drawWithCache {
        val base = size.minDimension
        val stroke = Stroke(width = DECORATION_STROKE_WIDTH.toPx())
        val dotRadius = DECORATION_DOT_RADIUS.toPx()
        val dotColor = color.scaleAlpha(DECORATION_DOT_STRENGTH)

        val largeOrb = DecorationOrb(
            color = color,
            center = Offset(size.width * DECORATION_LARGE_X, size.height * DECORATION_LARGE_Y),
            radius = base * DECORATION_LARGE_RADIUS_FRACTION,
            lightDirection = Offset(-DIAGONAL, DIAGONAL),
        )
        val smallOrb = DecorationOrb(
            color = color,
            center = Offset(size.width * DECORATION_SMALL_X, size.height * DECORATION_SMALL_Y),
            radius = base * DECORATION_SMALL_RADIUS_FRACTION,
            lightDirection = Offset(DIAGONAL, -DIAGONAL),
        )

        // نقطه‌های تأکیدی روی حلقه‌ی بیرونی
        val largeDot = largeOrb.center + Offset(-COS_60, SIN_60) * largeOrb.ringRadius
        val smallDot = smallOrb.center + Offset(SIN_60, -COS_60) * smallOrb.ringRadius

        onDrawBehind {
            drawOrb(largeOrb, stroke)
            drawOrb(smallOrb, stroke)
            drawCircle(color = dotColor, radius = dotRadius, center = largeDot)
            drawCircle(color = dotColor, radius = dotRadius, center = smallDot)
        }
    }

// =============================================================================
// PRIVATE PARTS
// =============================================================================

/** Geometry and brushes of one orb, created once per size change. */
private class DecorationOrb(
    color: Color,
    val center: Offset,
    val radius: Float,
    lightDirection: Offset,
) {
    val glowRadius = radius * DECORATION_GLOW_SCALE
    val ringRadius = radius * DECORATION_RING_SCALE
    val ringColor = color.scaleAlpha(DECORATION_RING_STRENGTH)

    private val shadeStart = center - lightDirection * radius
    private val lightEnd = center + lightDirection * radius

    val glow = Brush.radialGradient(
        colors = listOf(color.scaleAlpha(DECORATION_GLOW_STRENGTH), color.scaleAlpha(0f)),
        center = center,
        radius = glowRadius,
    )
    val fill = Brush.linearGradient(
        colors = listOf(color.scaleAlpha(0f), color.scaleAlpha(DECORATION_FILL_STRENGTH)),
        start = shadeStart,
        end = lightEnd,
    )
    val rim = Brush.linearGradient(
        colors = listOf(color.scaleAlpha(0f), color.scaleAlpha(DECORATION_RIM_STRENGTH)),
        start = shadeStart,
        end = lightEnd,
    )
}

private fun DrawScope.drawOrb(orb: DecorationOrb, stroke: Stroke) {
    drawCircle(brush = orb.glow, radius = orb.glowRadius, center = orb.center)
    drawCircle(brush = orb.fill, radius = orb.radius, center = orb.center)
    drawCircle(brush = orb.rim, radius = orb.radius, center = orb.center, style = stroke)
    drawCircle(color = orb.ringColor, radius = orb.ringRadius, center = orb.center, style = stroke)
}

private fun Color.scaleAlpha(factor: Float): Color =
    copy(alpha = (alpha * factor).coerceAtMost(1f))

// =============================================================================
// PREVIEWS
// =============================================================================

/** هدر با یک نشان، تیتر و زیرعنوان، و کارتی که روی هدر می‌افتد. */
@ThemePreviews
@Composable
private fun KyanBrandHeaderPreview() {
    KyanTheme {
        val dimens = KyanTheme.dimens
        val colorScheme = MaterialTheme.colorScheme
        val cardOverlap = dimens.paddingExtraLarge

        Column(
            modifier = Modifier.background(colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KyanBrandHeader(cardOverlap = cardOverlap) {
                Box(
                    modifier = Modifier
                        .size(dimens.iconTileSize)
                        .background(colorScheme.secondary, CircleShape),
                )
                KyanBrandHeaderTitle(text = "ثبت سفارش با موفقیت انجام شد")
                KyanBrandHeaderSubtitle(text = "سفارش شما در سیستم ثبت شد")
            }

            Box(
                modifier = Modifier
                    .kyanPullUp(cardOverlap)
                    .widthIn(max = dimens.maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.paddingMedium)
                    .height(dimens.defaultButtonHeight * 2)
                    .background(colorScheme.surface, RoundedCornerShape(dimens.radiusExtraLarge)),
            )
        }
    }
}
