package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CreateCustomerRequestDto(
    @SerialName("salutation") val gender: Int,
    @SerialName("firstName") val firstName: String,
    @SerialName("lastName") val lastName: String,
    @SerialName("socialSecurityNumber") val nationalId: String,
    @SerialName("countryCode") val countryCodeDto: CountryCodeDto,
    @SerialName("areaCode") val areaCode: String,
    @SerialName("phoneNumber") val phoneNumber: String,

)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class CountryCodeDto(
    @SerialName("phoneNumberCountryCode") val phoneNumberCountryCode: String,
    @SerialName("isoCountryCode") val isoCountryCode: String,
)
