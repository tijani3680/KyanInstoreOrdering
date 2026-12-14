package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface OrderCartRepository {

    suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>>

    fun observeShoppingCart(customer: CustomerInfo): Flow<ShoppingCart>

    suspend fun getLatestActiveCart(): ShoppingCart?
    suspend fun hasActiveCart(): Boolean

    suspend fun refreshServerOrders(customer: CustomerInfo): Result<Unit>

    suspend fun addScannedProduct(
        customer: CustomerInfo,
        product: ProductModel,
    ): Result<Unit>

    suspend fun adjustItemQuantity(
        customer: CustomerInfo,
        itemId: Long,
        delta: BigDecimal,
    ): Result<Unit>

    suspend fun deleteItem(customer: CustomerInfo, itemId: Long): Result<Unit>

    suspend fun restoreItem(customer: CustomerInfo, itemId: Long): Result<Unit>

    suspend fun resetLocalChanges(customerId: Long): Result<Unit>

    suspend fun clearCart(customerId: Long): Result<Unit>

    suspend fun submitOrder(shoppingCart: ShoppingCart): Result<String>
}
