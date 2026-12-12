package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart

sealed interface OrderCartMutation : Mutation<OrderCartState> {

    data class SetLoading(val isLoading: Boolean) : OrderCartMutation
    data class SetCartSyncing(val isCartSyncing: Boolean) : OrderCartMutation
    data class SetServerOrdersSynced(val hasSyncedServerOrders: Boolean) : OrderCartMutation
    data class SetSyncError(val message: String?) : OrderCartMutation
    data class SetCustomerInfo(val customerInfo: CustomerInfo) : OrderCartMutation
    data class SetProductScanned(val productModel: ProductModel) : OrderCartMutation
    data class SetShoppingCart(val shoppingCart: ShoppingCart) : OrderCartMutation

    data object ClearScannedProduct : OrderCartMutation

    override fun reduce(state: OrderCartState): OrderCartState = when (this) {
        is SetLoading -> when (state) {
            is ShowOrderCart -> state.copy(isLoading = isLoading)
        }

        is SetCartSyncing -> when (state) {
            is ShowOrderCart -> state.copy(isCartSyncing = isCartSyncing)
        }

        is SetServerOrdersSynced -> when (state) {
            is ShowOrderCart -> state.copy(hasSyncedServerOrders = hasSyncedServerOrders)
        }

        is SetSyncError -> when (state) {
            is ShowOrderCart -> state.copy(syncError = message)
        }

        is SetCustomerInfo -> when (state) {
            is ShowOrderCart -> state.copy(customerInfo = customerInfo)
        }

        is SetProductScanned -> when (state) {
            is ShowOrderCart -> state.copy(productModel = productModel)
        }

        is SetShoppingCart -> when (state) {
            is ShowOrderCart -> state.copy(shoppingCart = shoppingCart)
        }

        ClearScannedProduct -> when (state) {
            is ShowOrderCart -> state.copy(productModel = null)
        }
    }
}
