package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface CustomerEffect : Effect {
    data object NavigateToOrderCart : CustomerEffect
    data object NavigateToProfile : CustomerEffect
    data class ShowError(val message: String) : CustomerEffect
}
