package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.domain.api.OrderRepository
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.OrderStatus
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

internal class DefaultOrderRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val coreNetworkDataSource: CoreNetworkDataSource,
) : OrderRepository {

    override suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>> =
        withContext(ioDispatcher) {
            delay(2.seconds)
            Result.success(fakeOrders())
        }

    private fun fakeOrders(): List<OrderHistoryModel> = listOf(
        OrderHistoryModel(
            orderId = "fake-1",
            customerInfo = CustomerInfo(
                firstName = "علی",
                lastName = "رضایی",
                nationalId = "6440015915",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(395000000),
            totalQuantities = BigDecimal(4),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PENDING_PAYMENT,
        ),
        OrderHistoryModel(
            orderId = "fake-2",
            customerInfo = CustomerInfo(
                firstName = "مریم",
                lastName = "احمدی",
                nationalId = "6440015916",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(8500000),
            totalQuantities = BigDecimal(1),
            orderData = "2026-12-01T18:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAYING,
        ),
        OrderHistoryModel(
            orderId = "fake-3",
            customerInfo = CustomerInfo(
                firstName = "مینا",
                lastName = "عبدی",
                nationalId = "6440015917",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(95000000000),
            totalQuantities = BigDecimal(8),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAID,
        ),
        // نام و مبلغ بلند برای تست کوتاه شدن متن
        OrderHistoryModel(
            orderId = "fake-4",
            customerInfo = CustomerInfo(
                firstName = "پژمان",
                lastName = "بازغی",
                nationalId = "6440015918",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(788500000),
            totalQuantities = BigDecimal(2),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PENDING_PAYMENT,
        ),
        OrderHistoryModel(
            orderId = "fake-5",
            customerInfo = CustomerInfo(
                firstName = "زیبا",
                lastName = "افشار",
                nationalId = "6440015919",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(900800000),
            totalQuantities = BigDecimal(6),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAID,
        ),
        OrderHistoryModel(
            orderId = "fake-6",
            customerInfo = CustomerInfo(
                firstName = "نیما",
                lastName = "افشار",
                nationalId = "6440015923",
                phoneNumber = "",
            ),
            totalPrice = BigDecimal(100000),
            totalQuantities = BigDecimal(1),
            orderData = "2026-12-01T13:20:12.5611699+03:30",
            orderStatus = OrderStatus.PAYING,
        ),
    )
}
