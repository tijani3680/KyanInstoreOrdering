package com.kyansoftco.instore.ordering.feature.receipt.impl

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.Init
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.NewOrderClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.OrdersListClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToNewOrder
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToOrdersList
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.ShowError
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptMutation.SetReceipt
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptState.ShowOrderReceipt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class OrderReceiptViewModel @Inject constructor() :
    BaseViewModel<OrderReceiptState, OrderReceiptAction, OrderReceiptEffect, OrderReceiptMutation>() {

    override fun initialState(): OrderReceiptState = ShowOrderReceipt()

    override fun handleAction(
        action: OrderReceiptAction,
        currentState: OrderReceiptState,
    ): Flow<OrderReceiptMutation> = flow {
        when (action) {
            is Init -> emit(SetReceipt(action.receipt))
            NewOrderClicked -> emitEffect(NavigateToNewOrder)
            OrdersListClicked -> emitEffect(NavigateToOrdersList)
        }
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private fun Throwable.toUiMessage(): String =
        (this as? AppException ?: Unknown(this)).toUiText()
}
