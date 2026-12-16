package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface OrderDetailAction : Action<OrderDetailState> {
    data class LoadOrderDetail(val orderId: String) : OrderDetailAction
    data object CloseClicked : OrderDetailAction
}
