package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface OrderReceiptEffect : Effect {
    data class ShowError(val message: String) : OrderReceiptEffect
    data object NavigateToNewOrder : OrderReceiptEffect
    data object NavigateToOrdersList : OrderReceiptEffect
}
