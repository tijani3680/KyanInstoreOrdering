package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface OrderReceiptAction : Action<OrderReceiptState> {
    data class Init(val receipt: OrderReceiptArgs) : OrderReceiptAction
    data object NewOrderClicked : OrderReceiptAction
    data object OrdersListClicked : OrderReceiptAction
}
