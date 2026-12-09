package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanQuantitySelector
import com.kyansoftco.instore.ordering.core.designsystem.component.cardSegment
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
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
private const val DELETED_ITEM_ALPHA = 0.65f
private const val DIVIDER_ALPHA = 0.55f

private enum class CartItemStatus { NewLocal, ModifiedServer, MarkedForDeletion, Server }

@Composable
fun EditableCartItemRow(
    item: CartLineItem,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
    createdDateLabel: String? = null,
    updatedDateLabel: String? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    val isDeleted = item.isMarkedForDeletion
    val status = remember(item.source, item.localUpdatedAt, isDeleted) {
        when {
            isDeleted -> CartItemStatus.MarkedForDeletion
            item.source == CartItemSource.LOCAL && item.localUpdatedAt != null -> CartItemStatus.NewLocal
            item.source == CartItemSource.SERVER && item.localUpdatedAt != null -> CartItemStatus.ModifiedServer
            else -> CartItemStatus.Server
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (status == CartItemStatus.NewLocal) Modifier.background(newItemBrush) else Modifier)
            .then(if (isDeleted) Modifier.alpha(DELETED_ITEM_ALPHA) else Modifier)
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall * 1.5f,
            ),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        // سطر اول: نام کالا + بج وضعیت + دکمه حذف (فقط برای ردیف خودیِ فعال)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = item.itemName,
                style = typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isDeleted) colorScheme.onSurfaceVariant else colorScheme.onSurface,
                textDecoration = if (isDeleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Spacer(modifier = Modifier.width(dimens.paddingSmall))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            ) {
                StatusBadge(
                    text = when (status) {
                        CartItemStatus.NewLocal -> stringResource(R.string.feature_cart_api_badge_new_now)
                        CartItemStatus.ModifiedServer -> stringResource(R.string.feature_cart_api_badge_server_edited)
                        CartItemStatus.MarkedForDeletion -> stringResource(R.string.feature_cart_api_badge_deleted)
                        CartItemStatus.Server -> stringResource(R.string.feature_cart_api_badge_server)
                    },
                    containerColor = when (status) {
                        CartItemStatus.NewLocal -> colorScheme.primaryContainer
                        CartItemStatus.ModifiedServer -> colorScheme.secondaryContainer
                        CartItemStatus.MarkedForDeletion -> colorScheme.errorContainer
                        CartItemStatus.Server -> colorScheme.surfaceContainerHigh
                    },
                    contentColor = when (status) {
                        CartItemStatus.NewLocal -> colorScheme.onPrimaryContainer
                        CartItemStatus.ModifiedServer -> colorScheme.onSecondaryContainer
                        CartItemStatus.MarkedForDeletion -> colorScheme.onErrorContainer
                        CartItemStatus.Server -> colorScheme.onSurfaceVariant
                    },
                )

                if (item.isEditable && !isDeleted) {
                    IconButton(
                        onClick = { onDelete(item.itemId) },
                        modifier = Modifier.size(dimens.minTouchTargetSize),
                    ) {
                        Icon(
                            imageVector = AppIcons.Delete,
                            contentDescription = stringResource(R.string.feature_cart_api_delete_item),
                            tint = colorScheme.error,
                            modifier = Modifier.size(dimens.iconSizeSmall),
                        )
                    }
                }
            }
        }

        // سطر دوم: کنترلر تعداد + قیمت
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (!isDeleted) {
                KyanQuantitySelector(
                    quantity = item.quantity,
                    onIncrease = { onIncrement(item.itemId) },
                    onDecrease = { onDecrement(item.itemId) },
                )
            } else {
                Text(
                    text = stringResource(R.string.feature_cart_api_item_deleted_pending_sync),
                    style = typography.bodySmall,
                    color = colorScheme.error,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.width(dimens.paddingSmall))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd,
            ) {
                CartItemPrice(
                    item = item,
                    effectiveSalePrice = effectiveSalePrice,
                    isDeleted = isDeleted,
                )
            }
        }

        if (createdDateLabel != null || updatedDateLabel != null) {
            CartSoftDivider()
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

@Composable
private fun CartItemPrice(
    item: CartLineItem,
    effectiveSalePrice: BigDecimal?,
    isDeleted: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    if (!item.shouldShowPrice || isDeleted) {
        Text(
            text = if (isDeleted) {
                stringResource(R.string.feature_cart_api_zero_amount)
            } else {
                stringResource(R.string.feature_cart_api_price_unavailable)
            },
            style = typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier,
        )
    } else {
        KyanPriceText(
            modifier = modifier,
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

@Composable
internal fun CartSoftDivider(modifier: Modifier = Modifier) {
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

@Composable
private fun RowPreviewContainer(item: CartLineItem) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(KyanTheme.dimens.paddingMedium),
            ) {
                Column(modifier = Modifier.cardSegment(KyanCardSegment.Single)) {
                    EditableCartItemRow(
                        item = item,
                        onIncrement = {},
                        onDecrement = {},
                        onDelete = {},
                    )
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun EditableCartItemRowNewDiscountPreview() {
    RowPreviewContainer(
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
    )
}

@DevicePreviews
@Composable
private fun EditableCartItemRowServerEditedPreview() {
    RowPreviewContainer(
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
    )
}
