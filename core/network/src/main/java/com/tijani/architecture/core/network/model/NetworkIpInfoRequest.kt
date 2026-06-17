package com.tijani.architecture.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class NetworkIpInfoRequest(
    @SerialName("ip")
    val ip: String?,
)
