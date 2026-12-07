package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanQuantitySelector
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

private const val NEW_ITEM_GRADIENT_START_ALPHA = 0.12f
private const val NEW_ITEM_GRADIENT_END_ALPHA = 0.02f
private const val NEW_ITEM_BORDER_ALPHA = 0.45f
private const val NEW_ITEM_BORDER_MULTIPLIER = 1.5f
private const val DIVIDER_ALPHA = 0.55f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditableCartItemCard(
    item: CartLineItem,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    modifier: Modifier = Modifier,
    createdDateLabel: String? = null,
    updatedDateLabel: String? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    val isNewLocalItem = item.source == CartItemSource.LOCAL && item.localUpdatedAt != null
    val isModifiedServerItem = item.source == CartItemSource.SERVER && item.localUpdatedAt != null

    val cardShape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }

    val cardBorder = remember(
        isNewLocalItem,
        colorScheme.primary,
        colorScheme.outlineVariant,
        dimens.borderWidth,
    ) {
        if (isNewLocalItem) {
            BorderStroke(
                width = dimens.borderWidth * NEW_ITEM_BORDER_MULTIPLIER,
                color = colorScheme.primary.copy(alpha = NEW_ITEM_BORDER_ALPHA),
            )
        } else {
            BorderStroke(
                width = dimens.borderWidth,
                color = colorScheme.outlineVariant,
            )
        }
    }

    val newItemBrush = remember(colorScheme.primary) {
        Brush.horizontalGradient(
            listOf(
                colorScheme.primary.copy(alpha = NEW_ITEM_GRADIENT_START_ALPHA),
                colorScheme.primary.copy(alpha = NEW_ITEM_GRADIENT_END_ALPHA),
            ),
        )
    }

    val effectiveSalePrice = remember(item.onSalePrice, item.quantity) {
        item.onSalePrice?.takeIf { it.signum() > 0 }?.multiply(item.quantity)
    }

    KyanOutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.outlinedCardColors(
            containerColor = colorScheme.surface,
            contentColor = colorScheme.onSurface,
        ),
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isNewLocalItem) {
                        Modifier.background(brush = newItemBrush, shape = cardShape)
                    } else {
                        Modifier
                    },
                )
                .padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            // سطر اول: نام کالا (راست در RTL) + بج وضعیت (چپ در RTL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.itemName,
                    style = typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(dimens.paddingSmall))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        space = dimens.paddingExtraSmall,
                        alignment = Alignment.End,
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                ) {
                    StatusBadge(
                        text = when {
                            isNewLocalItem -> stringResource(R.string.feature_cart_api_badge_new_now)
                            isModifiedServerItem -> stringResource(R.string.feature_cart_api_badge_server_edited)
                            else -> stringResource(R.string.feature_cart_api_badge_server)
                        },
                        containerColor = when {
                            isNewLocalItem -> colorScheme.primaryContainer
                            isModifiedServerItem -> colorScheme.secondaryContainer
                            else -> colorScheme.surfaceContainerHigh
                        },
                        contentColor = when {
                            isNewLocalItem -> colorScheme.onPrimaryContainer
                            isModifiedServerItem -> colorScheme.onSecondaryContainer
                            else -> colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            // سطر دوم: کنترلر تعداد (راست در RTL) + قیمت (چپ در RTL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                KyanQuantitySelector(
                    quantity = item.quantity,
                    onIncrease = { onIncrement(item.itemId) },
                    onDecrease = { onDecrement(item.itemId) },
                )

                Spacer(modifier = Modifier.width(dimens.paddingSmall))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (!item.shouldShowPrice) {
                        Text(
                            text = stringResource(R.string.feature_cart_api_price_unavailable),
                            style = typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        KyanPriceText(
                            price = item.grossTotal,
                            discountedPrice = effectiveSalePrice,
                            textStyle = typography.titleMedium,
                            originalTextStyle = typography.bodySmall,
                            fontWeight = FontWeight.ExtraBold,
                            priceColor = colorScheme.onSurface,
                            currencyColor = colorScheme.onSurface,
                            discountPercent = item.discountPercent,
                            discountValidUntil = item.onSalePriceEndDate,
                        )
                    }
                }
            }

            if (createdDateLabel != null || updatedDateLabel != null) {
                CardSoftDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = createdDateLabel.orEmpty(),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = updatedDateLabel.orEmpty(),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardSoftDivider(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val brush = remember(outlineColor) {
        Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                outlineColor.copy(alpha = DIVIDER_ALPHA),
                Color.Transparent,
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.borderWidth)
            .background(brush),
    )
}

@Composable
internal fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    KyanCard(
        modifier = modifier,
        shape = CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(
            text = text,
            style = LocalAppTypography.current.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingExtraSmall,
            ),
        )
    }
}

@DevicePreviews
@Composable
private fun EditableCartItemCardNewDiscountPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            EditableCartItemCard(
                item = CartLineItem(
                    itemId = 101L,
                    barcode = "6260123400101",
                    itemName = "ماشین لباسشویی ۸ کیلویی",
                    imageUrl = null,
                    consumerPrice = BigDecimal("230000000"),
                    permanentPrice = BigDecimal("214000000"),
                    onSalePrice = BigDecimal("192600000"),
                    onSalePriceEndDate = "2026-12-25T00:00:00",
                    shouldShowPrice = true,
                    quantity = BigDecimal.ONE,
                    isEditable = true,
                    source = CartItemSource.LOCAL,
                    sellerName = "باجه ۱",
                    localUpdatedAt = 1_764_580_000_000L,
                ),
                onIncrement = {},
                onDecrement = {},
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
            )
        }
    }
}

@DevicePreviews
@Composable
private fun EditableCartItemCardServerEditedPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            EditableCartItemCard(
                item = CartLineItem(
                    itemId = 102L,
                    barcode = "6260123400102",
                    itemName = "یخچال فریزر ساید ۳۲ فوت",
                    imageUrl = null,
                    consumerPrice = BigDecimal("660000000"),
                    permanentPrice = BigDecimal("640000000"),
                    onSalePrice = null,
                    onSalePriceEndDate = null,
                    shouldShowPrice = true,
                    quantity = BigDecimal(2),
                    isEditable = true,
                    source = CartItemSource.SERVER,
                    sellerName = "باجه ۱",
                    serverUpdatedAt = 1_764_500_000_000L,
                    localUpdatedAt = 1_764_580_000_000L,
                ),
                onIncrement = {},
                onDecrement = {},
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
            )
        }
    }
}
