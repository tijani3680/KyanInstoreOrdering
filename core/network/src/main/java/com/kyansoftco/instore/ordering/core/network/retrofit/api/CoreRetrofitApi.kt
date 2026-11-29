package com.kyansoftco.instore.ordering.core.network.retrofit.api

import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

internal interface CoreRetrofitApi {
    // region Device

    @GET("/api/ems/device/get/{deviceId}")
    suspend fun getDevice(@Path("deviceId") deviceId: String): DeviceInfoResponseDto

    @GET("/api/ems/device/validate-device-date-time/{deviceDateTime}")
    suspend fun validateDeviceDate(@Path("deviceDateTime") deviceDateTime: String)

    @GET("/api/ems/device-operator-session/validate")
    suspend fun validateOperatorSession()

    @GET("/api/ems/device-operator-session/end")
    suspend fun endOperatorSession()

    // endregion
}
