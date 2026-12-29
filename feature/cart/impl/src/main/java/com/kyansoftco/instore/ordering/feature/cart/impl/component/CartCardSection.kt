package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCardSegment
import com.kyansoftco.instore.ordering.core.designsystem.component.cardSegment
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.PreviewLines
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.PreviewVendorLines
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

private const val CART_HEADER_KEY = "cart_header"
private const val CART_HEADER_CONTENT_TYPE = "cart_header"
private const val CART_ITEM_CONTENT_TYPE = "cart_item"
private const val VENDOR_KEY_PREFIX = "vendor_"

// شفافیت‌ها (Alphas)
private const val DIVIDER_ALPHA = 0.6f
private const val SECTION_LINE_ALPHA = 0.45f
private const val SECTION_PILL_BG_ALPHA = 0.07f
private const val SECTION_PILL_BORDER_ALPHA = 0.18f
private const val SECTION_COUNT_BG_ALPHA = 0.14f

// ضرایب نسبی وابسته به ابعاد تم (بدون هاردکد)
private const val SEPARATOR_VERTICAL_PADDING_FACTOR = 1.5f
private const val SEPARATOR_ICON_TO_EXTRA_SMALL_RATIO = 0.85f
private const val COUNT_BADGE_TO_TOUCH_TARGET_RATIO = 0.45f
private const val COUNT_BADGE_HORIZONTAL_PADDING_FACTOR = 1.25f

// فرمت‌های تاریخ و ساعت
private const val JALALI_DATE_FORMAT = "%04d/%02d/%02d"
private const val TIME_FORMAT = "%02d:%02d"

/** Divider drawn at the bottom of a segment. */
private enum class SegmentDivider { None, Inset, Full, GroupBreak }

private data class GroupBreakConfig(val label: String, val icon: ImageVector, val tint: Color, val badgeCount: Int? = null)

fun LazyListScope.cartCardSection(
    editableItems: List<CartLineItem>,
    otherVendorItems: List<CartLineItem>,
    itemCount: BigDecimal,
    canReset: Boolean,
    canDeleteAll: Boolean,
    onResetClick: () -> Unit,
    onDeleteAllClick: () -> Unit,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onRestore: (Long) -> Unit,
    createdDateFor: (CartLineItem) -> String? = { line ->
        line.serverUpdatedAt?.let { millis ->
            "ثبت: ${formatJalaliDateTime(millis)}"
        }
    },
    updatedDateFor: (CartLineItem) -> String? = { line ->
        line.localUpdatedAt?.let { millis ->
            "آخرین تغییر: ${formatJalaliDateTime(millis)}"
        }
    },
) {
    if (editableItems.isEmpty() && otherVendorItems.isEmpty()) return

    val hasEditable = editableItems.isNotEmpty()
    val hasVendors = otherVendorItems.isNotEmpty()

    item(key = CART_HEADER_KEY, contentType = CART_HEADER_CONTENT_TYPE) {
        val showVendorsBreak = !hasEditable
        CartCardSegment(
            segment = KyanCardSegment.Top,
            divider = if (showVendorsBreak) SegmentDivider.GroupBreak else SegmentDivider.Full,
            groupBreak = if (showVendorsBreak) {
                vendorGroupBreak(
                    tint = MaterialTheme.colorScheme.secondary,
                    badgeCount = otherVendorItems.size,
                )
            } else {
                null
            },
        ) {
            CartCardHeader(
                itemCount = itemCount,
                canReset = canReset,
                canDeleteAll = canDeleteAll,
                onResetClick = onResetClick,
                onDeleteAllClick = onDeleteAllClick,
            )
        }
    }

    itemsIndexed(
        items = editableItems,
        key = { _, line -> line.itemId },
        contentType = { _, _ -> CART_ITEM_CONTENT_TYPE },
    ) { index, line ->
        val isLastEditable = index == editableItems.lastIndex
        val nextItem = editableItems.getOrNull(index + 1)

        // مرز بین آیتم‌های جدید لوکال و آیتم‌های ثبت‌شده قبلیِ خود اپراتور
        val isTransitionFromNewLocalToSaved =
            line.source == CartItemSource.LOCAL &&
                nextItem != null &&
                nextItem.source != CartItemSource.LOCAL

        val isCardEnd = isLastEditable && !hasVendors
        val showVendorsBreak = isLastEditable && hasVendors

        val divider = when {
            isCardEnd -> SegmentDivider.None
            showVendorsBreak || isTransitionFromNewLocalToSaved -> SegmentDivider.GroupBreak
            else -> SegmentDivider.Inset
        }

        val groupBreak = when {
            showVendorsBreak -> vendorGroupBreak(
                tint = MaterialTheme.colorScheme.secondary,
                badgeCount = otherVendorItems.size,
            )

            isTransitionFromNewLocalToSaved -> GroupBreakConfig(
                label = stringResource(R.string.feature_cart_api_badge_server),
                icon = AppIcons.History,
                tint = MaterialTheme.colorScheme.primary,
            )

            else -> null
        }

        CartCardSegment(
            segment = if (isCardEnd) KyanCardSegment.Bottom else KyanCardSegment.Middle,
            divider = divider,
            groupBreak = groupBreak,
        ) {
            EditableCartItemRow(
                item = line,
                onIncrement = onIncrement,
                onDecrement = onDecrement,
                onDelete = onDelete,
                onRestore = onRestore,
                createdDateLabel = createdDateFor(line),
                updatedDateLabel = updatedDateFor(line),
            )
        }
    }

    if (!hasVendors) return

    itemsIndexed(
        items = otherVendorItems,
        key = { _, line -> "$VENDOR_KEY_PREFIX${line.itemId}_${line.workerId}" },
        contentType = { _, _ -> CART_ITEM_CONTENT_TYPE },
    ) { index, line ->
        val isLast = index == otherVendorItems.lastIndex

        CartCardSegment(
            segment = if (isLast) KyanCardSegment.Bottom else KyanCardSegment.Middle,
            divider = if (isLast) SegmentDivider.None else SegmentDivider.Inset,
        ) {
            OtherVendorItemRow(
                item = line,
                createdDateLabel = createdDateFor(line),
                updatedDateLabel = null,
            )
        }
    }
}

@Composable
private fun vendorGroupBreak(tint: Color, badgeCount: Int): GroupBreakConfig = GroupBreakConfig(
    label = stringResource(R.string.feature_cart_api_other_vendors_title),
    icon = AppIcons.Group,
    tint = tint,
    badgeCount = badgeCount,
)

private fun formatJalaliDateTime(millis: Long): String {
    val zoned = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    val (jy, jm, jd) = JalaliCalendarConverter.toJalali(
        gYear = zoned.year,
        gMonth = zoned.monthValue,
        gDay = zoned.dayOfMonth,
    )
    val datePart = String.format(Locale.ENGLISH, JALALI_DATE_FORMAT, jy, jm, jd)
    val timePart = String.format(Locale.ENGLISH, TIME_FORMAT, zoned.hour, zoned.minute)
    return "$datePart - $timePart"
}

@Composable
private fun CartCardSegment(
    segment: KyanCardSegment,
    divider: SegmentDivider,
    modifier: Modifier = Modifier,
    groupBreak: GroupBreakConfig? = null,
    content: @Composable () -> Unit,
) {
    val dimens = LocalAppDimensions.current
    val fullDividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardSegment(segment),
    ) {
        content()

        when (divider) {
            SegmentDivider.None -> Unit

            SegmentDivider.Inset -> CartSoftDivider(
                modifier = Modifier.padding(horizontal = dimens.paddingMedium),
            )

            SegmentDivider.Full -> HorizontalDivider(
                thickness = dimens.borderWidth,
                color = fullDividerColor,
            )

            SegmentDivider.GroupBreak -> {
                if (groupBreak != null) {
                    SectionGroupSeparator(config = groupBreak)
                } else {
                    HorizontalDivider(
                        thickness = dimens.borderWidth,
                        color = fullDividerColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionGroupSeparator(config: GroupBreakConfig, modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    val lineColor = remember(config.tint) { config.tint.copy(alpha = SECTION_LINE_ALPHA) }
    val endLineColor = remember(config.tint) { config.tint.copy(alpha = DIVIDER_ALPHA) }
    val lineBrush = remember(lineColor, endLineColor) {
        Brush.horizontalGradient(listOf(Color.Transparent, lineColor, endLineColor))
    }
    val reversedLineBrush = remember(lineColor, endLineColor) {
        Brush.horizontalGradient(listOf(endLineColor, lineColor, Color.Transparent))
    }

    val iconSize = dimens.iconSizeExtraSmall * SEPARATOR_ICON_TO_EXTRA_SMALL_RATIO
    val badgeMinSize = dimens.minTouchTargetSize * COUNT_BADGE_TO_TOUCH_TARGET_RATIO
    val badgeHorizontalPadding = dimens.paddingExtraSmall * COUNT_BADGE_HORIZONTAL_PADDING_FACTOR
    val pillStartPadding = dimens.paddingSmall + dimens.paddingExtraSmall
    val pillEndPadding = if (config.badgeCount != null) dimens.paddingExtraSmall else pillStartPadding

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainerLow)
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingExtraSmall * SEPARATOR_VERTICAL_PADDING_FACTOR,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(dimens.borderWidth)
                .background(lineBrush),
        )

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(config.tint.copy(alpha = SECTION_PILL_BG_ALPHA))
                .border(
                    width = dimens.borderWidth,
                    color = config.tint.copy(alpha = SECTION_PILL_BORDER_ALPHA),
                    shape = CircleShape,
                )
                .padding(
                    start = pillStartPadding,
                    end = pillEndPadding,
                    top = dimens.paddingExtraSmall / 2,
                    bottom = dimens.paddingExtraSmall / 2,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            Icon(
                imageVector = config.icon,
                contentDescription = null,
                tint = config.tint,
                modifier = Modifier.size(iconSize),
            )
            Text(
                text = config.label,
                style = LocalAppTypography.current.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = config.tint,
                maxLines = 1,
                softWrap = false,
            )

            if (config.badgeCount != null) {
                val countText = rememberLocalizedCount(config.badgeCount)
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = badgeMinSize, minHeight = badgeMinSize)
                        .clip(CircleShape)
                        .background(config.tint.copy(alpha = SECTION_COUNT_BG_ALPHA))
                        .padding(horizontal = badgeHorizontalPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = countText,
                        style = LocalAppTypography.current.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = config.tint,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(dimens.borderWidth)
                .background(reversedLineBrush),
        )
    }
}

@Composable
private fun rememberLocalizedCount(value: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(value, locale) {
        NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }.format(value)
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun SectionPreviewContainer(lines: List<CartLineItem>, vendorLines: List<CartLineItem> = emptyList()) {
    val previewHeight = KyanTheme.dimens.maxContentWidth
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            LazyColumn(
                modifier = Modifier
                    .height(previewHeight)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(KyanTheme.dimens.paddingMedium),
            ) {
                cartCardSection(
                    editableItems = lines,
                    otherVendorItems = vendorLines,
                    itemCount = (lines + vendorLines)
                        .filter { !it.isDeleted }
                        .fold(BigDecimal.ZERO) { acc, line -> acc.add(line.quantity) },
                    canReset = true,
                    canDeleteAll = true,
                    onResetClick = {},
                    onDeleteAllClick = {},
                    onIncrement = {},
                    onDecrement = {},
                    onDelete = {},
                    onRestore = {},
                )
            }
        }
    }
}

@DevicePreviews
@Composable
private fun CartCardSectionPreview() = SectionPreviewContainer(PreviewLines, PreviewVendorLines)

@DevicePreviews
@Composable
private fun CartCardSectionSingleItemPreview() = SectionPreviewContainer(PreviewLines.take(1))

@DevicePreviews
@Composable
private fun CartCardSectionOnlyVendorsPreview() = SectionPreviewContainer(emptyList(), PreviewVendorLines)
