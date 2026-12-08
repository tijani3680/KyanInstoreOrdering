package com.kyansoftco.instore.ordering.core.designsystem.component


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

private const val DEFAULT_BORDER_ALPHA = 0.6f

/**
 * Position of a block inside a "segmented card": blocks laid out one under the other (typically
 * separate LazyColumn items, so the list stays lazy) that together look like ONE rounded card.
 */
enum class KyanCardSegment {
    /** A standalone card: rounded on all four corners. */
    Single,

    /** First block: rounded top corners, open at the bottom. */
    Top,

    /** Inner block: square, only the side borders. */
    Middle,

    /** Last block: rounded bottom corners, open at the top. */
    Bottom;

    internal val roundsTop: Boolean get() = this == Single || this == Top
    internal val roundsBottom: Boolean get() = this == Single || this == Bottom
}

/**
 * Draws a block as a part of a segmented card: clips to the segment's shape, fills it with
 * [containerColor] and strokes the border only where the card has an outer edge, so adjacent
 * segments (laid out with NO spacing between them) join seamlessly.
 *
 * The border is drawn above the content and inside the bounds, so it is never clipped.
 * Corners are symmetric, so the result is identical in LTR and RTL.
 */
@Composable
fun Modifier.kyanCardSegment(
    segment: KyanCardSegment,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = DEFAULT_BORDER_ALPHA),
    borderWidth: Dp = KyanTheme.dimens.borderWidth,
    cornerRadius: Dp = KyanTheme.dimens.radiusLarge,
): Modifier {
    val shape = remember(segment, cornerRadius) { segmentShape(segment, cornerRadius) }

    return this
        .clip(shape)
        .background(containerColor)
        .drawWithCache {
            val strokePx = borderWidth.toPx()
            val path = segmentBorderPath(
                segment = segment,
                size = size,
                radiusPx = cornerRadius.toPx(),
                strokePx = strokePx,
            )
            val stroke = Stroke(width = strokePx)

            onDrawWithContent {
                drawContent()
                drawPath(path = path, color = borderColor, style = stroke)
            }
        }
}

private fun segmentShape(segment: KyanCardSegment, radius: Dp): RoundedCornerShape {
    val top = if (segment.roundsTop) radius else 0.dp
    val bottom = if (segment.roundsBottom) radius else 0.dp
    return RoundedCornerShape(
        topStart = top,
        topEnd = top,
        bottomEnd = bottom,
        bottomStart = bottom,
    )
}

/**
 * Open border path, inset by half the stroke so it stays inside the bounds:
 * left edge (bottom to top), the top arc + line when rounded, right edge (top to bottom), and the
 * bottom arc + line when rounded. Non-rounded ends run to the block's edge so neighbors connect.
 */
private fun segmentBorderPath(
    segment: KyanCardSegment,
    size: Size,
    radiusPx: Float,
    strokePx: Float,
): Path {
    val half = strokePx / 2f
    val right = size.width - half
    val bottom = size.height - half
    val r = (radiusPx - half).coerceAtLeast(0f)
    val d = r * 2f
    val roundTop = segment.roundsTop
    val roundBottom = segment.roundsBottom

    return Path().apply {
        // Left edge, bottom to top.
        moveTo(half, if (roundBottom) bottom - r else size.height)
        lineTo(half, if (roundTop) half + r else 0f)

        if (roundTop) {
            arcTo(Rect(half, half, half + d, half + d), 180f, 90f, false)
            lineTo(right - r, half)
            arcTo(Rect(right - d, half, right, half + d), 270f, 90f, false)
        } else {
            moveTo(right, 0f)
        }

        // Right edge, top to bottom.
        lineTo(right, if (roundBottom) bottom - r else size.height)

        if (roundBottom) {
            arcTo(Rect(right - d, bottom - d, right, bottom), 0f, 90f, false)
            lineTo(half + r, bottom)
            arcTo(Rect(half, bottom - d, half + d, bottom), 90f, 90f, false)
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun PreviewBlock(text: String, segment: KyanCardSegment) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .kyanCardSegment(segment)
            .padding(KyanTheme.dimens.paddingMedium),
    )
}

/** یک کارت از چهار بخش (بالا، دو وسط، پایین) و یک کارت تکی. */
@ThemePreviews
@Composable
private fun KyanCardSegmentPreview() {
    KyanTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(KyanTheme.dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
        ) {
            Column {
                PreviewBlock(text = "Top", segment = KyanCardSegment.Top)
                PreviewBlock(text = "Middle", segment = KyanCardSegment.Middle)
                PreviewBlock(text = "Middle", segment = KyanCardSegment.Middle)
                PreviewBlock(text = "Bottom", segment = KyanCardSegment.Bottom)
            }
            PreviewBlock(text = "Single", segment = KyanCardSegment.Single)
        }
    }
}