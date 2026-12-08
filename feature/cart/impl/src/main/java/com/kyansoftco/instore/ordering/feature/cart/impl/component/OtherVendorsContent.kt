package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.text.NumberFormat

// Header
private const val HEADER_START_ALPHA = 0.14f
private const val HEADER_END_ALPHA = 0.03f
private const val HEADER_DECOR_ALPHA = 0.06f
private const val HEADER_TILE_GLOW_ALPHA = 0.35f
private const val HEADER_TILE_START_ALPHA = 0.95f
private const val HEADER_TILE_END_ALPHA = 0.7f
private val HeaderTileElevation = 8.dp

// Read-only badge + count pill
private const val PILL_CONTAINER_ALPHA = 0.12f
private const val PILL_BORDER_ALPHA = 0.30f

// Rows
private const val ROW_TINT_ALPHA = 0.04f
private const val ACCENT_BAR_ALPHA = 0.55f
private const val AVATAR_START_ALPHA = 0.22f
private const val AVATAR_END_ALPHA = 0.08f
private const val AVATAR_BORDER_ALPHA = 0.35f
private const val SELLER_CHIP_ALPHA = 0.10f

private val LockBadgeSize = 18.dp
private val LockBadgeIconSize = 10.dp

/**
 * Sub-header of the "other vendors" part of the cart card: a glowing icon tile, the title with an
 * item-count pill, and a themed "read only" badge, on a soft secondary tint with faint corner
 * rings. No card chrome: it is a middle segment of the cart card (see [cartCardSection]).
 */
@Composable
internal fun OtherVendorsHeader(
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current
    val tileShape = remember(dimens.radiusMedium) {
        androidx.compose.foundation.shape.RoundedCornerShape(dimens.radiusMedium)
    }
    val bgBrush = remember(colorScheme.secondary) {
        Brush.horizontalGradient(
            listOf(
                colorScheme.secondary.copy(alpha = HEADER_START_ALPHA),
                colorScheme.secondary.copy(alpha = HEADER_END_ALPHA),
            ),
        )
    }
    val tileBrush = remember(colorScheme.secondary) {
        Brush.linearGradient(
            listOf(
                colorScheme.secondary.copy(alpha = HEADER_TILE_START_ALPHA),
                colorScheme.secondary.copy(alpha = HEADER_TILE_END_ALPHA),
            ),
        )
    }
    val decorColor = colorScheme.secondary.copy(alpha = HEADER_DECOR_ALPHA)
    val countText = rememberLocalizedInt(itemCount)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgBrush)
            .drawBehind { drawCornerRings(decorColor) }
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall * 1.5f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            // NOTE: اگر در AppIcons آیکون مناسب‌تری (مثل Storefront / People) دارید، اینجا عوضش کنید.
            Box(
                modifier = Modifier
                    .size(dimens.iconTileSize)
                    .shadow(
                        elevation = HeaderTileElevation,
                        shape = tileShape,
                        ambientColor = colorScheme.secondary.copy(alpha = HEADER_TILE_GLOW_ALPHA),
                        spotColor = colorScheme.secondary.copy(alpha = HEADER_TILE_GLOW_ALPHA),
                    )
                    .clip(tileShape)
                    .background(tileBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.ShoppingCart,
                    contentDescription = null,
                    tint = colorScheme.onSecondary,
                    modifier = Modifier.size(dimens.iconSizeSmall),
                )
            }

            Text(
                text = stringResource(R.string.feature_cart_api_other_vendors_title),
                style = typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )

            // Count pill (LTR digits stay readable in RTL because it is a single token).
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = dimens.iconSizeSmall, minHeight = dimens.iconSizeSmall)
                    .clip(CircleShape)
                    .background(colorScheme.secondary)
                    .padding(horizontal = dimens.paddingSmall),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = countText,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        ReadOnlyBadge()
    }
}

/** Two faint concentric rings in the header's end corner (same look as the main cart header). */
private fun DrawScope.drawCornerRings(color: Color) {
    val endX = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width
    val center = Offset(endX, size.height * 0.1f)
    drawCircle(color = color, radius = size.height * 1.1f, center = center)
    drawCircle(color = color, radius = size.height * 0.7f, center = center)
}

@Composable
private fun ReadOnlyBadge(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colorScheme.secondary.copy(alpha = PILL_CONTAINER_ALPHA))
            .border(dimens.borderWidth, colorScheme.secondary.copy(alpha = PILL_BORDER_ALPHA), CircleShape)
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Icon(
            imageVector = AppIcons.Lock,
            contentDescription = null,
            tint = colorScheme.secondary,
            modifier = Modifier.size(dimens.iconSizeExtraSmall),
        )
        Text(
            text = stringResource(R.string.feature_cart_api_read_only_badge),
            style = LocalAppTypography.current.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colorScheme.secondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * One read-only line of another vendor: a seller avatar (first letter of the seller's name with a
 * small lock on its corner), name/quantity, a "registered by" chip and the price.
 * No card chrome (a middle/bottom segment of the cart card). A faint tint and a thin accent bar at
 * the start edge (RTL-aware) tell it apart from editable rows.
 */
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

    val formattedQty = remember(item.quantity) { item.quantity.stripTrailingZeros().toPlainString() }
    val effectiveSalePrice = remember(item.onSalePrice, item.quantity) {
        item.onSalePrice?.takeIf { it.signum() > 0 }?.multiply(item.quantity)
    }
    val tint = colorScheme.secondary.copy(alpha = ROW_TINT_ALPHA)
    val accent = colorScheme.secondary.copy(alpha = ACCENT_BAR_ALPHA)
    val barWidth = dimens.borderWidth * 3

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tint)
            .drawBehind {
                val w = barWidth.toPx()
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                drawRect(color = accent, topLeft = Offset(x, 0f), size = Size(w, size.height))
            }
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall * 1.5f),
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
                SellerAvatar(sellerName = item.sellerName)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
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

                    SellerChip(sellerName = item.sellerName)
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

/** Round avatar with the seller's initial and a small lock badge on its bottom-end corner. */
@Composable
private fun SellerAvatar(
    sellerName: String,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    val initial = remember(sellerName) {
        val trimmed = sellerName.trim()
        if (trimmed.isEmpty()) "?" else String(Character.toChars(trimmed.codePointAt(0)))
    }
    val brush = remember(colorScheme.secondary) {
        Brush.linearGradient(
            listOf(
                colorScheme.secondary.copy(alpha = AVATAR_START_ALPHA),
                colorScheme.secondary.copy(alpha = AVATAR_END_ALPHA),
            ),
        )
    }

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
                    dimens.borderWidth,
                    colorScheme.secondary.copy(alpha = AVATAR_BORDER_ALPHA),
                    CircleShape,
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
                .offset(x = 3.dp, y = 3.dp)
                .size(LockBadgeSize)
                .clip(CircleShape)
                .background(colorScheme.surface)
                .border(dimens.borderWidth, colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(LockBadgeIconSize),
            )
        }
    }
}

/** Small pill: "registered by <seller>". */
@Composable
private fun SellerChip(
    sellerName: String,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(colorScheme.secondary.copy(alpha = SELLER_CHIP_ALPHA))
            .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingExtraSmall / 2),
    ) {
        Text(
            text = stringResource(R.string.feature_cart_api_registered_by_vendor, sellerName),
            style = LocalAppTypography.current.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun rememberLocalizedInt(value: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(value, locale) {
        NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }.format(value)
    }
}
