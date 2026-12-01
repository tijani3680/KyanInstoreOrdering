package com.kyansoftco.instore.ordering.core.ui.util

import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.OrderStatus
import java.math.BigDecimal

object PreviewData {

    /** داده‌ی نمونه فقط برای Previewها. */
    val ProfilePreviewOrders: List<OrderHistoryModel> = listOf(
        OrderHistoryModel(
            orderId = "fake-1",
            customerName = "علی رضایی",
            customerNationalId = "6440015915",
            totalPrice = BigDecimal(395000000),
            totalQuantities = BigDecimal(4),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PENDING_PAYMENT,
        ),
        OrderHistoryModel(
            orderId = "fake-2",
            customerName = "مریم احمدی",
            customerNationalId = "6440015916",
            totalPrice = BigDecimal(8500000),
            totalQuantities = BigDecimal(1),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAYING,
        ),
        OrderHistoryModel(
            orderId = "fake-3",
            customerName = "مینا عبدی",
            customerNationalId = "6440015917",
            totalPrice = BigDecimal(95000000000),
            totalQuantities = BigDecimal(8),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAID,
        ),
        // نام و مبلغ بلند برای تست کوتاه شدن متن
        OrderHistoryModel(
            orderId = "fake-4",
            customerName = "پژمان بازغی",
            customerNationalId = "6440015918",
            totalPrice = BigDecimal(788500000),
            totalQuantities = BigDecimal(2),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PENDING_PAYMENT,
        ),
        OrderHistoryModel(
            orderId = "fake-5",
            customerName = "زیبا افشار",
            customerNationalId = "6440015919",
            totalPrice = BigDecimal(900800000),
            totalQuantities = BigDecimal(6),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAID,
        ),
        OrderHistoryModel(
            orderId = "fake-6",
            customerName = "زیبا افشار",
            customerNationalId = "6440015923",
            totalPrice = BigDecimal(100000),
            totalQuantities = BigDecimal(1),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAYING,
        ),
    )
}
