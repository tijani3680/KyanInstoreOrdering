package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import com.kyansoftco.instore.ordering.core.network.util.BigDecimalSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class WorkerDailyOrderResponseDto(
    @SerialName("orderId") val orderId: String,
    @SerialName("orderDate") val orderDate: String,
    @SerialName("customerId") val customerId: Long,
    @SerialName("customerFirstName") val customerFirstName: String,
    @SerialName("customerLastName") val customerLastName: String,
    @SerialName("workerId") val workerId: Long,
    @SerialName("lastWorkerChangeDateTime") val lastWorkerChangeDateTime: String,
    @SerialName("stepType") val stepType: Int,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("extendedAmount") val extendedAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("taxAmount") val taxAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("chargeAmount") val chargeAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("totalAmount") val totalAmount: BigDecimal = BigDecimal.ZERO,
)
