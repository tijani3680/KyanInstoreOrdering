package com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface OrderDetailEffect : Effect {
    data object CloseSheet : OrderDetailEffect
    data class ShowError(val message: String) : OrderDetailEffect
}
