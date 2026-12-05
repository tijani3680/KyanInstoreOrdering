package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderReceiptState : State {
    data object ShowOrderReceipt : OrderReceiptState
}
