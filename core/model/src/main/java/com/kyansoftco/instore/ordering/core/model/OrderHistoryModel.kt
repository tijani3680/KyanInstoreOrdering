package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal

data class OrderHistoryModel(
    val orderId: String,
    val customerInfo: CustomerInfo,
    val totalPrice: BigDecimal,
    val totalQuantities: BigDecimal,
    val orderData: String,
    val orderStatus: OrderStatus,
)
