package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderDetailState : State {
    data class ShowOrderDetail(
        val orderId: String? = null,
        val isLoading: Boolean = false,
        val isError: Boolean = false,
        val detail: OrderDetails? = null,
    ) : OrderDetailState
}
