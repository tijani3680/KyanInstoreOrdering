package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.theme.BrandPrimaryLight
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews

// نسبت‌ها نسبت به شعاع آواتار / دایره‌ی داخلی
private const val AVATAR_GAP_RADIUS_FRACTION = 0.9f
private const val AVATAR_INNER_RADIUS_FRACTION = 0.82f
private const val AVATAR_HEAD_OFFSET_FRACTION = 0.2f
private const val AVATAR_HEAD_RADIUS_FRACTION = 0.34f
private const val AVATAR_SHOULDER_TOP_FRACTION = 0.28f
private const val AVATAR_SHOULDER_WIDTH_FRACTION = 1.45f
private const val AVATAR_SHOULDER_HEIGHT_FRACTION = 1.3f

/** آواتار دایره‌ای با حلقه‌ی گرادیانی و نشان کاربر؛ همه‌ی رنگ‌ها از تم می‌آیند. */
@Composable
fun VectorUserAvatar(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val ringColors = listOf(
        colorScheme.secondary,
        BrandPrimaryLight,
        colorScheme.tertiary,
        colorScheme.secondary,
    )
    val surfaceColor = colorScheme.surface
    val backgroundColors = listOf(colorScheme.surface, colorScheme.primaryContainer)
    val figureColors = listOf(colorScheme.tertiary, colorScheme.primary)

    Spacer(
        modifier = modifier.drawWithCache {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            val innerRadius = radius * AVATAR_INNER_RADIUS_FRACTION

            val ringBrush = Brush.sweepGradient(
                colors = ringColors,
                center = center,
            )
            val backgroundBrush = Brush.verticalGradient(
                colors = backgroundColors,
                startY = center.y - innerRadius,
                endY = center.y + innerRadius,
            )
            val figureBrush = Brush.verticalGradient(
                colors = figureColors,
                startY = center.y - innerRadius / 2f,
                endY = center.y + innerRadius,
            )
            val innerCircle = Path().apply { addOval(Rect(center, innerRadius)) }

            val headCenter = Offset(center.x, center.y - innerRadius * AVATAR_HEAD_OFFSET_FRACTION)
            val shoulderWidth = innerRadius * AVATAR_SHOULDER_WIDTH_FRACTION
            val shoulderTopLeft = Offset(
                x = center.x - shoulderWidth / 2f,
                y = center.y + innerRadius * AVATAR_SHOULDER_TOP_FRACTION,
            )
            val shoulderSize = Size(shoulderWidth, innerRadius * AVATAR_SHOULDER_HEIGHT_FRACTION)

            onDrawBehind {
                drawCircle(brush = ringBrush, radius = radius, center = center)
                drawCircle(
                    color = surfaceColor,
                    radius = radius * AVATAR_GAP_RADIUS_FRACTION,
                    center = center,
                )
                drawCircle(brush = backgroundBrush, radius = innerRadius, center = center)
                clipPath(innerCircle) {
                    drawCircle(
                        brush = figureBrush,
                        radius = innerRadius * AVATAR_HEAD_RADIUS_FRACTION,
                        center = headCenter,
                    )
                    drawOval(brush = figureBrush, topLeft = shoulderTopLeft, size = shoulderSize)
                }
            }
        },
    )
}

@ThemePreviews
@Composable
private fun VectorUserAvatarPreview() {
    KyanTheme {
        VectorUserAvatar(modifier = Modifier.size(KyanTheme.dimens.iconSizeExtraLarge * 2))
    }
}
