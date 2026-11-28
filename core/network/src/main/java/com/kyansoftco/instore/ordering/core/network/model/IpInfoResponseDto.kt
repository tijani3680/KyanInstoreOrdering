package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class IpInfoResponseDto(
    @SerialName("zip")
    val zip: String?,
    @SerialName("country")
    val country: String?,
    @SerialName("city")
    val city: String?,
    @SerialName("org")
    val org: String?,
    @SerialName("timezone")
    val timezone: String?,
    @SerialName("regionName")
    val regionName: String?,
    @SerialName("isp")
    val isp: String?,
    @SerialName("query")
    val query: String?,
    @SerialName("lon")
    val lon: Double?,
    @SerialName("as")
    val asField: String?,
    @SerialName("countryCode")
    val countryCode: String?,
    @SerialName("region")
    val region: String?,
    @SerialName("lat")
    val lat: Double?,
    @SerialName("status")
    val status: String?,
)
