package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart

sealed interface OrderCartMutation : Mutation<OrderCartState> {

    data class SetLoading(val isLoading: Boolean) : OrderCartMutation
    data class SetCustomerInfo(val customerInfo: CustomerInfo) : OrderCartMutation
    data class SetProductScanned(val productModel: ProductModel) : OrderCartMutation

    data object ClearScannedProduct : OrderCartMutation

    override fun reduce(state: OrderCartState): OrderCartState = when (this) {
        is SetLoading -> when (state) {
            is ShowOrderCart -> state.copy(isLoading = isLoading)
        }

        is SetCustomerInfo -> when (state) {
            is ShowOrderCart -> state.copy(customerInfo = customerInfo)
        }

        is SetProductScanned -> when (state) {
            is ShowOrderCart -> state.copy(productModel = productModel)
        }

        ClearScannedProduct -> when (state) {
            is ShowOrderCart -> state.copy(productModel = null)
        }
    }
}
