package com.kyansoftco.instore.ordering.core.network.exeption

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class NetworkExceptionDto(
    @SerialName("errorName") val errorName: String? = null,
    @SerialName("errorMessage") val errorMessage: String? = null,
    @SerialName("errorObject") val errorObject: JsonElement? = null,
)
