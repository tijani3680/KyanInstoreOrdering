package com.kyansoftco.instore.ordering.core.model

import com.kyansoftco.instore.ordering.core.util.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class OrderReceiptArgs(
    val orderNumber: String,
    val statusText: String,
    val customerName: String,
    val nationalCode: String?,
    val registrarName: String,
    val distinctItemCount: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val totalQuantity: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val totalPrice: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val discountAmount: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxAmount: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val finalPrice: BigDecimal,
)
