package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.EmptyStateIllustration
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.profile.api.R

private const val DASH_GAP_FRACTION = 0.8f

// حداکثر اندازه‌ی ایلاستریشن = iconSizeExtraLarge × این ضریب
private const val ILLUSTRATION_MAX_SIZE_FACTOR = 5f
private const val ILLUSTRATION_MIN_SIZE_FACTOR = 2.2f
private const val COMPACT_HEIGHT_THRESHOLD_FACTOR = 4.2f

/**
 * کارت «سفارشی وجود ندارد» با حاشیه‌ی خط‌چین، ایلاستریشن برداری و متن.
 * در ارتفاع‌های کم (مانند حالت Landscape) به‌صورت هماهنگ تنظیم می‌شود تا متن‌ها و کارت به هم نریزند.
 */
@Composable
internal fun EmptyOrdersCard(modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(dimens.radiusExtraLarge)
    val dashedColor = colorScheme.outline

    KyanCard(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val dashLength = dimens.paddingExtraLarge.toPx()
                val stroke = Stroke(
                    width = dimens.borderWidth.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(dashLength, dashLength * DASH_GAP_FRACTION),
                    ),
                )
                val cornerRadius = CornerRadius(dimens.radiusExtraLarge.toPx())
                onDrawBehind {
                    drawRoundRect(
                        color = dashedColor,
                        style = stroke,
                        cornerRadius = cornerRadius,
                    )
                }
            },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface,
            contentColor = colorScheme.onSurface,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimens.paddingMedium),
            contentAlignment = Alignment.Center,
        ) {
            val isCompactHeight = maxHeight < dimens.topBarHeight * COMPACT_HEIGHT_THRESHOLD_FACTOR
            val maxIllustrationByHeight = (maxHeight * 0.45f).coerceAtLeast(0.dp)
            val illustrationSize = min(
                a = dimens.iconSizeExtraLarge * ILLUSTRATION_MAX_SIZE_FACTOR,
                b = maxIllustrationByHeight,
            ).coerceAtLeast(
                if (isCompactHeight) {
                    dimens.iconSizeExtraLarge * ILLUSTRATION_MIN_SIZE_FACTOR
                } else {
                    dimens.iconSizeExtraLarge * 2.5f
                },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isCompactHeight) {
                            Modifier.verticalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyStateIllustration(
                    modifier = Modifier
                        .heightIn(max = dimens.iconSizeExtraLarge * ILLUSTRATION_MAX_SIZE_FACTOR)
                        .size(illustrationSize),
                )

                Spacer(
                    Modifier.height(
                        if (isCompactHeight) dimens.paddingSmall else dimens.paddingMedium,
                    ),
                )

                Text(
                    text = stringResource(R.string.feature_profile_api_empty_orders_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(dimens.paddingExtraSmall))

                Text(
                    text = stringResource(R.string.feature_profile_api_empty_orders_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@DevicePreviews
@Composable
private fun EmptyOrdersCardPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(KyanTheme.dimens.paddingLarge),
        ) {
            EmptyOrdersCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KyanTheme.dimens.topBarHeight * 6),
            )
        }
    }
}
