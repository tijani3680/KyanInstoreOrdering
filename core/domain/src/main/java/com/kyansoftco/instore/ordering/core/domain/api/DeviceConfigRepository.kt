package com.kyansoftco.instore.ordering.core.domain.api

interface DeviceConfigRepository {
    suspend fun syncDeviceConfig(): Result<Unit>
    suspend fun validateDeviceDate(deviceDateTime: String): Result<Unit>
    suspend fun validateOperatorSession(): Result<Unit>
    suspend fun endOperatorSession(): Result<Unit>
}
