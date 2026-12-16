package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.ui.base.Mutation

sealed interface OrderDetailMutation : Mutation<OrderDetailState> {
    data class SetLoading(val orderId: String) : OrderDetailMutation
    data class SetSuccess(val detail: OrderDetails) : OrderDetailMutation
    data object SetError : OrderDetailMutation

    override fun reduce(state: OrderDetailState): OrderDetailState {
        val current = state as? OrderDetailState.ShowOrderDetail ?: OrderDetailState.ShowOrderDetail()
        return when (this) {
            is SetLoading -> current.copy(
                orderId = orderId,
                isLoading = true,
                isError = false,
            )

            is SetSuccess -> current.copy(
                isLoading = false,
                isError = false,
                detail = detail,
            )

            SetError -> current.copy(
                isLoading = false,
                isError = true,
            )
        }
    }
}
