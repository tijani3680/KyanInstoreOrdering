package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class EditOrderRequestDto(
    @SerialName("orderId") val orderId: String,
    @SerialName("rowVersion") val rowVersion: String,
    @SerialName("items") val items: List<OrderItemRequestDto>,
)
