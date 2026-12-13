package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import com.kyansoftco.instore.ordering.core.network.util.BigDecimalSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CreateOrderRequestDto(
    @SerialName("customerId") val customerId: Long,
    @SerialName("customerDetails") val customerDetails: CustomerDetailsRequestDto? = null,
    @SerialName("externalCode") val externalCode: String,
    @SerialName("description") val description: String,
    @SerialName("orderDate") val orderDate: String,
    @SerialName("taxCalculationMethod") val taxCalculationMethod: Int,
    @SerialName("items") val items: List<OrderItemRequestDto>,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CustomerDetailsRequestDto(
    @SerialName("fullName") val fullName: String?,
    @SerialName("phoneNumber") val phoneNumber: String?,
    @SerialName("city") val city: String?,
    @SerialName("address") val address: String?,
    @SerialName("socialSecurityNumber") val socialSecurityNumber: String?,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class OrderItemRequestDto(
    @SerialName("itemId") val itemId: Long,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("unitAmount") val unitAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("quantity") val quantity: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("discount") val discount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("taxPercent") val taxPercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("chargePercent") val chargePercent: BigDecimal = BigDecimal.ZERO,
)
