package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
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
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartCheckoutBottomBar(
    totalPrice: BigDecimal,
    discountAmount: BigDecimal,
    finalPrice: BigDecimal,
    enabled: Boolean,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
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

    val safeDiscount = remember(discountAmount) {
        discountAmount.max(BigDecimal.ZERO)
    }
    val formattedFinal = remember(finalPrice, currencyText) {
        "${NumberFormat.getNumberInstance(Locale.US).format(finalPrice)} $currencyText"
    }

    KyanCard(
        modifier = modifier.fillMaxWidth(),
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
                    vertical = dimens.paddingSmall,
                ),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            KyanLabeledDashedRow(
                label = stringResource(R.string.feature_cart_api_total_price),
            ) {
                KyanPriceText(
                    price = totalPrice,
                    discountedPrice = null,
                    currencyText = currencyText,
                    textStyle = typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    priceColor = colorScheme.primary,
                    currencyColor = colorScheme.primary,
                )
            }

            KyanLabeledDashedRow(
                label = stringResource(R.string.feature_cart_api_total_discount),
            ) {
                KyanPriceText(
                    price = safeDiscount,
                    discountedPrice = null,
                    currencyText = currencyText,
                    textStyle = typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    priceColor = colorScheme.primary,
                    currencyColor = colorScheme.primary,
                )
            }

            KyanButton(
                onClick = onCheckoutClick,
                enabled = enabled,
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
                            text = stringResource(
                                R.string.feature_cart_api_checkout_with_total,
                                formattedFinal,
                            ),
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

@DevicePreviews
@Composable
private fun CartCheckoutBottomBarPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            CartCheckoutBottomBar(
                totalPrice = BigDecimal("20000000"),
                discountAmount = BigDecimal("20000000"),
                finalPrice = BigDecimal("60000000"),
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
                discountAmount = BigDecimal("20000000"),
                finalPrice = BigDecimal("60000000"),
                enabled = true,
                loading = true,
                onCheckoutClick = {},
            )
        }
    }
}
