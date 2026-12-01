package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal

data class OrderHistoryModel(
    val orderId: String,
    val customerName: String,
    val customerNationalId: String,
    val totalPrice: BigDecimal,
    val totalQuantities: BigDecimal,
    val orderData: String,
    val orderStatus: OrderStatus,
)
