package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import android.icu.text.SimpleDateFormat
import android.icu.util.ULocale
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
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
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

private const val BORDER_ALPHA = 0.5f
private const val TINT_ALPHA = 0.08f
private const val LOADING_MIN_HEIGHT_RATIO = 0.3f

/** مبلغ‌ها با ارقام لاتین، هماهنگ با KyanPriceText. */
private fun formatNumber(value: BigDecimal): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

/** تاریخ شمسی از epoch millis. */
private fun formatDateTime(millis: Long): String =
    SimpleDateFormat("yyyy/MM/dd 'ساعت' HH:mm", ULocale("fa_IR@calendar=persian"))
        .format(Date(millis))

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
                    uiState.isLoading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = loadingMinHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        KyanCircularProgressIndicator()
                    }

                    uiState.isError || detail == null -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.paddingLarge),
                        contentAlignment = Alignment.Center,
                    ) {
                        KyanErrorState(
                            onRetryClick = { emit(OrderDetailAction.LoadOrderDetail(orderId)) },
                        )
                    }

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
private fun OrderDetailSheetContent(
    detail: OrderDetails,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            OrderDetailHeader(detail.externalCode, onCloseClick)
            OrderStatusCard(detail.stepType, detail.isEditable)
            OrderCustomerCard(detail)

            if (ownLines.isNotEmpty()) {
                OrderItemsGroup(
                    title = stringResource(R.string.feature_profile_orderdetail_impl_my_items_title),
                    badgeText = stringResource(
                        if (detail.isEditable) R.string.feature_profile_orderdetail_impl_badge_editable else R.string.feature_profile_orderdetail_impl_badge_read_only,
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
                    footerNote = stringResource(R.string.feature_profile_orderdetail_impl_other_items_note),
                )
            }

            OrderFinancialSummaryCard(detail)
        }
    }
}

@Composable
private fun OrderDetailHeader(orderCode: String?, onCloseClick: () -> Unit) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.feature_profile_orderdetail_impl_title),
                style = KyanTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
            orderCode?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    style = KyanTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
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

private class OrderStatusStyle(
    @param:StringRes val titleRes: Int,
    val colors: StatusColors,
    val icon: ImageVector,
)

private class StatusColors(val accent: Color, val container: Color, val onContainer: Color)

@Composable
private fun CustomOrderStepType.style(): OrderStatusStyle? {
    val extended = KyanTheme.extendedColors
    val info = with(extended.messageInfo) { StatusColors(accent, container, onContainer) }
    val warning = with(extended.messageWarning) { StatusColors(accent, container, onContainer) }
    val success = with(extended.messageSuccess) { StatusColors(accent, container, onContainer) }

    return when (this) {
        CustomOrderStepType.BOOKED -> OrderStatusStyle(
            R.string.feature_profile_orderdetail_impl_status_booked,
            warning,
            AppIcons.Schedule,
        )

        CustomOrderStepType.FULFILLED -> OrderStatusStyle(
            R.string.feature_profile_orderdetail_impl_status_fulfilled,
            success,
            AppIcons.Check,
        )

        CustomOrderStepType.PAYING -> OrderStatusStyle(
            R.string.feature_profile_orderdetail_impl_status_paying,
            info,
            AppIcons.Autorenew,
        )

        else -> null // در این پروژه استفاده نمی‌شوند
    }
}

@Composable
private fun OrderStatusCard(stepType: CustomOrderStepType, isEditable: Boolean) {
    val dimens = KyanTheme.dimens
    val style = stepType.style() ?: return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusLarge))
            .background(style.colors.container)
            .padding(dimens.paddingMedium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.colors.accent,
            modifier = Modifier.size(dimens.iconSizeSmall),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(style.titleRes),
                style = KyanTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = style.colors.onContainer,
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
                color = style.colors.onContainer,
            )
        }
    }
}

@Composable
private fun OrderCustomerCard(detail: OrderDetails) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLarge),
        color = KyanTheme.extendedColors.cardWarm,
    ) {
        Column(
            modifier = Modifier.padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Text(
                text = stringResource(R.string.feature_profile_orderdetail_impl_customer_label),
                style = KyanTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = detail.customerName,
                style = KyanTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = BORDER_ALPHA))
            InfoRow(
                stringResource(R.string.feature_profile_orderdetail_impl_registrar_label),
                detail.registeredByName,
            )
            detail.createdAt?.let {
                InfoRow(
                    stringResource(R.string.feature_profile_orderdetail_impl_created_at_label),
                    formatDateTime(it),
                )
            }
            detail.lastUpdatedAt?.let {
                InfoRow(
                    stringResource(R.string.feature_profile_orderdetail_impl_last_change_label),
                    formatDateTime(it),
                )
            }
            detail.description?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = stringResource(R.string.feature_profile_orderdetail_impl_description_label),
                    style = KyanTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(text = it, style = KyanTheme.typography.bodySmall, color = colors.onSurface)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    KyanLabeledDashedRow(label = label) {
        Text(
            text = value,
            style = KyanTheme.typography.bodySmall,
            color = KyanTheme.colors.onSurface,
        )
    }
}

@Composable
private fun OrderItemsGroup(
    title: String,
    badgeText: String,
    lines: List<OrderDetailsLine>,
    accent: Color,
    showWorker: Boolean = false,
    footerNote: String? = null,
) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val shape = RoundedCornerShape(dimens.radiusLarge)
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
        ) {
            Text(
                text = "$title (${lines.size})",
                style = KyanTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = badgeText,
                style = KyanTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
        }

        lines.forEach { line ->
            HorizontalDivider(thickness = dimens.borderWidth, color = dividerColor)
            OrderLineRow(line, showWorker)
        }

        footerNote?.let {
            HorizontalDivider(thickness = dimens.borderWidth, color = dividerColor)
            Text(
                text = it,
                style = KyanTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(dimens.paddingMedium),
            )
        }
    }
}

@Composable
private fun OrderLineRow(line: OrderDetailsLine, showWorker: Boolean) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val typography = KyanTheme.typography
    val currency = stringResource(R.string.feature_profile_orderdetail_impl_currency_rial)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimens.paddingMedium),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium)) {
            Text(
                text = line.itemName,
                style = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    R.string.feature_profile_orderdetail_impl_amount_with_currency,
                    formatNumber(line.lineAmount),
                    currency,
                ),
                style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
        }

        Text(
            text = stringResource(
                R.string.feature_profile_orderdetail_impl_item_quantity_price_format,
                formatNumber(line.quantity),
                formatNumber(line.unitPrice),
                currency,
            ),
            style = typography.bodySmall,
            color = colors.onSurfaceVariant,
        )

        if (line.discount.signum() > 0) {
            Text(
                text = stringResource(
                    R.string.feature_profile_orderdetail_impl_item_discount_format,
                    formatNumber(line.discount),
                    currency,
                ),
                style = typography.bodySmall,
                color = KyanTheme.extendedColors.success,
            )
        }

        if (showWorker) {
            Text(
                text = stringResource(
                    R.string.feature_profile_orderdetail_impl_item_registered_by_format,
                    line.workerName,
                ),
                style = typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }

        line.lastUpdatedAt?.let {
            Text(
                text = stringResource(
                    R.string.feature_profile_orderdetail_impl_item_updated_format,
                    formatDateTime(it),
                ),
                style = typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** فقط مقدارهای خود سرور؛ هیچ محاسبه‌ای سمت کلاینت انجام نمی‌شود. */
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
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            if (detail.totalDiscount.signum() > 0) {
                KyanLabeledDashedRow(label = stringResource(R.string.feature_profile_orderdetail_impl_discount_label)) {
                    Text(
                        text = stringResource(
                            R.string.feature_profile_orderdetail_impl_discount_amount_format,
                            formatNumber(detail.totalDiscount),
                            currency,
                        ),
                        style = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = KyanTheme.extendedColors.success,
                    )
                }
            }
            KyanLabeledDashedRow(label = stringResource(R.string.feature_profile_orderdetail_impl_total_label)) {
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

@DevicePreviews
@Composable
private fun OrderDetailPreview() {
    val line = OrderDetailsLine(
        itemId = 1L,
        barcode = "6260000000001",
        itemName = "ماشین لباسشویی ۸ کیلویی",
        quantity = BigDecimal(1),
        unitPrice = BigDecimal("214000000"),
        discount = BigDecimal("4000000"),
        lineAmount = BigDecimal("210000000"),
        workerId = 1L,
        workerName = "رضا نوری",
        isOwnLine = true,
        lastUpdatedAt = 1_790_000_000_000L,
    )
    KyanTheme {
        RtlContent {
            OrderDetailSheetContent(
                detail = OrderDetails(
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
                        line.copy(itemId = 2L, isOwnLine = false, workerName = "مهدی تقوی"),
                    ),
                    totalAmount = BigDecimal("420000000"),
                    totalDiscount = BigDecimal("8000000"),
                ),
                onCloseClick = {},
            )
        }
    }
}
