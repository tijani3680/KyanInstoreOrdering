package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface OrderCartRepository {

    suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>>
//    suspend fun getCustomerLastBookedOrder(customerId: Long): Result<BookedOrderResponseDto>

    fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart>

    suspend fun getLatestActiveCart(): ShoppingCart?

    suspend fun refreshServerOrders(
        customer: CustomerInfo,
        currentOperatorName: String,
    ): Result<Unit>

    suspend fun addScannedProduct(
        customer: CustomerInfo,
        product: ProductModel,
        operatorName: String,
    ): Result<Unit>

    suspend fun setItemQuantity(
        customer: CustomerInfo,
        itemId: Long,
        quantity: BigDecimal,
    ): Result<Unit>

    suspend fun resetLocalChanges(nationalId: String): Result<Unit>

    suspend fun clearCart(nationalId: String): Result<Unit>

    suspend fun submitCart(cart: ShoppingCart): Result<Unit>

    suspend fun deleteItem(
        customer: CustomerInfo,
        itemId: Long,
    ): Result<Unit>
}
