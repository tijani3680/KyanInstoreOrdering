package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderCartState : State {
    data object ShowOrderCart : OrderCartState
}
