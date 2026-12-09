package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderCartState : State {
    data class ShowOrderCart(
        val isLoading: Boolean = false,
        val isCartSyncing: Boolean = false,
        val isSubmitting: Boolean = false,
        val customerInfo: CustomerInfo? = null,
        val productModel: ProductModel? = null,
        val shoppingCart: ShoppingCart = ShoppingCart(),
    ) : OrderCartState {
        val isCartEmpty: Boolean
            get() = shoppingCart.isEmpty

        val hasLocalChanges: Boolean
            get() = shoppingCart.hasLocalChanges

        val hasExistingServerOrder: Boolean
            get() = shoppingCart.hasExistingServerOrder

        val canSubmitOrder: Boolean
            get() = hasLocalChanges && !isSubmitting && !isCartSyncing && !isLoading
    }
}
