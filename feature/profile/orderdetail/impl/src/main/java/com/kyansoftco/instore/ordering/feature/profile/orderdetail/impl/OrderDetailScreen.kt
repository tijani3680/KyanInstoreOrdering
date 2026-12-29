package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeMode
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.model.OrderDetailsLine
import com.kyansoftco.instore.ordering.core.ui.KyanErrorState
import com.kyansoftco.instore.ordering.core.ui.KyanLabeledDashedRow
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter
import com.kyansoftco.instore.ordering.core.ui.util.toCleanString
import java.math.BigDecimal
import kotlinx.coroutines.launch

private const val BORDER_ALPHA = 0.5f
private const val TINT_ALPHA = 0.08f
private const val LOADING_MIN_HEIGHT_RATIO = 0.3f

// Soft tints shared by pills, icon circles and the quantity tile.
private const val PILL_TINT_ALPHA = 0.12f
private const val ICON_TINT_ALPHA = 0.14f
private const val STATUS_BORDER_ALPHA = 0.25f
private const val QUANTITY_BORDER_ALPHA = 0.3f

// =============================================================================
// FORMATTING
// =============================================================================

/** تاریخ شمسی از epoch millis با مبدل مشترک پروژه. */
private fun formatDateTime(millis: Long): String = JalaliCalendarConverter.formatJalaliTimestamp(millis)

// =============================================================================
// SCREEN
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val dimens = KyanTheme.dimens
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()
    val loadingMinHeight = with(LocalDensity.current) {
        (LocalWindowInfo.current.containerSize.height * LOADING_MIN_HEIGHT_RATIO).toDp()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = dimens.maxBottomSheetWidth,
        containerColor = KyanTheme.colors.surface,
        shape = RoundedCornerShape(
            topStart = dimens.radiusExtraLarge,
            topEnd = dimens.radiusExtraLarge,
        ),
        modifier = modifier,
    ) {
        RtlContent {
            BaseScreen(
                viewModel = viewModel,
                handleEffect = { effect ->
                    when (effect) {
                        is OrderDetailEffect.ShowError -> {
                            scope.launch { messageHostState.showError(effect.message) }
                        }

                        OrderDetailEffect.CloseSheet -> onDismiss()
                    }
                },
                onStart = { emit -> emit(OrderDetailAction.LoadOrderDetail(orderId)) },
            ) { state, emit, _ ->
                val uiState = state as? OrderDetailState.ShowOrderDetail ?: return@BaseScreen
                val detail = uiState.detail

                when {
                    uiState.isLoading -> LoadingContent(minHeight = loadingMinHeight)

                    uiState.isError || detail == null -> ErrorContent(
                        padding = dimens.paddingLarge,
                        onRetry = { emit(OrderDetailAction.LoadOrderDetail(orderId)) },
                    )

                    else -> OrderDetailSheetContent(
                        detail = detail,
                        onCloseClick = { emit(OrderDetailAction.CloseClicked) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingContent(minHeight: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        contentAlignment = Alignment.Center,
    ) {
        KyanCircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(padding: Dp, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        KyanErrorState(onRetryClick = onRetry)
    }
}

@Composable
private fun OrderDetailSheetContent(detail: OrderDetails, onCloseClick: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val ownLines = remember(detail) { detail.ownLines }
    val otherLines = remember(detail) { detail.otherSellersLines }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingLarge)
                .padding(bottom = dimens.paddingExtraLarge),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            OrderDetailHeader(detail.orderId, onCloseClick)
            OrderStatusCard(detail.stepType, detail.isEditable)
            OrderCustomerCard(detail)

            if (ownLines.isNotEmpty()) {
                OrderItemsGroup(
                    title = stringResource(R.string.feature_profile_orderdetail_impl_my_items_title),
                    badgeText = stringResource(
                        if (detail.isEditable) {
                            R.string.feature_profile_orderdetail_impl_badge_editable
                        } else {
                            R.string.feature_profile_orderdetail_impl_badge_read_only
                        },
                    ),
                    lines = ownLines,
                    accent = KyanTheme.colors.primary,
                )
            }

            if (otherLines.isNotEmpty()) {
                OrderItemsGroup(
                    title = stringResource(R.string.feature_profile_orderdetail_impl_other_items_title),
                    badgeText = stringResource(R.string.feature_profile_orderdetail_impl_badge_read_only),
                    lines = otherLines,
                    accent = KyanTheme.colors.onSurfaceVariant,
                    showWorker = true,
                )
            }

            OrderFinancialSummaryCard(detail)
        }
    }
}

// =============================================================================
// HEADER, STATUS, CUSTOMER
// =============================================================================

@Composable
private fun OrderDetailHeader(orderCode: String?, onCloseClick: () -> Unit) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            Text(
                text = stringResource(R.string.feature_profile_orderdetail_impl_title),
                style = KyanTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
            orderCode?.takeIf { it.isNotBlank() }?.let { code ->
                Pill(containerColor = colors.primary.copy(alpha = PILL_TINT_ALPHA)) {
                    OrderMarqueeText(
                        text = code,
                        style = KyanTheme.typography.labelMedium,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Surface(
            onClick = onCloseClick,
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurfaceVariant,
            modifier = Modifier.size(dimens.minTouchTargetSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = stringResource(R.string.feature_profile_orderdetail_impl_close),
                    modifier = Modifier.size(dimens.iconSizeExtraSmall),
                )
            }
        }
    }
}

@Immutable
private class OrderStatusStyle(
    @param:StringRes val titleRes: Int,
    val icon: ImageVector,
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

@Composable
private fun CustomOrderStepType.rememberStyle(): OrderStatusStyle? {
    val stepType = this
    val extended = KyanTheme.extendedColors

    return remember(stepType, extended) {
        when (stepType) {
            CustomOrderStepType.BOOKED -> with(extended.messageWarning) {
                OrderStatusStyle(
                    titleRes = R.string.feature_profile_orderdetail_impl_status_booked,
                    icon = AppIcons.Schedule,
                    accent = accent,
                    container = container,
                    onContainer = onContainer,
                )
            }

            CustomOrderStepType.FULFILLED -> with(extended.messageSuccess) {
                OrderStatusStyle(
                    titleRes = R.string.feature_profile_orderdetail_impl_status_fulfilled,
                    icon = AppIcons.Check,
                    accent = accent,
                    container = container,
                    onContainer = onContainer,
                )
            }

            CustomOrderStepType.PAYING -> with(extended.messageInfo) {
                OrderStatusStyle(
                    titleRes = R.string.feature_profile_orderdetail_impl_status_paying,
                    icon = AppIcons.Autorenew,
                    accent = accent,
                    container = container,
                    onContainer = onContainer,
                )
            }

            CustomOrderStepType.CANCELED -> with(extended.messageError) {
                OrderStatusStyle(
                    titleRes = R.string.feature_profile_orderdetail_impl_status_cancel,
                    icon = AppIcons.Cancel,
                    accent = accent,
                    container = container,
                    onContainer = onContainer,
                )
            }

            else -> null
        }
    }
}

@Composable
private fun OrderStatusCard(stepType: CustomOrderStepType, isEditable: Boolean) {
    val dimens = KyanTheme.dimens
    val shape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val style = stepType.rememberStyle() ?: return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(style.container)
            .border(dimens.borderWidth, style.accent.copy(alpha = STATUS_BORDER_ALPHA), shape)
            .padding(dimens.paddingMedium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Box(
            modifier = Modifier
                .size(dimens.iconTileSize)
                .clip(CircleShape)
                .background(style.accent.copy(alpha = ICON_TINT_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.accent,
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
        ) {
            Text(
                text = stringResource(style.titleRes),
                style = KyanTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = style.onContainer,
            )
            Text(
                text = stringResource(
                    if (isEditable) {
                        R.string.feature_profile_orderdetail_impl_status_editable_description
                    } else {
                        R.string.feature_profile_orderdetail_impl_status_read_only_description
                    },
                ),
                style = KyanTheme.typography.bodySmall,
                color = style.onContainer,
            )
        }
    }
}

@Composable
private fun OrderCustomerCard(detail: OrderDetails) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val createdAtText = remember(detail.createdAt) { detail.createdAt?.let(::formatDateTime) }
    val lastUpdatedAtText = remember(detail.lastUpdatedAt) { detail.lastUpdatedAt?.let(::formatDateTime) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLarge),
        color = KyanTheme.extendedColors.cardWarm,
        border = BorderStroke(dimens.borderWidth, colors.outlineVariant.copy(alpha = BORDER_ALPHA)),
    ) {
        Column(
            modifier = Modifier.padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            InfoRow(
                label = stringResource(R.string.feature_profile_orderdetail_impl_customer_label),
                value = detail.customerName,
            )
            InfoRow(
                label = stringResource(R.string.feature_profile_orderdetail_impl_registrar_label),
                value = detail.registeredByName,
            )
            createdAtText?.let {
                InfoRow(
                    label = stringResource(R.string.feature_profile_orderdetail_impl_created_at_label),
                    value = it,
                )
            }
            lastUpdatedAtText?.let {
                InfoRow(
                    label = stringResource(R.string.feature_profile_orderdetail_impl_last_change_label),
                    value = it,
                )
            }
            detail.description?.takeIf { it.isNotBlank() }?.let { description ->
                Text(
                    text = stringResource(R.string.feature_profile_orderdetail_impl_description_label),
                    style = KyanTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = description,
                    style = KyanTheme.typography.bodySmall,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    KyanLabeledDashedRow(label = label) {
        OrderMarqueeText(
            text = value,
            style = KyanTheme.typography.bodySmall,
            color = KyanTheme.colors.onSurface,
        )
    }
}

// =============================================================================
// ITEMS
// =============================================================================

@Composable
private fun OrderItemsGroup(title: String, badgeText: String, lines: List<OrderDetailsLine>, accent: Color, showWorker: Boolean = false) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val shape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val dividerColor = colors.outlineVariant.copy(alpha = BORDER_ALPHA)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(dimens.borderWidth, accent.copy(alpha = BORDER_ALPHA), shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent.copy(alpha = TINT_ALPHA))
                .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            CountCircle(count = lines.size, accent = accent)

            OrderMarqueeText(
                text = title,
                style = KyanTheme.typography.titleSmall,
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )

            Pill(containerColor = accent.copy(alpha = PILL_TINT_ALPHA)) {
                Text(
                    text = badgeText,
                    style = KyanTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        lines.forEach { line ->
            HorizontalDivider(thickness = dimens.borderWidth, color = dividerColor)
            OrderLineRow(line = line, showWorker = showWorker, accent = accent)
        }
    }
}

@Composable
private fun OrderLineRow(line: OrderDetailsLine, showWorker: Boolean, accent: Color) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val typography = KyanTheme.typography
    val successColors = KyanTheme.extendedColors.messageSuccess
    val currency = stringResource(R.string.feature_profile_orderdetail_impl_currency_rial)

    val hasDiscount = line.discount.signum() > 0
    val updatedAtText = remember(line.lastUpdatedAt) { line.lastUpdatedAt?.let(::formatDateTime) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimens.paddingMedium),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            QuantityBadge(quantity = line.quantity, accent = accent)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            ) {
                OrderMarqueeText(
                    text = line.itemName,
                    style = typography.bodyMedium,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (showWorker) {
                    OrderMarqueeText(
                        text = stringResource(
                            R.string.feature_profile_orderdetail_impl_item_registered_by_format,
                            line.workerName,
                        ),
                        style = typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (updatedAtText != null) {
                    OrderMarqueeText(
                        text = stringResource(
                            R.string.feature_profile_orderdetail_impl_item_updated_format,
                            updatedAtText,
                        ),
                        style = typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (hasDiscount) {
                    Pill(containerColor = successColors.container) {
                        OrderMarqueeText(
                            text = stringResource(
                                R.string.feature_profile_orderdetail_impl_item_discount_format,
                                line.discount.toCleanString(),
                                currency,
                            ),
                            style = typography.labelMedium,
                            color = successColors.onContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            KyanPriceText(
                price = if (hasDiscount) line.lineAmount.add(line.discount) else line.lineAmount,
                discountedPrice = if (hasDiscount) line.lineAmount else null,
                currencyText = currency,
                textStyle = typography.titleSmall,
                originalTextStyle = typography.labelSmall,
                fontWeight = FontWeight.Bold,
                priceColor = colors.primary,
                currencyColor = colors.primary,
            )
        }
    }
}

@Composable
private fun QuantityBadge(quantity: BigDecimal, accent: Color, modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val shape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }
    val quantityText = remember(quantity) { quantity.toCleanString() }

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = dimens.iconTileSize, minHeight = dimens.iconTileSize)
            .clip(shape)
            .background(accent.copy(alpha = PILL_TINT_ALPHA))
            .border(dimens.borderWidth, accent.copy(alpha = QUANTITY_BORDER_ALPHA), shape)
            .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingExtraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = quantityText,
            style = typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = stringResource(R.string.feature_profile_orderdetail_impl_item_quantity_unit),
            style = typography.labelSmall,
            color = accent,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun OrderFinancialSummaryCard(detail: OrderDetails) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val typography = KyanTheme.typography
    val currency = stringResource(R.string.feature_profile_orderdetail_impl_currency_rial)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLarge),
        color = colors.surface,
        border = BorderStroke(dimens.borderWidth, colors.outlineVariant.copy(alpha = BORDER_ALPHA)),
    ) {
        Column(
            modifier = Modifier.padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            if (detail.totalDiscount.signum() > 0) {
                KyanLabeledDashedRow(
                    label = stringResource(R.string.feature_profile_orderdetail_impl_discount_label),
                ) {
                    KyanPriceText(
                        price = detail.totalDiscount,
                        currencyText = currency,
                        textStyle = typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        priceColor = KyanTheme.extendedColors.success,
                        currencyColor = KyanTheme.extendedColors.success,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(dimens.radiusMedium),
                color = colors.primary.copy(alpha = TINT_ALPHA),
            ) {
                KyanLabeledDashedRow(
                    label = stringResource(R.string.feature_profile_orderdetail_impl_total_label),
                    modifier = Modifier.padding(dimens.paddingMedium),
                ) {
                    KyanPriceText(
                        price = detail.totalAmount,
                        currencyText = currency,
                        textStyle = typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        priceColor = colors.primary,
                        currencyColor = colors.primary,
                    )
                }
            }
        }
    }
}

// =============================================================================
// SHARED
// =============================================================================

@Composable
private fun Pill(containerColor: Color, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val dimens = KyanTheme.dimens

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingExtraSmall),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun CountCircle(count: Int, accent: Color, modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = dimens.iconSizeSmall, minHeight = dimens.iconSizeSmall)
            .clip(CircleShape)
            .background(accent.copy(alpha = ICON_TINT_ALPHA))
            .padding(horizontal = dimens.paddingExtraSmall),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            style = KyanTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun OrderMarqueeText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, fontWeight: FontWeight? = null) {
    KyanMarqueeText(
        text = text,
        style = style,
        color = color,
        fontWeight = fontWeight,
        mode = KyanMarqueeMode.ScrollToEnd,
        modifier = modifier,
    )
}

// =============================================================================
// PREVIEWS
// =============================================================================

private fun previewDetail(): OrderDetails {
    val line = OrderDetailsLine(
        itemId = 1L,
        barcode = "6260000000001",
        itemName = "ماشین لباسشویی ۸ کیلویی",
        quantity = BigDecimal(2),
        unitPrice = BigDecimal("214000000"),
        discount = BigDecimal("4000000"),
        lineAmount = BigDecimal("424000000"),
        workerId = 1L,
        workerName = "رضا نوری",
        isOwnLine = true,
        lastUpdatedAt = 1_790_000_000_000L,
    )
    return OrderDetails(
        orderId = "1",
        externalCode = "1405-0241",
        stepType = CustomOrderStepType.BOOKED,
        customerId = null,
        customerName = "علی رضایی",
        description = null,
        registeredByName = "رضا نوری",
        createdAt = 1_790_000_000_000L,
        lastUpdatedAt = null,
        rowVersion = null,
        lines = listOf(
            line,
            line.copy(
                itemId = 2L,
                itemName = "یخچال فریزر ساید ۳۲ فوت اینورتر با قابلیت یخ‌ساز اتوماتیک و آبسردکن",
                quantity = BigDecimal(12),
                discount = BigDecimal.ZERO,
            ),
            line.copy(itemId = 3L, isOwnLine = false, workerName = "مهدی تقوی"),
        ),
        totalAmount = BigDecimal("420000000"),
        totalDiscount = BigDecimal("8000000"),
    )
}

@DevicePreviews
@Composable
private fun OrderDetailPreview() {
    KyanTheme {
        RtlContent {
            OrderDetailSheetContent(
                detail = previewDetail(),
                onCloseClick = {},
            )
        }
    }
}
