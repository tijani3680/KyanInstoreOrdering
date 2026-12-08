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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanQuantitySelector
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanCardSegment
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
private const val DIVIDER_ALPHA = 0.55f

private enum class CartItemStatus { NewLocal, ModifiedServer, Server }

/**
 * Content of one editable cart line: name + status badge on the first row, quantity selector +
 * price on the second, and optional created/updated labels at the bottom.
 *
 * It has no card chrome: it is meant to sit inside a middle or bottom segment of the cart card
 * (see [editableCartSection]). A line added locally ("new now") gets a faint gradient tint.
 */
@Composable
fun EditableCartItemRow(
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

    val status = remember(item.source, item.localUpdatedAt) {
        when (item.source) {
            CartItemSource.LOCAL if item.localUpdatedAt != null -> CartItemStatus.NewLocal
            CartItemSource.SERVER if item.localUpdatedAt != null -> CartItemStatus.ModifiedServer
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
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall * 1.5f,
            ),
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

            StatusBadge(
                text = when (status) {
                    CartItemStatus.NewLocal -> stringResource(R.string.feature_cart_api_badge_new_now)
                    CartItemStatus.ModifiedServer -> stringResource(R.string.feature_cart_api_badge_server_edited)
                    CartItemStatus.Server -> stringResource(R.string.feature_cart_api_badge_server)
                },
                containerColor = when (status) {
                    CartItemStatus.NewLocal -> colorScheme.primaryContainer
                    CartItemStatus.ModifiedServer -> colorScheme.secondaryContainer
                    CartItemStatus.Server -> colorScheme.surfaceContainerHigh
                },
                contentColor = when (status) {
                    CartItemStatus.NewLocal -> colorScheme.onPrimaryContainer
                    CartItemStatus.ModifiedServer -> colorScheme.onSecondaryContainer
                    CartItemStatus.Server -> colorScheme.onSurfaceVariant
                },
            )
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
                CartItemPrice(
                    item = item,
                    effectiveSalePrice = effectiveSalePrice,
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
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    if (!item.shouldShowPrice) {
        Text(
            text = stringResource(R.string.feature_cart_api_price_unavailable),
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

/** A line that fades out at both ends; used between rows and above the date labels. */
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

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun RowPreviewContainer(item: CartLineItem) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(KyanTheme.dimens.paddingMedium),
            ) {
                Column(modifier = Modifier.kyanCardSegment(KyanCardSegment.Single)) {
                    EditableCartItemRow(item = item, onIncrement = {}, onDecrement = {})
                }
            }
        }
    }
}

/** کالای تازه‌اسکن‌شده با تخفیف: نشان «جدید» و پس‌زمینه‌ی کم‌رنگ. */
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

/** کالای سفارش قبلی که تعدادش ویرایش شده. */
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