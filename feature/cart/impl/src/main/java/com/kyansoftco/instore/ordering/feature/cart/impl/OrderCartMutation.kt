package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart

sealed interface OrderCartMutation : Mutation<OrderCartState> {

    data class SetCustomerInfo(val customerInfo: CustomerInfo) : OrderCartMutation
    data class SetProductScanned(val productModel: ProductModel) : OrderCartMutation

    override fun reduce(state: OrderCartState): OrderCartState = when (this) {
        is SetCustomerInfo -> when (state) {
            is ShowOrderCart -> state.copy(customerInfo = customerInfo)
        }

        is SetProductScanned -> when (state) {
            is ShowOrderCart -> state.copy(productModel = productModel)
        }
    }
}
