package com.kyansoftco.instore.ordering.core.network.retrofit

import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.NetworkLogCallbackProvider
import com.kyansoftco.instore.ordering.core.network.exeption.runNetworkCatching
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CancelOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CreateOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import com.kyansoftco.instore.ordering.core.network.model.EditOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.ItemByBarcodeRequestDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ProfileConfigResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SubmitOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.model.WorkerDailyOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.retrofit.api.CoreRetrofitApi
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
internal class CoreRetrofitDataSource @Inject constructor(
    private val logCallback: NetworkLogCallbackProvider?,
    private val coreRetrofitApi: CoreRetrofitApi,
    private val json: Json,
) : CoreNetworkDataSource {

    override suspend fun getProfileConfig(): Result<ProfileConfigResponseDto> = runNetworkCatching(json) {
        coreRetrofitApi.getProfileConfig()
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getDevice(deviceId: String): Result<DeviceInfoResponseDto> = runNetworkCatching(json) {
        coreRetrofitApi.getDevice(deviceId)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun validateDeviceDate(deviceDateTime: String) = runNetworkCatching(json) {
        coreRetrofitApi.validateDeviceDate(deviceDateTime)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun validateOperatorSession(): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.validateOperatorSession()
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun endOperatorSession(): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.endOperatorSession()
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getItemByBarcode(itemByBarcodeRequestDto: ItemByBarcodeRequestDto): Result<ProductResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.getItemByBarcode(itemByBarcodeRequestDto.barcode)
        }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun createCustomer(createCustomerRequestDto: CreateCustomerRequestDto): Result<CreateCustomerResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.createCustomer(createCustomerRequestDto)
        }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun searchCustomer(searchCustomerRequestDto: SearchCustomerRequestDto): Result<List<SearchCustomerResponseDto>> =
        runNetworkCatching(json) {
            coreRetrofitApi.searchCustomer(searchCustomerRequestDto)
        }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getWorkerDailyOrders(): Result<List<WorkerDailyOrderResponseDto>> = runNetworkCatching(json) {
        coreRetrofitApi.getWorkerDailyOrders()
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getWorkerOrderDetails(orderId: String): Result<BookedOrderResponseDto> = runNetworkCatching(json) {
        coreRetrofitApi.getWorkerOrderDetails(orderId)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getCustomerLastBookedOrder(customerId: Long): Result<BookedOrderResponseDto> = runNetworkCatching(json) {
        coreRetrofitApi.getCustomerLastBookedOrder(customerId)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun getWorkerOrderForEdit(orderId: String): Result<BookedOrderResponseDto> = runNetworkCatching(json) {
        coreRetrofitApi.getWorkerOrderForEdit(orderId)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun submitOrder(createOrderRequestDto: CreateOrderRequestDto): Result<SubmitOrderResponseDto> =
        runNetworkCatching(json) {
            coreRetrofitApi.submitOrder(createOrderRequestDto)
        }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun editOrder(editOrderRequestDto: EditOrderRequestDto): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.editOrder(editOrderRequestDto)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }

    override suspend fun cancelOrder(cancelOrderRequestDto: CancelOrderRequestDto): Result<Unit> = runNetworkCatching(json) {
        coreRetrofitApi.cancelOrder(cancelOrderRequestDto)
    }.onFailure { logCallback?.onApiExceptionCaptured(it) }
}
