package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

interface OrderCartRepository {

    suspend fun getWorkerDailyOrders(): Result<List<WorkerDailyOrder>>
    suspend fun getWorkerOrderDetails(orderId: String): Result<OrderDetails>
    suspend fun syncCartWithServerOrder(orderId: String?, customer: CustomerInfo): Result<String?>

    fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart>

    suspend fun getLatestActiveCart(): ShoppingCart?
    suspend fun hasActiveCart(): Boolean

    suspend fun addScannedProduct(customer: CustomerInfo, product: ProductModel): Result<Unit>

    suspend fun adjustItemQuantity(customer: CustomerInfo, itemId: Long, delta: BigDecimal): Result<Unit>

    suspend fun deleteItem(customer: CustomerInfo, itemId: Long): Result<Unit>
    suspend fun deleteAllItem(customer: CustomerInfo): Result<Unit>

    suspend fun restoreItem(customer: CustomerInfo, itemId: Long): Result<Unit>

    suspend fun resetLocalChanges(customerId: Long): Result<Unit>

    suspend fun clearCustomerCart(customerId: Long): Result<Unit>
    suspend fun clearCart()

    suspend fun submitOrder(shoppingCart: ShoppingCart, orderId: String?): Result<String>
}
