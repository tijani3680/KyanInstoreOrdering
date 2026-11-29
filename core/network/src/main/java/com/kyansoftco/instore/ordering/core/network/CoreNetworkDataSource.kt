package com.kyansoftco.instore.ordering.core.network

import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto

/**
 * Main data source contract for core kiosk network operations.
 */

interface CoreNetworkDataSource {
    // region Device

    suspend fun getDevice(deviceId: String): Result<DeviceInfoResponseDto>

    suspend fun validateDeviceDate(deviceDateTime: String): Result<Unit>

    suspend fun validateOperatorSession(): Result<Unit>

    suspend fun endOperatorSession(): Result<Unit>

    // endregion
}
