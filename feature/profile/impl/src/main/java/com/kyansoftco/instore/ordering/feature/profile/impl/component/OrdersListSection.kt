package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.ProfilePreviewOrders

/** لیست عمودی سفارش‌ها. */
@Composable
internal fun OrdersListSection(
    orders: List<OrderHistoryModel>,
    onOrderClick: (String) -> Unit,
    onOrderEditClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = dimens.paddingSmall),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        items(
            items = orders,
            key = { it.orderId },
        ) { order ->
            OrderSummaryCard(
                order = order,
                onClick = { onOrderClick(order.orderId) },
                onEditClick = { onOrderEditClick(order.orderId) },
            )
        }
    }
}

@DevicePreviews
@Composable
private fun OrdersListSectionPreview() {
    KyanTheme {
        OrdersListSection(
            orders = ProfilePreviewOrders,
            onOrderClick = {},
            onOrderEditClick = {},
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = KyanTheme.dimens.paddingLarge),
        )
    }
}
