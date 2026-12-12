package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class LoginResponseDto(
    @SerialName("deviceId") val deviceId: String,
    @SerialName("deviceType") val deviceType: Int,
    @SerialName("deviceSession") val deviceSession: String?,
    @SerialName("deviceName") val deviceName: String,
    @SerialName("operatorId") val operatorId: Int,
    @SerialName("workerId") val workerId: Long,
    @SerialName("workerFullName") val workerFullName: String,
    @SerialName("username") val username: String,
    @SerialName("accessToken") val accessToken: String,
    @SerialName("displayName") val displayName: String,
    @SerialName("retailStoreId") val retailStoreId: Int,
    @SerialName("workstationId") val workstationId: Int,
    @SerialName("targetRetailStoreId") val targetRetailStoreId: Int,
    @SerialName("targetRetailStoreName") val targetRetailStoreName: String,
    @SerialName("permissions") val permissions: List<Int>,
)
