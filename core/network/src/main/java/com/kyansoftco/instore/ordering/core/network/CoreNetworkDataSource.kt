package com.kyansoftco.instore.ordering.core.network

import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ItemByBarcodeRequestDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto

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

    // region General item (کالای عمومی)

    suspend fun getItemByBarcode(itemByBarcodeRequestDto: ItemByBarcodeRequestDto): Result<ProductResponseDto>

    // endregion
}
