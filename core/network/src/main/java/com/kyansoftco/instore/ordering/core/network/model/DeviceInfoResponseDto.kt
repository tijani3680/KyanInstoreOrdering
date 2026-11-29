package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DeviceInfoResponseDto(
    @SerialName("deviceId") val deviceId: String,
    @SerialName("retailStoreId") val retailStoreId: Int,
    @SerialName("deviceName") val deviceName: String?,
    @SerialName("deviceType") val deviceType: Int,
    @SerialName("isActive") val isActive: Boolean,
    @SerialName("description") val description: String?,
    @SerialName("connections") val deviceConnectionsDto: List<DeviceConnectionDto>,
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DeviceConnectionDto(
    @SerialName("tenderId") val tenderId: Int? = null,
    @SerialName("tenderName") val tenderName: String? = null,
    @SerialName("virtualWalletId") val virtualWalletId: String? = null,
    @SerialName("deviceId") val deviceId: String?,
    @SerialName("sequence") val sequence: Int,
    @SerialName("connectionType") val connectionType: Int,
    @SerialName("location") val location: Int?,
    @SerialName("connectionName") val connectionName: String?,
    @SerialName("connectionString") val connectionRaw: String?,
)
