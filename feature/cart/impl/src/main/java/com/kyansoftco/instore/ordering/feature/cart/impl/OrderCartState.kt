package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderCartState : State {
    data class ShowOrderCart(
        val isLoading: Boolean = false,
        val isCartSyncing: Boolean = false,
        val customerInfo: CustomerInfo? = null,
        val productModel: ProductModel? = null,
        val shoppingCart: ShoppingCart = ShoppingCart(),
    ) : OrderCartState {
        val isCartEmpty: Boolean
            get() = shoppingCart.isEmpty
    }
}
