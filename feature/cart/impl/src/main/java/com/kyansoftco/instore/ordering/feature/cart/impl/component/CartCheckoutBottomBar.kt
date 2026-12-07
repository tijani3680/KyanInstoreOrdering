package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartCheckoutBottomBar(
    finalPrice: BigDecimal,
    enabled: Boolean,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    currencyText: String = stringResource(R.string.feature_cart_api_currency_rial),
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val barShape = remember(dimens.radiusLarge) {
        RoundedCornerShape(
            topStart = dimens.radiusLarge,
            topEnd = dimens.radiusLarge,
        )
    }
    val formattedAmount = remember(finalPrice) {
        NumberFormat.getNumberInstance(Locale.US).format(finalPrice)
    }
    val formattedWithCurrency = remember(formattedAmount, currencyText) {
        "$formattedAmount $currencyText"
    }

    KyanCard(
        modifier = modifier.fillMaxWidth(),
        shape = barShape,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerLowest,
            contentColor = colorScheme.onSurface,
        ),
    ) {
        KyanButton(
            onClick = onCheckoutClick,
            enabled = enabled,
            loading = loading,
            container = KyanButtonDefaults.navyGradient(),
            leadingIcon = {
                Icon(
                    imageVector = AppIcons.KeyboardArrowLeft,
                    contentDescription = null,
                    modifier = Modifier.size(dimens.iconSizeMedium),
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.feature_cart_api_checkout_with_total,
                        formattedWithCurrency,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = dimens.paddingMedium,
                    vertical = dimens.paddingSmall,
                ),
        )
    }
}

@DevicePreviews
@Composable
private fun CartCheckoutBottomBarPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            CartCheckoutBottomBar(
                finalPrice = BigDecimal("1102000000"),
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
                finalPrice = BigDecimal("1102000000"),
                enabled = true,
                loading = true,
                onCheckoutClick = {},
            )
        }
    }
}
