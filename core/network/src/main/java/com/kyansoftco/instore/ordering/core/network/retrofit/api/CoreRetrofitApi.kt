package com.kyansoftco.instore.ordering.core.network.retrofit.api

import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CancelOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.CreateOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto
import com.kyansoftco.instore.ordering.core.network.model.EditOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import com.kyansoftco.instore.ordering.core.network.model.ProfileConfigResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerRequestDto
import com.kyansoftco.instore.ordering.core.network.model.SearchCustomerResponseDto
import com.kyansoftco.instore.ordering.core.network.model.SubmitOrderResponseDto
import com.kyansoftco.instore.ordering.core.network.model.WorkerDailyOrderResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface CoreRetrofitApi {
    // region Device
    @GET("/api/ems/profile-config/get")
    suspend fun getProfileConfig(): ProfileConfigResponseDto

    @GET("/api/ems/device/get/{deviceId}")
    suspend fun getDevice(@Path("deviceId") deviceId: String): DeviceInfoResponseDto

    @GET("/api/ems/device/validate-device-date-time/{deviceDateTime}")
    suspend fun validateDeviceDate(@Path("deviceDateTime") deviceDateTime: String)

    @GET("/api/ems/device-operator-session/validate")
    suspend fun validateOperatorSession()

    @GET("/api/ems/device-operator-session/end")
    suspend fun endOperatorSession()

    // endregion

    // region General item (کالای عمومی)

    @GET("/api/oms/v1/sales-mate/get-item-info-by-barcode")
    suspend fun getItemByBarcode(
        @Query("barcode") barcode: String,
        @Query("taxCalculationMethod") taxCalculationMethod: Int = 0,
    ): ProductResponseDto

    // endregion

    // region Customer

    @POST("/api/crm/customer/create")
    suspend fun createCustomer(@Body request: CreateCustomerRequestDto): CreateCustomerResponseDto

    @POST("/api/crm/customer/get-paginated-active-by-custom-filter")
    suspend fun searchCustomer(@Body request: SearchCustomerRequestDto): List<SearchCustomerResponseDto>

    //

    // region Order

    @GET("/api/oms/custom-order/in-store/get-worker-daily-orders")
    suspend fun getWorkerDailyOrders(): List<WorkerDailyOrderResponseDto>

    @GET("/api/oms/custom-order/in-store/get-customer-last-booked-order/{customerId}")
    suspend fun getCustomerLastBookedOrder(@Path("customerId") customerId: Long): BookedOrderResponseDto

    @GET("/api/oms/custom-order/in-store/get-worker-order-to-edit/{orderId}")
    suspend fun getWorkerOrderForEdit(@Path("orderId") orderId: String): BookedOrderResponseDto

    @GET("/api/oms/custom-order/in-store/get-worker-order-details/{orderId}")
    suspend fun getWorkerOrderDetails(@Path("orderId") orderId: String): BookedOrderResponseDto

    @POST("/api/oms/custom-order/in-store/create")
    suspend fun submitOrder(@Body request: CreateOrderRequestDto): SubmitOrderResponseDto

    @POST("/api/oms/custom-order/in-store/adjust-worker-workspace")
    suspend fun editOrder(@Body request: EditOrderRequestDto)

    @POST("/api/oms/custom-order/in-store/cancel")
    suspend fun cancelOrder(@Body request: CancelOrderRequestDto)

    // endregion
}
