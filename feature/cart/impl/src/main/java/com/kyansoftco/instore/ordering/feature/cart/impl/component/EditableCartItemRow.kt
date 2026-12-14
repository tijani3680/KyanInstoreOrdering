package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanQuantitySelector
import com.kyansoftco.instore.ordering.core.designsystem.component.cardSegment
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.KyanBarcodeTag
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.PreviewServerLine
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

private const val PREVIOUS_SERVER_GRADIENT_START_ALPHA = 0.12f
private const val PREVIOUS_SERVER_GRADIENT_END_ALPHA = 0.02f
private const val DIVIDER_ALPHA = 0.55f

// Thin bar on the start edge that shows the status at a glance (none for newly added local lines).
private const val STATUS_ACCENT_ALPHA = 0.55f
private const val STATUS_ACCENT_WIDTH_FACTOR = 3

// Badge proportions, relative to the theme's dimens.
private const val BADGE_DOT_FACTOR = 1.5f

// Delete & Restore buttons
private const val DELETE_CONTAINER_ALPHA = 0.45f
private const val DELETE_BORDER_ALPHA = 0.22f
private const val RESTORE_CONTAINER_ALPHA = 0.14f
private const val RESTORE_BORDER_ALPHA = 0.28f

// Deleted row
private const val DELETED_TINT_ALPHA = 0.05f
private const val DELETED_CONTENT_ALPHA = 0.55f

private enum class CartItemStatus { NewLocal, ModifiedServer, Server, Deleted }

/** Everything that depends only on a line's status and the color scheme; built once per (status, scheme). */
@Immutable
private class StatusStyle(
    @param:StringRes val labelRes: Int,
    val badgeContainer: Color,
    val badgeContent: Color,
    val background: Brush,
    val accent: Color?,
)

/**
 * One editable line of the cart, laid out compactly in just two blocks (plus optional dates):
 *
 * 1. Header: a text column (item name on top; status badge and barcode tag on one line below it)
 *    with the delete button — or the icon-only restore button in the exact same slot when
 *    deleted — centered at the end. The badge and barcode wrap onto two lines only if they
 *    don't fit side by side (very narrow screens).
 * 2. Controls: quantity selector (when active) and the price, side by side; if the price doesn't
 *    fit next to the selector it drops below it, aligned to the end.
 * 3. Optional created / updated dates.
 *
 * A deleted line dims its name, barcode and price.
 */
@Composable
fun EditableCartItemRow(
    item: CartLineItem,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onRestore: (Long) -> Unit,
    modifier: Modifier = Modifier,
    createdDateLabel: String? = null,
    updatedDateLabel: String? = null,
) {
    val dimens = LocalAppDimensions.current

    val status = item.toStatus()
    val isDeleted = status == CartItemStatus.Deleted
    val style = rememberStatusStyle(status)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusDecoration(
                background = style.background,
                accent = style.accent,
                accentWidth = dimens.borderWidth * STATUS_ACCENT_WIDTH_FACTOR,
            )
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall,
            ),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        CartItemHeader(
            name = item.itemName,
            barcode = item.barcode,
            style = style,
            isDeleted = isDeleted,
            onDeleteClick = { onDelete(item.itemId) },
            onRestoreClick = { onRestore(item.itemId) },
        )

        CartItemControls(
            item = item,
            isDeleted = isDeleted,
            onIncrement = { onIncrement(item.itemId) },
            onDecrement = { onDecrement(item.itemId) },
            modifier = if (isDeleted) Modifier.alpha(DELETED_CONTENT_ALPHA) else Modifier,
        )

        CartItemDates(
            createdDateLabel = createdDateLabel,
            updatedDateLabel = updatedDateLabel,
        )
    }
}

// =============================================================================
// STATUS
// =============================================================================

private fun CartLineItem.toStatus(): CartItemStatus = when {
    isDeleted -> CartItemStatus.Deleted
    source == CartItemSource.LOCAL && localUpdatedAt != null -> CartItemStatus.NewLocal
    source == CartItemSource.SERVER && localUpdatedAt != null -> CartItemStatus.ModifiedServer
    else -> CartItemStatus.Server
}

@Composable
private fun rememberStatusStyle(status: CartItemStatus): StatusStyle {
    val colorScheme = MaterialTheme.colorScheme
    return remember(status, colorScheme) { status.toStyle(colorScheme) }
}

private fun CartItemStatus.toStyle(colorScheme: ColorScheme): StatusStyle = when (this) {
    // Distinct neutral surface for the operator's newly added lines; no accent bar.
    CartItemStatus.NewLocal -> StatusStyle(
        labelRes = R.string.feature_cart_api_badge_new_now,
        badgeContainer = colorScheme.primaryContainer,
        badgeContent = colorScheme.onPrimaryContainer,
        background = SolidColor(colorScheme.surfaceContainerLowest),
        accent = null,
    )

    CartItemStatus.ModifiedServer -> StatusStyle(
        labelRes = R.string.feature_cart_api_badge_server_edited,
        badgeContainer = colorScheme.secondaryContainer,
        badgeContent = colorScheme.onSecondaryContainer,
        background = serverBackground(colorScheme),
        accent = colorScheme.secondary.copy(alpha = STATUS_ACCENT_ALPHA),
    )

    CartItemStatus.Server -> StatusStyle(
        labelRes = R.string.feature_cart_api_badge_server,
        badgeContainer = colorScheme.surfaceContainerHigh,
        badgeContent = colorScheme.onSurfaceVariant,
        background = serverBackground(colorScheme),
        accent = colorScheme.primary.copy(alpha = STATUS_ACCENT_ALPHA),
    )

    CartItemStatus.Deleted -> StatusStyle(
        labelRes = R.string.feature_cart_api_badge_deleted,
        badgeContainer = colorScheme.errorContainer,
        badgeContent = colorScheme.onErrorContainer,
        background = SolidColor(colorScheme.error.copy(alpha = DELETED_TINT_ALPHA)),
        accent = colorScheme.error.copy(alpha = STATUS_ACCENT_ALPHA),
    )
}

/** Soft primary wash used for lines that already exist on the server. */
private fun serverBackground(colorScheme: ColorScheme): Brush = Brush.horizontalGradient(
    listOf(
        colorScheme.primary.copy(alpha = PREVIOUS_SERVER_GRADIENT_START_ALPHA),
        colorScheme.primary.copy(alpha = PREVIOUS_SERVER_GRADIENT_END_ALPHA),
    ),
)

/**
 * Draws the row background and, when [accent] is set, a thin bar on the start edge
 * (right in RTL, left in LTR) in one pass.
 */
private fun Modifier.statusDecoration(
    background: Brush,
    accent: Color?,
    accentWidth: Dp,
): Modifier = drawBehind {
    drawRect(brush = background)
    if (accent != null) {
        val barWidth = accentWidth.toPx()
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - barWidth else 0f
        drawRect(color = accent, topLeft = Offset(x, 0f), size = Size(barWidth, size.height))
    }
}

// =============================================================================
// ROW PARTS
// =============================================================================

/**
 * Name (full width of the text column, marquee when too long; struck through when deleted) with the
 * status badge and barcode tag on one line below it; the action button sits at the end, centered.
 */
@Composable
private fun CartItemHeader(
    name: String,
    barcode: String?,
    style: StatusStyle,
    isDeleted: Boolean,
    onDeleteClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            CartItemName(name = name, isDeleted = isDeleted)

            CartItemMeta(
                style = style,
                barcode = barcode,
                isDeleted = isDeleted,
            )
        }

        if (isDeleted) {
            RestoreItemButton(onClick = onRestoreClick)
        } else {
            DeleteItemButton(onClick = onDeleteClick)
        }
    }
}

@Composable
private fun CartItemName(
    name: String,
    isDeleted: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val baseStyle = LocalAppTypography.current.titleSmall
    val nameStyle = remember(baseStyle, isDeleted) {
        if (isDeleted) baseStyle.copy(textDecoration = TextDecoration.LineThrough) else baseStyle
    }

    KyanMarqueeText(
        text = name,
        style = nameStyle,
        fontWeight = FontWeight.Bold,
        color = if (isDeleted) colorScheme.onSurfaceVariant else colorScheme.onSurface,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Status badge with the barcode tag next to it; wraps below the badge only when there is no room. */
@Composable
private fun CartItemMeta(
    style: StatusStyle,
    barcode: String?,
    isDeleted: Boolean,
    modifier: Modifier = Modifier,
) {
    val badge = @Composable {
        StatusBadge(
            text = stringResource(style.labelRes),
            containerColor = style.badgeContainer,
            contentColor = style.badgeContent,
        )
    }

    if (barcode.isNullOrBlank()) {
        Box(modifier = modifier) { badge() }
    } else {
        AdaptiveTwoSlotLayout(
            spacing = LocalAppDimensions.current.paddingSmall,
            trailingAtEnd = false,
            modifier = modifier,
            leading = badge,
            trailing = {
                Box(modifier = if (isDeleted) Modifier.alpha(DELETED_CONTENT_ALPHA) else Modifier) {
                    KyanBarcodeTag(barcode = barcode)
                }
            },
        )
    }
}

/**
 * Quantity selector (hidden when the line is deleted) at the start and the price at the end.
 * If the price doesn't fit beside the selector, it moves below it (see [AdaptiveTwoSlotLayout]).
 */
@Composable
private fun CartItemControls(
    item: CartLineItem,
    isDeleted: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveTwoSlotLayout(
        spacing = LocalAppDimensions.current.paddingSmall,
        hasLeading = !isDeleted,
        modifier = modifier,
        leading = {
            KyanQuantitySelector(
                quantity = item.quantity,
                onIncrease = onIncrement,
                onDecrease = onDecrement,
            )
        },
        trailing = { CartItemPrice(item = item) },
    )
}

/**
 * Two-slot layout: [leading] at the start and [trailing] on the same line when both fit
 * (at the end of the line, or right after [leading] when [trailingAtEnd] is false);
 * otherwise [trailing] drops to its own line below.
 *
 * Both slots are measured once at their natural size (no intrinsics, no subcomposition), which makes
 * this much cheaper than BoxWithConstraints inside a list. [leading] is optional ([hasLeading]).
 */
@Composable
private fun AdaptiveTwoSlotLayout(
    spacing: Dp,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    hasLeading: Boolean = true,
    trailingAtEnd: Boolean = true,
) {
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            if (hasLeading) leading()
            trailing()
        },
    ) { measurables, constraints ->
        val containerWidth = constraints.maxWidth
        val gap = spacing.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)

        val leadingPlaceable = if (hasLeading) measurables.first().measure(loose) else null
        val trailingPlaceable = measurables.last().measure(loose)

        val leadingWidth = leadingPlaceable?.width ?: 0
        val leadingHeight = leadingPlaceable?.height ?: 0
        val sideBySide = leadingPlaceable == null ||
            leadingWidth + gap + trailingPlaceable.width <= containerWidth

        val height = if (sideBySide) {
            maxOf(leadingHeight, trailingPlaceable.height)
        } else {
            leadingHeight + gap + trailingPlaceable.height
        }

        layout(containerWidth, height) {
            // placeRelative mirrors automatically in RTL.
            val endX = containerWidth - trailingPlaceable.width
            if (sideBySide) {
                leadingPlaceable?.placeRelative(0, (height - leadingHeight) / 2)
                val trailingX = if (trailingAtEnd) endX else leadingWidth + gap
                trailingPlaceable.placeRelative(trailingX, (height - trailingPlaceable.height) / 2)
            } else {
                leadingPlaceable.placeRelative(0, 0)
                trailingPlaceable.placeRelative(if (trailingAtEnd) endX else 0, leadingHeight + gap)
            }
        }
    }
}

@Composable
private fun CartItemDates(
    createdDateLabel: String?,
    updatedDateLabel: String?,
    modifier: Modifier = Modifier,
) {
    if (createdDateLabel == null && updatedDateLabel == null) return

    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = LocalAppTypography.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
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

// =============================================================================
// BUTTONS
// =============================================================================

@Composable
private fun ActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
) {
    val dimens = LocalAppDimensions.current

    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(dimens.borderWidth, borderColor),
        modifier = modifier.size(dimens.minTouchTargetSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }
    }
}

/** Soft-red round trash button at the end of the header, as big as the touch target. */
@Composable
private fun DeleteItemButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    ActionIconButton(
        icon = AppIcons.DeleteOutline,
        contentDescription = stringResource(R.string.feature_cart_api_delete_item),
        containerColor = colorScheme.errorContainer.copy(alpha = DELETE_CONTAINER_ALPHA),
        contentColor = colorScheme.error,
        borderColor = colorScheme.error.copy(alpha = DELETE_BORDER_ALPHA),
        onClick = onClick,
        modifier = modifier,
    )
}

/** Icon-only round restore button that takes the exact slot of [DeleteItemButton] when a line is soft-deleted. */
@Composable
private fun RestoreItemButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    ActionIconButton(
        icon = AppIcons.Refresh,
        contentDescription = stringResource(R.string.feature_cart_api_restore_item),
        containerColor = colorScheme.primary.copy(alpha = RESTORE_CONTAINER_ALPHA),
        contentColor = colorScheme.primary,
        borderColor = colorScheme.primary.copy(alpha = RESTORE_BORDER_ALPHA),
        onClick = onClick,
        modifier = modifier,
    )
}

// =============================================================================
// PRICE, DIVIDER, BADGE
// =============================================================================

@Composable
private fun CartItemPrice(
    item: CartLineItem,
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
        // Only needed (and computed) when the price is actually shown.
        val effectiveSalePrice = remember(item.onSalePrice, item.quantity) {
            item.onSalePrice?.takeIf { it.signum() > 0 }?.multiply(item.quantity)
        }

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

/** Pill with a small colored dot and the status text (one line, ellipsized when too long). */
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
        Row(
            modifier = Modifier.padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingExtraSmall,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.paddingExtraSmall * BADGE_DOT_FACTOR)
                    .background(contentColor, CircleShape),
            )
            Text(
                text = text,
                style = LocalAppTypography.current.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun RowPreviewContainer(
    item: CartLineItem,
    modifier: Modifier = Modifier,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(KyanTheme.dimens.paddingMedium),
            ) {
                Column(modifier = Modifier.cardSegment(KyanCardSegment.Single)) {
                    EditableCartItemRow(
                        item = item,
                        onIncrement = {},
                        onDecrement = {},
                        onDelete = {},
                        onRestore = {},
                        createdDateLabel = "ثبت: 1405/09/12 - 14:30",
                        updatedDateLabel = "آخرین تغییر: 1405/09/13 - 09:10",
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
            localUpdatedAt = 1_764_580_000_000L,
            workerId = 1L,
            workerName = "باجه ۱",
            taxPercent = BigDecimal.ZERO,
            chargePercent = BigDecimal.ZERO,
            overallTaxAmount = BigDecimal.ZERO,
        ),
    )
}

@DevicePreviews
@Composable
private fun EditableCartItemRowServerEditedPreview() {
    RowPreviewContainer(
        item = PreviewServerLine.copy(
            quantity = BigDecimal(3),
            localUpdatedAt = 1_764_580_000_000L,
        ),
    )
}

@DevicePreviews
@Composable
private fun EditableCartItemRowDeletedPreview() {
    RowPreviewContainer(
        item = PreviewServerLine.copy(
            isDeleted = true,
            localUpdatedAt = 1_764_580_000_000L,
        ),
    )
}

/** Worst case for narrow screens: long name, discount, big quantity and a big price. */
@DevicePreviews
@Composable
private fun EditableCartItemRowLongContentPreview() {
    RowPreviewContainer(
        item = PreviewServerLine.copy(
            itemName = "یخچال فریزر ساید ۳۲ فوت اینورتر با قابلیت یخ‌ساز اتوماتیک و آبسردکن",
            quantity = BigDecimal(12),
            onSalePrice = BigDecimal("580000000"),
            onSalePriceEndDate = "2026-12-25T00:00:00",
        ),
    )
}

/** Very narrow width: badge/barcode and price wrap onto their own lines instead of overflowing. */
@DevicePreviews
@Composable
private fun EditableCartItemRowNarrowPreview() {
    RowPreviewContainer(
        modifier = Modifier.width(260.dp),
        item = PreviewServerLine.copy(
            quantity = BigDecimal(12),
            onSalePrice = BigDecimal("580000000"),
            onSalePriceEndDate = "2026-12-25T00:00:00",
        ),
    )
}
