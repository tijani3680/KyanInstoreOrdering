package com.kyansoftco.instore.ordering.feature.receipt.impl

import android.annotation.SuppressLint
import androidx.lifecycle.viewModelScope
import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.countdownTo
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.Init
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.NewOrderClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.OrdersListClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToNewOrder
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToOrdersList
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptMutation.SetReceipt
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptState.ShowOrderReceipt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class OrderReceiptViewModel @Inject constructor() :
    BaseViewModel<OrderReceiptState, OrderReceiptAction, OrderReceiptEffect, OrderReceiptMutation>() {

    private var countdownJob: Job? = null

    override fun initialState(): OrderReceiptState = ShowOrderReceipt()

    override fun handleAction(
        action: OrderReceiptAction,
        currentState: OrderReceiptState,
    ): Flow<OrderReceiptMutation> = flow {
        when (action) {
            is Init -> handleInitAction(receipt = action.receipt)
            NewOrderClicked -> emitEffect(NavigateToNewOrder)
            OrdersListClicked -> emitEffect(NavigateToOrdersList)
        }
    }

    private fun handleInitAction(receipt: OrderReceiptArgs) {
        changeState(SetReceipt(receipt))
        startAutoReturnTimer()
    }

    private fun startAutoReturnTimer() {
        countdownJob?.cancel()
        countdownJob = 20.countdownTo(to = 0)
            .onEach { remainingTime ->
                changeState(OrderReceiptMutation.UpdateRemainingTime(remainingTime))
                if (remainingTime == 0) {
                    emitEffect(NavigateToOrdersList)
                }
            }.launchIn(viewModelScope)
    }

    // endregion

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }
}
