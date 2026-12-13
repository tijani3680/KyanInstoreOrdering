package com.kyansoftco.instore.ordering.core.network.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ProfileConfigResponseDto(
    @SerialName("taxCalculationMethod") val taxCalculationMethod: Int,
)
