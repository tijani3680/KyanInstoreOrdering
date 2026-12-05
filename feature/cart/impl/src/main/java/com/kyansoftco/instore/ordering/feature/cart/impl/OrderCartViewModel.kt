package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartState.ShowOrderCart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class OrderCartViewModel @Inject constructor() : BaseViewModel<OrderCartState, OrderCartAction, OrderCartEffect, OrderCartMutation>() {

    override fun initialState(): OrderCartState = ShowOrderCart

    override fun handleAction(
        action: OrderCartAction,
        currentState: OrderCartState,
    ): Flow<OrderCartMutation> = flow {
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private fun Throwable.toUiMessage(): String =
        (this as? AppException ?: Unknown(this)).toUiText()
}
