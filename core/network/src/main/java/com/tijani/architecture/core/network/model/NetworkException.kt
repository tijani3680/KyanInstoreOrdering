package com.tijani.architecture.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class NetworkException(
    @SerialName("error")
    val error: String,
    @SerialName("message")
    val message: String,
)
