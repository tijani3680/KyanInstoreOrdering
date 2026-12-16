package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import com.kyansoftco.instore.ordering.core.network.util.BigDecimalSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BookedOrderResponseDto(
    @SerialName("orderId") val orderId: String? = null,
    @SerialName("targetRetailStoreId") val targetRetailStoreId: Long? = null,
    @SerialName("customerId") val customerId: Long? = null,
    @SerialName("customerName") val customerName: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("rowVersion") val rowVersion: String? = null,
    @SerialName("bookDetail") val bookDetail: BookDetailDto? = null,
    @SerialName("taxCalculationMethod") val taxCalculationMethod: Int = 0,
    @SerialName("stepType") val stepType: Int? = null,
    @SerialName("orderDate") val orderDate: String? = null,
    @SerialName("externalCode") val externalCode: String? = null,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("totalAmount") val totalAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("totalDiscount") val totalDiscount: BigDecimal = BigDecimal.ZERO,
    @SerialName("localCurrencyDecimalDigits") val localCurrencyDecimalDigits: Int = 0,
    @SerialName("items") val items: List<BookedOrderItemDto> = emptyList(),
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BookDetailDto(
    @SerialName("bookRetailStoreId") val bookRetailStoreId: Long? = null,
    @SerialName("bookWorkstationId") val bookWorkstationId: Long? = null,
    @SerialName("bookOperatorId") val bookOperatorId: Long? = null,
    @SerialName("bookOperatorDisplayName") val bookOperatorDisplayName: String = "",
    @SerialName("bookBusinessDate") val bookBusinessDate: String? = null,
    @SerialName("bookDateTime") val bookDateTime: String? = null,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BookedOrderItemDto(
    @SerialName("sequence") val sequence: Int = 0,
    @SerialName("itemId") val itemId: Long = 0L,
    @SerialName("itemName") val itemName: String = "",
    @SerialName("itemBarcode") val itemBarcode: String = "",
    @SerialName("itemType") val itemType: String = "",
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("grossAmount") val grossAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("extendedAmount") val extendedAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("quantity") val quantity: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("overallTaxAmount") val overallTaxAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("currentChargePercent") val currentChargePercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("currentTaxPercent") val currentTaxPercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("discount") val discount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("lineAmount") val lineAmount: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("unitAmount") val unitAmount: BigDecimal = BigDecimal.ZERO,
    @SerialName("workerId") val workerId: Long = 0L,
    @SerialName("workerName") val workerName: String = "",
    @SerialName("workerLastUpdateDate") val workerLastUpdateDate: String = "",
)
