package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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

private const val SECTION_CARD_START_ALPHA = 0.08f
private const val SECTION_CARD_END_ALPHA = 0.02f
private const val SECTION_BORDER_ALPHA = 0.25f
private const val READ_ONLY_BORDER_ALPHA = 0.65f
private const val LOCK_TILE_START_ALPHA = 0.14f
private const val LOCK_TILE_END_ALPHA = 0.05f
private const val DIVIDER_ALPHA = 0.55f

@Composable
fun OtherVendorsSection(
    items: List<CartLineItem>,
    modifier: Modifier = Modifier,
    createdDateFor: (CartLineItem) -> String? = { null },
    updatedDateFor: (CartLineItem) -> String? = { null },
) {
    if (items.isEmpty()) return

    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current
    val badgeShape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val headerBrush = remember(colorScheme.secondary) {
        Brush.horizontalGradient(
            listOf(
                colorScheme.secondary.copy(alpha = SECTION_CARD_START_ALPHA),
                colorScheme.secondary.copy(alpha = SECTION_CARD_END_ALPHA),
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        // هدر بخش: عنوان سمت راست در RTL + بج «فقط نمایش» سمت چپ در RTL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(badgeShape)
                .background(headerBrush)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.secondary.copy(alpha = SECTION_BORDER_ALPHA),
                    shape = badgeShape,
                )
                .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.feature_cart_api_other_vendors_title),
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )

            Spacer(modifier = Modifier.width(dimens.paddingSmall))

            KyanOutlinedCard(
                shape = CircleShape,
                colors = CardDefaults.outlinedCardColors(
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.onSurfaceVariant,
                ),
                border = BorderStroke(
                    width = dimens.borderWidth,
                    color = colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingExtraSmall,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                ) {
                    Icon(
                        imageVector = AppIcons.Lock,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimens.iconSizeExtraSmall),
                    )
                    Text(
                        text = stringResource(R.string.feature_cart_api_read_only_badge),
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        items.forEach { item ->
            ReadOnlyVendorItemCard(
                item = item,
                createdDateLabel = createdDateFor(item),
                updatedDateLabel = updatedDateFor(item),
            )
        }
    }
}

@Composable
fun ReadOnlyVendorItemCard(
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
    val cardShape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val lockTileShape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }
    val lockBrush = remember(colorScheme.onSurfaceVariant) {
        Brush.linearGradient(
            listOf(
                colorScheme.onSurfaceVariant.copy(alpha = LOCK_TILE_START_ALPHA),
                colorScheme.onSurfaceVariant.copy(alpha = LOCK_TILE_END_ALPHA),
            ),
        )
    }

    KyanOutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.outlinedCardColors(
            containerColor = colorScheme.surfaceContainerLow,
            contentColor = colorScheme.onSurface,
        ),
        border = BorderStroke(
            width = dimens.borderWidth,
            color = colorScheme.outlineVariant.copy(alpha = READ_ONLY_BORDER_ALPHA),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            // سطر اصلی: کاشی قفل + مشخصات کالا (راست در RTL) + قیمت (چپ در RTL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimens.iconTileSize)
                            .clip(lockTileShape)
                            .background(lockBrush)
                            .border(
                                width = dimens.borderWidth,
                                color = colorScheme.outlineVariant,
                                shape = lockTileShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Lock,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(dimens.iconSizeSmall),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.feature_cart_api_item_with_quantity,
                                item.itemName,
                                formattedQty,
                            ),
                            style = typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Text(
                            text = stringResource(
                                R.string.feature_cart_api_registered_by_vendor,
                                item.sellerName,
                            ),
                            style = typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(dimens.paddingSmall))

                Box(contentAlignment = Alignment.CenterEnd) {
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

            if (createdDateLabel != null || updatedDateLabel != null) {
                VendorCardSoftDivider()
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
private fun VendorCardSoftDivider(modifier: Modifier = Modifier) {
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

@DevicePreviews
@Composable
private fun OtherVendorsSectionPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            OtherVendorsSection(
                items = listOf(
                    CartLineItem(
                        itemId = 201L,
                        barcode = "6260123400201",
                        itemName = "ماشین ظرفشویی ۱۴ نفره",
                        imageUrl = null,
                        consumerPrice = BigDecimal("290000000"),
                        permanentPrice = BigDecimal("280000000"),
                        onSalePrice = null,
                        onSalePriceEndDate = null,
                        shouldShowPrice = true,
                        quantity = BigDecimal.ONE,
                        isEditable = false,
                        source = CartItemSource.SERVER,
                        sellerName = "مهدی تقوی",
                    ),
                ),
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
            )
        }
    }
}
