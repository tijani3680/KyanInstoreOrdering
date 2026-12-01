package com.kyansoftco.instore.ordering.core.network.retrofit

import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.exeption.runNetworkCatching
import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ItemByBarcodeRequestDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import com.kyansoftco.instore.ordering.core.network.retrofit.api.CoreRetrofitApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CoreRetrofitDataSource @Inject constructor(
    private val coreRetrofitApi: CoreRetrofitApi,
    private val json: Json,
) : CoreNetworkDataSource {

    override suspend fun getDevice(deviceId: String): Result<DeviceInfoResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.getDevice(deviceId)
        }

    override suspend fun validateDeviceDate(deviceDateTime: String) = runNetworkCatching(json) {
        coreRetrofitApi.validateDeviceDate(deviceDateTime)
    }

    override suspend fun validateOperatorSession(): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.validateOperatorSession()
    }

    override suspend fun endOperatorSession(): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.endOperatorSession()
    }

    override suspend fun getItemByBarcode(itemByBarcodeRequestDto: ItemByBarcodeRequestDto): Result<ProductResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.getItemByBarcode(itemByBarcodeRequestDto.barcode)
        }
}
