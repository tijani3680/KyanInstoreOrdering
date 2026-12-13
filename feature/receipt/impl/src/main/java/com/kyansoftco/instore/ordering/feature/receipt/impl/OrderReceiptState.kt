package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderReceiptState : State {
    data class ShowOrderReceipt(
        val receipt: OrderReceiptArgs? = null,
    ) : OrderReceiptState
}
