package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LoginRequestDto(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String,
    @SerialName("connectedDeviceName") val connectedDeviceName: String,
    @SerialName("deviceId") val deviceId: String,
    @SerialName("deviceSession") val deviceSession: String?,
    @SerialName("localDateTime") val localDateTime: String,
    @SerialName("deviceApplication")
    val deviceApplication: Int = 3, // / for SelfOrdering always is 3 for InstoreOrdering? not needed
)
