package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val orderCartRepository: OrderCartRepository,
) :
    BaseViewModel<OrderDetailState, OrderDetailAction, OrderDetailEffect, OrderDetailMutation>() {

    override fun initialState(): OrderDetailState = OrderDetailState.ShowOrderDetail()

    override fun handleAction(
        action: OrderDetailAction,
        currentState: OrderDetailState,
    ): Flow<OrderDetailMutation> = flow {
        when (action) {
            is OrderDetailAction.LoadOrderDetail -> loadOrderDetail(action.orderId)
            OrderDetailAction.CloseClicked -> emitEffect(OrderDetailEffect.CloseSheet)
        }
    }

    private suspend fun loadOrderDetail(orderId: String) {
        changeState(OrderDetailMutation.SetLoading(orderId))
        orderCartRepository.getWorkerOrderDetails(orderId).fold(
            onSuccess = { detail ->
                changeState(OrderDetailMutation.SetSuccess(detail))
            },
            onFailure = { e ->
                changeState(OrderDetailMutation.SetError)
                val error = e as? AppException ?: Unknown(e)
                emitEffect(OrderDetailEffect.ShowError(error.toUiText()))
            },
        )
    }
}
