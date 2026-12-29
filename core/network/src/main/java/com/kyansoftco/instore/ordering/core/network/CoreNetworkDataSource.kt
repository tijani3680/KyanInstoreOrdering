package com.kyansoftco.instore.ordering.core.network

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

/**
 * Main data source contract for core kiosk network operations.
 */

interface CoreNetworkDataSource {

    suspend fun getProfileConfig(): Result<ProfileConfigResponseDto>

    // region Device

    suspend fun getDevice(deviceId: String): Result<DeviceInfoResponseDto>

    suspend fun validateDeviceDate(deviceDateTime: String): Result<Unit>

    suspend fun validateOperatorSession(): Result<Unit>

    suspend fun endOperatorSession(): Result<Unit>

    // endregion

    // region General item (کالای عمومی)

    suspend fun getItemByBarcode(itemByBarcodeRequestDto: ItemByBarcodeRequestDto): Result<ProductResponseDto>

    // endregion

    // region Create Customer

    suspend fun createCustomer(createCustomerRequestDto: CreateCustomerRequestDto): Result<CreateCustomerResponseDto>

    suspend fun searchCustomer(searchCustomerRequestDto: SearchCustomerRequestDto): Result<List<SearchCustomerResponseDto>>

    // endregion

    // region Order

    suspend fun getWorkerDailyOrders(): Result<List<WorkerDailyOrderResponseDto>>
    suspend fun getWorkerOrderDetails(orderId: String): Result<BookedOrderResponseDto>
    suspend fun getCustomerLastBookedOrder(customerId: Long): Result<BookedOrderResponseDto>
    suspend fun getWorkerOrderForEdit(orderId: String): Result<BookedOrderResponseDto>

    suspend fun submitOrder(createOrderRequestDto: CreateOrderRequestDto): Result<SubmitOrderResponseDto>
    suspend fun editOrder(editOrderRequestDto: EditOrderRequestDto): Result<Unit>

    suspend fun cancelOrder(cancelOrderRequestDto: CancelOrderRequestDto): Result<Unit>

    // endregion
}
