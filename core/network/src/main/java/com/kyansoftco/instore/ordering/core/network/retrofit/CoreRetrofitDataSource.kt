package com.kyansoftco.instore.ordering.core.network.retrofit

import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.exeption.runNetworkCatching
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CreateOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ItemByBarcodeRequestDto
import com.kyansoftco.instore.ordering.core.network.model.OrderHistoryResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SubmitOrderResponseDto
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

    override suspend fun createCustomer(createCustomerRequestDto: CreateCustomerRequestDto): Result<CreateCustomerResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.createCustomer(createCustomerRequestDto)
        }

    override suspend fun searchCustomer(searchCustomerRequestDto: SearchCustomerRequestDto): Result<List<SearchCustomerResponseDto>> =
        runNetworkCatching(json) {
            coreRetrofitApi.searchCustomer(searchCustomerRequestDto)
        }

    override suspend fun getOrderHistory(): Result<List<OrderHistoryResponseDto>> =
        runNetworkCatching(json) {
            coreRetrofitApi.getOrderHistory()
        }

    override suspend fun getCustomerLastBookedOrder(customerId: Long): Result<BookedOrderResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.getCustomerLastBookedOrder(customerId)
        }

    override suspend fun submitOrder(createOrderRequestDto: CreateOrderRequestDto): Result<SubmitOrderResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.submitOrder(createOrderRequestDto)
        }
}
