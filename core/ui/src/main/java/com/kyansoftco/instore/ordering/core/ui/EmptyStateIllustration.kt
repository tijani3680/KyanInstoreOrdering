package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

// ---- حرکت شناور ----
private const val FLOAT_DURATION_MILLIS = 2400
private const val FLOAT_AMPLITUDE_FRACTION = 0.03f

// ---- هندسه (همه نسبت به کوچک‌ترین بُعد بوم؛ پس روی هر اندازه‌ای مقیاس می‌گیرد) ----
private const val BLOB_RADIUS = 0.5f
private const val RING_RADIUS = 0.4f
private const val RING_STROKE = 0.008f
private const val RING_DASH = 0.03f
private const val RING_GAP = 0.025f

private const val SHEET_WIDTH = 0.4f
private const val SHEET_HEIGHT = 0.52f
private const val SHEET_CORNER = 0.05f
private const val SHEET_TILT_DEGREES = -8f
private const val SHEET_BORDER = 0.012f
private const val SHEET_SHADOW_OFFSET = 0.02f
private const val SHEET_SHADOW_ALPHA = 0.10f

private const val CLIP_WIDTH = 0.16f
private const val CLIP_HEIGHT = 0.06f

private const val ROW_COUNT = 4
private const val ROW_FIRST_Y = 0.12f
private const val ROW_STEP = 0.095f
private const val ROW_BULLET_X = 0.07f
private const val ROW_BULLET_RADIUS = 0.02f
private const val ROW_LINE_X = 0.12f
private const val ROW_LINE_WIDTH = 0.2f
private const val ROW_LINE_SHRINK = 0.04f
private const val ROW_LINE_HEIGHT = 0.028f
private const val ROW_HIGHLIGHT_ALPHA = 0.6f

private const val BADGE_OFFSET = 0.2f
private const val BADGE_RADIUS = 0.11f
private const val BADGE_RING = 0.015f
private const val BADGE_PLUS_HALF = 0.045f
private const val BADGE_PLUS_STROKE = 0.025f

// روشن‌کردن رنگ تأکید برای شروع گرادیان نشان «+»
private const val ACCENT_LIGHTEN_FRACTION = 0.3f

private const val BLOB_ALPHA = 0.9f
private const val SPARKLE_ALPHA = 0.8f
private const val DOT_ALPHA = 0.5f

/** یک عنصر تزئینی (جرقه یا نقطه) با موقعیت و اندازه‌ی نسبی؛ [isAccent] رنگ تأکید یا رنگ اطلاعات را انتخاب می‌کند. */
private class Decoration(
    val dx: Float,
    val dy: Float,
    val radius: Float,
    val isAccent: Boolean,
)

private val Sparkles = listOf(
    Decoration(dx = -0.30f, dy = -0.28f, radius = 0.05f, isAccent = true),
    Decoration(dx = 0.32f, dy = -0.20f, radius = 0.035f, isAccent = false),
    Decoration(dx = -0.34f, dy = 0.12f, radius = 0.03f, isAccent = false),
)

private val Dots = listOf(
    Decoration(dx = 0.12f, dy = -0.36f, radius = 0.012f, isAccent = true),
    Decoration(dx = -0.18f, dy = 0.36f, radius = 0.010f, isAccent = false),
)

/**
 * ایلاستریشن برداری «حالت خالی» (لیست خالی، بدون نتیجه و ...): برگه‌ی کج با نشان «+»، هاله‌ی نرم،
 * حلقه‌ی خط‌چین، جرقه‌ها و حرکت شناور ملایم. همه‌چیز با Canvas کشیده می‌شود و رنگ‌ها از [MaterialTheme] می‌آیند.
 *
 * اندازه را با [modifier] بدهید (معمولاً `Modifier.size(...)` یا `Modifier.aspectRatio(1f)`)؛
 * ایلاستریشن همیشه در مربعِ کوچک‌ترین بُعد بوم کشیده می‌شود.
 *
 * @param animated اگر false باشد، حرکت شناور خاموش است (مثلاً برای اسکرین‌شات‌تست یا صرفه‌جویی باتری).
 * @param contentDescription اگر null باشد، تصویر تزئینی است و TalkBack آن را نادیده می‌گیرد.
 * @param accentColor رنگ برند (برگه‌ی هایلایت، نشان «+» و جرقه‌ها)؛ پیش‌فرض `secondary`.
 * @param infoColor رنگ ثانویه‌ی تزئینات؛ پیش‌فرض `tertiary`.
 */
@Composable
fun EmptyStateIllustration(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    contentDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    infoColor: Color = MaterialTheme.colorScheme.tertiary,
) {
    val colorScheme = MaterialTheme.colorScheme

    // مقدار شناور (-۱..۱)؛ فقط در فاز draw خوانده می‌شود، پس recomposition ندارد
    val floatProgress: State<Float> = if (animated) {
        rememberInfiniteTransition(label = "EmptyStateFloat").animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = FLOAT_DURATION_MILLIS, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "EmptyStateFloatValue",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val blobColor = colorScheme.primaryContainer
    val ringColor = colorScheme.outline
    val sheetColor = colorScheme.surface
    val lineColor = colorScheme.outlineVariant
    val clipColor = colorScheme.primary
    val onAccentColor = colorScheme.onSecondary
    val accentLightColor = lerp(accentColor, Color.White, ACCENT_LIGHTEN_FRACTION)

    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(semanticsModifier)) {
        val unit = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)

        // ═════════ ۱) هاله‌ی نرم پشت تصویر ═════════
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(blobColor.copy(alpha = BLOB_ALPHA), Color.Transparent),
                center = center,
                radius = unit * BLOB_RADIUS,
            ),
            radius = unit * BLOB_RADIUS,
            center = center,
        )

        // ═════════ ۲) حلقه‌ی خط‌چین دور تصویر ═════════
        drawCircle(
            color = ringColor,
            radius = unit * RING_RADIUS,
            center = center,
            style = Stroke(
                width = unit * RING_STROKE,
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(unit * RING_DASH, unit * RING_GAP),
                ),
            ),
        )

        // ═════════ ۳) برگه + نشان (با حرکت شناور) ═════════
        translate(top = floatProgress.value * unit * FLOAT_AMPLITUDE_FRACTION) {
            // ── برگه‌ی سفارش (کمی کج)
            rotate(degrees = SHEET_TILT_DEGREES, pivot = center) {
                val sheetSize = Size(unit * SHEET_WIDTH, unit * SHEET_HEIGHT)
                val sheetTopLeft = Offset(
                    center.x - sheetSize.width / 2f,
                    center.y - sheetSize.height / 2f,
                )
                val sheetCorner = CornerRadius(unit * SHEET_CORNER)

                // سایه‌ی برگه
                drawRoundRect(
                    color = clipColor.copy(alpha = SHEET_SHADOW_ALPHA),
                    topLeft = sheetTopLeft + Offset(0f, unit * SHEET_SHADOW_OFFSET),
                    size = sheetSize,
                    cornerRadius = sheetCorner,
                )
                // بدنه و حاشیه
                drawRoundRect(
                    color = sheetColor,
                    topLeft = sheetTopLeft,
                    size = sheetSize,
                    cornerRadius = sheetCorner,
                )
                drawRoundRect(
                    color = ringColor,
                    topLeft = sheetTopLeft,
                    size = sheetSize,
                    cornerRadius = sheetCorner,
                    style = Stroke(width = unit * SHEET_BORDER),
                )
                // گیره‌ی بالای برگه
                val clipSize = Size(unit * CLIP_WIDTH, unit * CLIP_HEIGHT)
                drawRoundRect(
                    color = clipColor,
                    topLeft = Offset(
                        center.x - clipSize.width / 2f,
                        sheetTopLeft.y - clipSize.height / 2f,
                    ),
                    size = clipSize,
                    cornerRadius = CornerRadius(unit * CLIP_HEIGHT / 2f),
                )
                // ردیف‌های خالی (ردیف اول با رنگ برند)
                repeat(ROW_COUNT) { index ->
                    val isHighlight = index == 0
                    val rowY = sheetTopLeft.y + unit * (ROW_FIRST_Y + ROW_STEP * index)
                    drawCircle(
                        color = if (isHighlight) accentColor else lineColor,
                        radius = unit * ROW_BULLET_RADIUS,
                        center = Offset(sheetTopLeft.x + unit * ROW_BULLET_X, rowY),
                    )
                    drawRoundRect(
                        color = if (isHighlight) {
                            accentColor.copy(alpha = ROW_HIGHLIGHT_ALPHA)
                        } else {
                            lineColor
                        },
                        topLeft = Offset(
                            sheetTopLeft.x + unit * ROW_LINE_X,
                            rowY - unit * ROW_LINE_HEIGHT / 2f,
                        ),
                        size = Size(
                            width = unit * (ROW_LINE_WIDTH - ROW_LINE_SHRINK * index),
                            height = unit * ROW_LINE_HEIGHT,
                        ),
                        cornerRadius = CornerRadius(unit * ROW_LINE_HEIGHT / 2f),
                    )
                }
            }

            // ── نشان «+» گوشه‌ی پایین
            val badgeCenter = Offset(center.x + unit * BADGE_OFFSET, center.y + unit * BADGE_OFFSET)
            val badgeRadius = unit * BADGE_RADIUS
            drawCircle(
                color = sheetColor,
                radius = badgeRadius + unit * BADGE_RING,
                center = badgeCenter,
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(accentLightColor, accentColor),
                    start = badgeCenter - Offset(badgeRadius, badgeRadius),
                    end = badgeCenter + Offset(badgeRadius, badgeRadius),
                ),
                radius = badgeRadius,
                center = badgeCenter,
            )
            val plusHalf = unit * BADGE_PLUS_HALF
            val plusStroke = unit * BADGE_PLUS_STROKE
            drawLine(
                color = onAccentColor,
                start = badgeCenter - Offset(plusHalf, 0f),
                end = badgeCenter + Offset(plusHalf, 0f),
                strokeWidth = plusStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = onAccentColor,
                start = badgeCenter - Offset(0f, plusHalf),
                end = badgeCenter + Offset(0f, plusHalf),
                strokeWidth = plusStroke,
                cap = StrokeCap.Round,
            )
        }

        // ═════════ ۴) جرقه‌ها و نقطه‌های تزئینی (ثابت) ═════════
        Sparkles.forEach { sparkle ->
            drawSparkle(
                center = Offset(center.x + unit * sparkle.dx, center.y + unit * sparkle.dy),
                radius = unit * sparkle.radius,
                color = (if (sparkle.isAccent) accentColor else infoColor).copy(alpha = SPARKLE_ALPHA),
            )
        }
        Dots.forEach { dot ->
            drawCircle(
                color = (if (dot.isAccent) accentColor else infoColor).copy(alpha = DOT_ALPHA),
                radius = unit * dot.radius,
                center = Offset(center.x + unit * dot.dx, center.y + unit * dot.dy),
            )
        }
    }
}

/** ستاره‌ی چهارپر با لبه‌های مقعر. */
private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

// =============================================================================
// PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun EmptyStateIllustrationPreview() {
    KyanTheme {
        EmptyStateIllustration(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(KyanTheme.dimens.paddingLarge)
                .size(KyanTheme.dimens.iconSizeExtraLarge * 5)
                .aspectRatio(1f),
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyStateIllustrationStaticAndSizesPreview() {
    KyanTheme {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(KyanTheme.dimens.paddingLarge),
            horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
        ) {
            // استاتیک در دو اندازه‌ی مختلف + رنگ تأکید سفارشی
            EmptyStateIllustration(
                animated = false,
                modifier = Modifier.size(KyanTheme.dimens.iconSizeExtraLarge * 2),
            )
            EmptyStateIllustration(
                animated = false,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(KyanTheme.dimens.iconSizeExtraLarge * 3),
            )
        }
    }
}
