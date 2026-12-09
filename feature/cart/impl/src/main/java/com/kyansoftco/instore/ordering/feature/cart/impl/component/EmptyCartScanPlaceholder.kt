package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R

private const val GLOW_CENTER_ALPHA = 0.16f
private const val GLOW_EDGE_ALPHA = 0.0f
private const val GLOW_SIZE_FRACTION = 0.62f
private const val GLOW_MAX_SIZE_RATIO = 0.42f

private const val ANIMATION_WIDTH_FRACTION = 0.72f
private const val ANIMATION_MAX_HEIGHT_FRACTION = 0.52f
private const val ANIMATION_MIN_SIDE_FRACTION = 0.38f
private const val ANIMATION_MAX_TO_CONTENT_WIDTH = 0.36f

private const val HINT_SURFACE_ALPHA = 0.85f
private const val HINT_BORDER_ALPHA = 0.25f

/**
 * وضعیت خالی سبد خرید: نمایش مدرن و سبک انیمیشن اسکن بارکد بدون کادر سنگین اطراف،
 * همراه با هاله‌ی نرم پس‌زمینه و بج راهنما در پایین.
 */
@Composable
internal fun EmptyCartScanPlaceholder(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.feature_cart_api_lottie_barcode_scanner),
    )

    val glowBrush = remember(colorScheme.primary) {
        Brush.radialGradient(
            listOf(
                colorScheme.primary.copy(alpha = GLOW_CENTER_ALPHA),
                colorScheme.primary.copy(alpha = GLOW_EDGE_ALPHA),
            ),
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
        contentAlignment = Alignment.Center,
    ) {
        val smallerSide = minOf(maxWidth, maxHeight)
        val animationHeight = minOf(
            maxHeight * ANIMATION_MAX_HEIGHT_FRACTION,
            smallerSide * ANIMATION_MIN_SIDE_FRACTION,
            dimens.maxContentWidth * ANIMATION_MAX_TO_CONTENT_WIDTH,
        ).coerceAtLeast(0.dp)

        val glowSize = minOf(
            smallerSide * GLOW_SIZE_FRACTION,
            dimens.maxContentWidth * GLOW_MAX_SIZE_RATIO,
        ).coerceAtLeast(0.dp)

        Box(
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(glowSize)
                    .clip(CircleShape)
                    .background(glowBrush),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier
                        .fillMaxWidth(ANIMATION_WIDTH_FRACTION)
                        .height(animationHeight),
                )

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surface.copy(alpha = HINT_SURFACE_ALPHA),
                    border = BorderStroke(
                        width = dimens.borderWidth,
                        color = colorScheme.outlineVariant.copy(alpha = HINT_BORDER_ALPHA),
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.feature_cart_api_scan_instruction_hint),
                        style = typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(
                            horizontal = dimens.paddingLarge,
                            vertical = dimens.paddingSmall,
                        ),
                    )
                }
            }
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@DevicePreviews
@Composable
private fun EmptyCartScanPlaceholderPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(Color.Transparent)
                .padding(KyanTheme.dimens.paddingMedium),
        ) {
            EmptyCartScanPlaceholder()
        }
    }
}
