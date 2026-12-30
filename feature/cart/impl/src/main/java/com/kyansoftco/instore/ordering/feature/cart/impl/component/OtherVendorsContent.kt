package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.KyanBarcodeTag
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

// شفافیت‌ها (Alphas)
private const val ACCENT_BAR_ALPHA = 0.45f
private const val AVATAR_START_ALPHA = 0.18f
private const val AVATAR_END_ALPHA = 0.06f
private const val AVATAR_BORDER_ALPHA = 0.28f
private const val SELLER_LABEL_ALPHA = 0.85f

// ضرایب نسبی وابسته به ابعاد تم (بدون هاردکد)
private const val ACCENT_BAR_WIDTH_FACTOR = 3f
private const val ROW_VERTICAL_PADDING_FACTOR = 1.5f
private const val LOCK_BADGE_TO_TILE_RATIO = 0.4f
private const val LOCK_ICON_TO_BADGE_RATIO = 0.56f
private const val LOCK_BADGE_OFFSET_FACTOR = 0.75f
private const val SELLER_ICON_TO_EXTRA_SMALL_RATIO = 0.85f
private const val FALLBACK_INITIAL = "?"

@Composable
internal fun OtherVendorItemRow(
    item: CartLineItem,
    modifier: Modifier = Modifier,
    createdDateLabel: String? = null,
    updatedDateLabel: String? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    val formattedQty = remember(item.quantity) {
        item.quantity.stripTrailingZeros().toPlainString()
    }
    val effectiveSalePrice = remember(item.onSalePrice, item.quantity) {
        item.onSalePrice?.takeIf { it.signum() > 0 }?.multiply(item.quantity)
    }

    val rowColor = remember(colorScheme) { colorScheme.otherVendorRowColor() }
    val accent =
        remember(colorScheme.secondary) { colorScheme.secondary.copy(alpha = ACCENT_BAR_ALPHA) }
    val barWidth = dimens.borderWidth * ACCENT_BAR_WIDTH_FACTOR

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(rowColor)
            .drawBehind {
                val w = barWidth.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                drawRect(color = accent, topLeft = Offset(x, 0f), size = Size(w, size.height))
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(OTHER_VENDOR_CONTENT_ALPHA)
                .padding(
                    horizontal = dimens.paddingMedium,
                    vertical = dimens.paddingSmall * ROW_VERTICAL_PADDING_FACTOR,
                ),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall + dimens.paddingExtraSmall),
                ) {
                    SellerAvatar(sellerName = item.workerName)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                    ) {
                        KyanMarqueeText(
                            text = stringResource(
                                R.string.feature_cart_api_item_with_quantity,
                                item.itemName,
                                formattedQty,
                            ),
                            style = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (item.barcode.isNotBlank()) {
                            KyanBarcodeTag(barcode = item.barcode)
                        }

                        SellerLine(sellerName = item.workerName)
                    }
                }

                Spacer(modifier = Modifier.width(dimens.paddingSmall))

                OtherVendorItemPrice(
                    item = item,
                    effectiveSalePrice = effectiveSalePrice,
                )
            }

            OtherVendorItemDates(
                createdDateLabel = createdDateLabel,
                updatedDateLabel = updatedDateLabel,
            )
        }
    }
}

@Composable
private fun OtherVendorItemPrice(item: CartLineItem, effectiveSalePrice: BigDecimal?, modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterEnd,
    ) {
        if (!item.shouldShowPrice) {
            KyanCard(
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surfaceContainerHigh,
                    contentColor = colorScheme.onSurfaceVariant,
                ),
            ) {
                Text(
                    text = stringResource(R.string.feature_cart_api_price_unavailable),
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingExtraSmall,
                    ),
                )
            }
        } else {
            KyanPriceText(
                price = item.grossTotal,
                discountedPrice = effectiveSalePrice,
                textStyle = typography.titleSmall,
                originalTextStyle = typography.bodySmall,
                fontWeight = FontWeight.Bold,
                priceColor = colorScheme.onSurface,
                currencyColor = colorScheme.onSurface,
                discountPercent = item.discountPercent,
                discountValidUntil = item.onSalePriceEndDate,
            )
        }
    }
}

@Composable
private fun OtherVendorItemDates(createdDateLabel: String?, updatedDateLabel: String?, modifier: Modifier = Modifier) {
    if (createdDateLabel == null && updatedDateLabel == null) return

    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        CartSoftDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (createdDateLabel != null) {
                KyanMarqueeText(
                    text = createdDateLabel,
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            if (updatedDateLabel != null) {
                KyanMarqueeText(
                    text = updatedDateLabel,
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SellerAvatar(sellerName: String, modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    val initial = remember(sellerName) {
        val trimmed = sellerName.trim()
        if (trimmed.isEmpty()) {
            FALLBACK_INITIAL
        } else {
            String(Character.toChars(trimmed.codePointAt(0)))
        }
    }
    val brush = remember(colorScheme.secondary) {
        Brush.linearGradient(
            listOf(
                colorScheme.secondary.copy(alpha = AVATAR_START_ALPHA),
                colorScheme.secondary.copy(alpha = AVATAR_END_ALPHA),
            ),
        )
    }

    val badgeSize = dimens.iconTileSize * LOCK_BADGE_TO_TILE_RATIO
    val badgeIconSize = badgeSize * LOCK_ICON_TO_BADGE_RATIO
    val badgeOffset = dimens.paddingExtraSmall * LOCK_BADGE_OFFSET_FACTOR

    Box(
        modifier = modifier.size(dimens.iconTileSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(brush)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.secondary.copy(alpha = AVATAR_BORDER_ALPHA),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.secondary,
                maxLines = 1,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = badgeOffset, y = badgeOffset)
                .size(badgeSize)
                .clip(CircleShape)
                .background(colorScheme.surface)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(badgeIconSize),
            )
        }
    }
}

@Composable
private fun SellerLine(sellerName: String, modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val sellerIconSize = dimens.iconSizeExtraSmall * SELLER_ICON_TO_EXTRA_SMALL_RATIO

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Icon(
            imageVector = AppIcons.Group,
            contentDescription = null,
            tint = colorScheme.secondary.copy(alpha = SELLER_LABEL_ALPHA),
            modifier = Modifier.size(sellerIconSize),
        )
        KyanMarqueeText(
            text = stringResource(R.string.feature_cart_api_registered_by_vendor, sellerName),
            style = LocalAppTypography.current.bodySmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.secondary.copy(alpha = SELLER_LABEL_ALPHA),
            modifier = Modifier.weight(1f),
        )
    }
}
