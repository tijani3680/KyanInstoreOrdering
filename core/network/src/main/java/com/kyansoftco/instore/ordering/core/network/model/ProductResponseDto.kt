package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import com.kyansoftco.instore.ordering.core.network.util.BigDecimalSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ProductResponseDto(
    @SerialName("itemId") val itemId: Long = 0L,
    @SerialName("barcode") val barcode: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("images") val images: List<String>? = null,
    @SerialName("description") val description: String? = null,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("consumerPrice") val consumerPrice: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("permanentPrice") val permanentPrice: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("onSalePrice") val onSalePrice: BigDecimal? = null,
    @SerialName("onSalePriceEndDate") val onSalePriceEndDate: String? = null,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("quantity") val quantity: BigDecimal = BigDecimal.ZERO,
    @SerialName("itemTraits") val itemTraits: List<GeneralTraitDto> = emptyList(),
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("taxPercent") val taxPercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("chargePercent") val chargePercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    @SerialName("overallTaxAmount") val overallTaxAmount: BigDecimal = BigDecimal.ZERO,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class GeneralTraitDto(
    @SerialName("traitName") val traitName: String = "",
    @SerialName("traitValue") val traitValue: String = "",
)
