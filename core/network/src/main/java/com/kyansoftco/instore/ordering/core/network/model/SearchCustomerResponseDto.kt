package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SearchCustomerResponseDto(
    @SerialName("customerId") val customerId: Long = 0,
    @SerialName("partyId") val partyId: Long = 0,
    @SerialName("firstName") val firstName: String = "",
    @SerialName("lastName") val lastName: String = "",
    @SerialName("phoneNumber") val phoneNumber: String = "",
    @SerialName("nationalSecurityCode") val nationalSecurityCode: String = "",
    @SerialName("externalNumber") val externalNumber: String = "",
)
