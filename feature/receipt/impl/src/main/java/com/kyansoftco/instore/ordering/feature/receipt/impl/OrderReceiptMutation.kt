package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptState.ShowOrderReceipt

sealed interface OrderReceiptMutation : Mutation<OrderReceiptState> {
    data class SetReceipt(val receipt: OrderReceiptArgs) : OrderReceiptMutation
    data class UpdateRemainingTime(val seconds: Int) : OrderReceiptMutation

    override fun reduce(state: OrderReceiptState): OrderReceiptState = when (this) {
        is SetReceipt -> when (state) {
            is ShowOrderReceipt -> state.copy(receipt = receipt)
        }

        is UpdateRemainingTime -> when (state) {
            is ShowOrderReceipt -> state.copy(remainingSeconds = seconds)
        }
    }
}
