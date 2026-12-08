package com.kyansoftco.instore.ordering.feature.cart.impl.component


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import java.math.BigDecimal

private const val CART_HEADER_KEY = "cart_header"
private const val CART_HEADER_CONTENT_TYPE = "cart_header"
private const val CART_ITEM_CONTENT_TYPE = "cart_item"
private const val DIVIDER_ALPHA = 0.6f

/** Divider drawn at the bottom of a segment. */
private enum class SegmentDivider { None, Inset, Full }

/**
 * The editable cart as ONE card made of lazy-list items: the header (top segment) followed by one
 * row per line (middle segments, the last one is the bottom segment).
 *
 * The items must touch each other, so the host LazyColumn must have NO spacing between items
 * (no `verticalArrangement = spacedBy(...)`); add spacing between *sections* explicitly.
 *
 * Nothing is added when [items] is empty (no header either). Rows are keyed by `itemId`, which is
 * unique among the operator's own lines.
 *
 * @param itemCount value for the header badge (see [CartCardHeader]).
 * @param canReset whether the header shows the reset button.
 * @param createdDateFor / [updatedDateFor] optional per-row labels shown at the bottom of a row.
 */
fun LazyListScope.editableCartSection(
    items: List<CartLineItem>,
    itemCount: BigDecimal,
    canReset: Boolean,
    onResetClick: () -> Unit,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    createdDateFor: (CartLineItem) -> String? = { null },
    updatedDateFor: (CartLineItem) -> String? = { null },
) {
    if (items.isEmpty()) return

    item(key = CART_HEADER_KEY, contentType = CART_HEADER_CONTENT_TYPE) {
        CartCardSegment(
            segment = KyanCardSegment.Top,
            divider = SegmentDivider.Full,
        ) {
            CartCardHeader(
                itemCount = itemCount,
                canReset = canReset,
                onResetClick = onResetClick,
            )
        }
    }

    itemsIndexed(
        items = items,
        key = { _, line -> line.itemId },
        contentType = { _, _ -> CART_ITEM_CONTENT_TYPE },
    ) { index, line ->
        val isLast = index == items.lastIndex

        CartCardSegment(
            segment = if (isLast) KyanCardSegment.Bottom else KyanCardSegment.Middle,
            divider = if (isLast) SegmentDivider.None else SegmentDivider.Inset,
        ) {
            EditableCartItemRow(
                item = line,
                onIncrement = onIncrement,
                onDecrement = onDecrement,
                createdDateLabel = createdDateFor(line),
                updatedDateLabel = updatedDateFor(line),
            )
        }
    }
}

@Composable
private fun CartCardSegment(
    segment: KyanCardSegment,
    divider: SegmentDivider,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val dimens = LocalAppDimensions.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .kyanCardSegment(segment),
    ) {
        content()

        when (divider) {
            SegmentDivider.None -> Unit

            SegmentDivider.Inset -> CartSoftDivider(
                modifier = Modifier.padding(horizontal = dimens.paddingMedium),
            )

            SegmentDivider.Full -> HorizontalDivider(
                thickness = dimens.borderWidth,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA),
            )
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

private fun previewLine(
    itemId: Long,
    name: String,
    quantity: Int,
    source: CartItemSource,
    permanentPrice: String,
    onSalePrice: String? = null,
    localUpdatedAt: Long? = null,
) = CartLineItem(
    itemId = itemId,
    barcode = "62601234$itemId",
    itemName = name,
    imageUrl = null,
    consumerPrice = BigDecimal(permanentPrice),
    permanentPrice = BigDecimal(permanentPrice),
    onSalePrice = onSalePrice?.let(::BigDecimal),
    onSalePriceEndDate = onSalePrice?.let { "2026-12-31T00:00:00" },
    shouldShowPrice = true,
    quantity = BigDecimal(quantity),
    isEditable = true,
    source = source,
    sellerName = "باجه ۱",
    serverUpdatedAt = if (source == CartItemSource.SERVER) 1_764_500_000_000L else null,
    localUpdatedAt = localUpdatedAt,
)

private val PreviewLines = listOf(
    previewLine(1, "کفش ورزشی پیاده‌روی مدل آرتا", 2, CartItemSource.SERVER, "135000000", "115000000"),
    previewLine(2, "آب معدنی دماوند", 2, CartItemSource.LOCAL, "500000", "475000", localUpdatedAt = 1_764_580_000_000L),
    previewLine(3, "یخچال فریزر ساید ۳۲ فوت", 1, CartItemSource.SERVER, "640000000", localUpdatedAt = 1_764_590_000_000L),
)

@Composable
private fun SectionPreviewContainer(lines: List<CartLineItem>) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            LazyColumn(
                modifier = Modifier
                    .height(640.dp)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(KyanTheme.dimens.paddingMedium),
            ) {
                editableCartSection(
                    items = lines,
                    itemCount = lines.fold(BigDecimal.ZERO) { acc, line -> acc.add(line.quantity) },
                    canReset = true,
                    onResetClick = {},
                    onIncrement = {},
                    onDecrement = {},
                )
            }
        }
    }
}

/** سه کالا: بالا (هدر)، وسط‌ها و پایین، همه یک کارت. */
@DevicePreviews
@Composable
private fun EditableCartSectionPreview() = SectionPreviewContainer(lines = PreviewLines)

/** فقط یک کالا: هدر + یک ردیف. */
@DevicePreviews
@Composable
private fun EditableCartSectionSingleItemPreview() = SectionPreviewContainer(lines = PreviewLines.take(1))