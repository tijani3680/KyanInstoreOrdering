package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal

data class OrderHistoryModel(
    val orderId: String,
    val orderDate: String,
    val customerInfo: CustomerInfo,
    val workerId: Long,
    val lastWorkerChangeDateTime: String,
    val customOrderStepType: CustomOrderStepType,
    val extendedAmount: BigDecimal,
    val taxAmount: BigDecimal,
    val chargeAmount: BigDecimal,
    val totalPrice: BigDecimal,
)
