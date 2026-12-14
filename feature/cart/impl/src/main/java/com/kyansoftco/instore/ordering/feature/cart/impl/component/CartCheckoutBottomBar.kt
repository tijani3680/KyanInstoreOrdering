package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.KyanLabeledDashedRow
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

private const val DISCOUNT_CARD_BG_ALPHA = 0.08f
private const val DISCOUNT_CARD_BORDER_ALPHA = 0.22f
private const val DIVIDER_ALPHA = 0.55f
private const val HIDDEN_SCALE = 0.92f

/**
 * @param enabled whether the bar exists at all (slides in / out when it changes).
 * @param visibilityProgress 0f..1f, read only in the graphics layer (no recomposition); used to
 * fade / scale the bar away while the list scrolls. Defaults to fully visible.
 * @param interactive false while the bar is (being) hidden by scrolling, so it can't be tapped.
 * @param onHeightChanged reports the measured height (including navigation bar padding) so the
 * screen can reserve that space at the bottom of the list.
 */
@Composable
fun CartCheckoutBottomBar(
    totalPrice: BigDecimal,
    discountAmount: BigDecimal,
    totalAfterDiscount: BigDecimal,
    totalTaxPrice: BigDecimal,
    finalPrice: BigDecimal,
    enabled: Boolean,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    visibilityProgress: () -> Float = { 1f },
    interactive: Boolean = true,
    onHeightChanged: (Int) -> Unit = {},
    currencyText: String = stringResource(R.string.feature_cart_api_currency_rial),
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val barShape = remember(dimens.radiusLarge) {
        RoundedCornerShape(
            topStart = dimens.radiusLarge,
            topEnd = dimens.radiusLarge,
        )
    }
    val discountShape = remember(dimens.radiusMedium) {
        RoundedCornerShape(dimens.radiusMedium)
    }

    val safeDiscount = remember(discountAmount) {
        discountAmount.max(BigDecimal.ZERO)
    }
    val safeTax = remember(totalTaxPrice) {
        totalTaxPrice.max(BigDecimal.ZERO)
    }
    val hasDiscount = safeDiscount.signum() > 0

    AnimatedVisibility(
        visible = enabled,
        modifier = modifier.fillMaxWidth(),
        enter = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialOffsetY = { fullHeight -> fullHeight },
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { fullHeight -> fullHeight },
        ) + fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { size ->
                    if (size.height > 0) onHeightChanged(size.height)
                }
                // فقط در فاز draw خوانده می‌شود؛ مخفی/نمایش شدن هنگام اسکرول بدون recomposition.
                .graphicsLayer {
                    val progress = visibilityProgress()
                    alpha = progress
                    val scale = lerp(HIDDEN_SCALE, 1f, progress)
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
                }
                .padding(horizontal = dimens.paddingMedium),
            contentAlignment = Alignment.BottomCenter,
        ) {
            KyanCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.maxContentWidth),
                shape = barShape,
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surfaceContainerLowest,
                    contentColor = colorScheme.onSurface,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = dimens.paddingMedium,
                            vertical = dimens.paddingSmall * 1.5f,
                        ),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                ) {
                    // ۱. جمع کل (بدون تخفیف)
                    KyanLabeledDashedRow(
                        label = stringResource(R.string.feature_cart_api_total_price),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        KyanPriceText(
                            price = totalPrice,
                            discountedPrice = null,
                            currencyText = currencyText,
                            textStyle = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            priceColor = colorScheme.onSurface,
                            currencyColor = colorScheme.onSurfaceVariant,
                        )
                    }

                    // ۲. تخفیف
                    val discountAccent = if (hasDiscount) colorScheme.secondary else colorScheme.onSurfaceVariant
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(discountShape)
                            .background(
                                if (hasDiscount) {
                                    colorScheme.secondary.copy(alpha = DISCOUNT_CARD_BG_ALPHA)
                                } else {
                                    colorScheme.surfaceContainerLow
                                },
                            )
                            .border(
                                width = dimens.borderWidth,
                                color = if (hasDiscount) {
                                    colorScheme.secondary.copy(alpha = DISCOUNT_CARD_BORDER_ALPHA)
                                } else {
                                    colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA)
                                },
                                shape = discountShape,
                            )
                            .padding(
                                horizontal = dimens.paddingSmall + dimens.paddingExtraSmall,
                                vertical = dimens.paddingExtraSmall * 1.5f,
                            ),
                    ) {
                        KyanLabeledDashedRow(
                            label = stringResource(R.string.feature_cart_api_total_discount),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            KyanPriceText(
                                price = safeDiscount,
                                discountedPrice = null,
                                currencyText = currencyText,
                                textStyle = typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                priceColor = discountAccent,
                                currencyColor = discountAccent,
                            )
                        }
                    }

                    // ۳. جمع پس از کسر تخفیف
                    KyanLabeledDashedRow(
                        label = stringResource(R.string.feature_cart_api_total_after_discount),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        KyanPriceText(
                            price = totalAfterDiscount,
                            discountedPrice = null,
                            currencyText = currencyText,
                            textStyle = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            priceColor = colorScheme.onSurface,
                            currencyColor = colorScheme.onSurfaceVariant,
                        )
                    }

                    // ۴. مالیات
                    KyanLabeledDashedRow(
                        label = stringResource(R.string.feature_cart_api_total_tax),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        KyanPriceText(
                            price = safeTax,
                            discountedPrice = null,
                            currencyText = currencyText,
                            textStyle = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            priceColor = colorScheme.onSurface,
                            currencyColor = colorScheme.onSurfaceVariant,
                        )
                    }

                    HorizontalDivider(
                        thickness = dimens.borderWidth,
                        color = colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA),
                    )

                    // ۵. مبلغ نهایی
                    KyanLabeledDashedRow(
                        label = stringResource(R.string.feature_cart_api_total_final_price),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        KyanPriceText(
                            price = finalPrice,
                            discountedPrice = null,
                            currencyText = currencyText,
                            textStyle = typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            priceColor = colorScheme.primary,
                            currencyColor = colorScheme.primary,
                        )
                    }

                    // دکمه نهایی کردن سفارش (بدون قیمت روی دکمه، همراه با آیکون فلش)
                    KyanButton(
                        onClick = onCheckoutClick,
                        enabled = enabled && interactive,
                        loading = loading,
                        container = KyanButtonDefaults.navyGradient(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimens.defaultButtonHeight),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                            ) {
                                KyanMarqueeText(
                                    text = stringResource(R.string.feature_cart_api_finalize_order),
                                    style = typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Icon(
                                    imageVector = AppIcons.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimens.iconSizeMedium),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun CartCheckoutBottomBarPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            CartCheckoutBottomBar(
                totalPrice = BigDecimal("20000000"),
                discountAmount = BigDecimal("2000000"),
                totalAfterDiscount = BigDecimal("18000000"),
                totalTaxPrice = BigDecimal("1800000"),
                finalPrice = BigDecimal("19800000"),
                enabled = true,
                onCheckoutClick = {},
            )
        }
    }
}

@DevicePreviews
@Composable
private fun CartCheckoutBottomBarLoadingPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            CartCheckoutBottomBar(
                totalPrice = BigDecimal("20000000"),
                discountAmount = BigDecimal("2000000"),
                totalAfterDiscount = BigDecimal("18000000"),
                totalTaxPrice = BigDecimal("1800000"),
                finalPrice = BigDecimal("19800000"),
                enabled = true,
                loading = true,
                onCheckoutClick = {},
            )
        }
    }
}
