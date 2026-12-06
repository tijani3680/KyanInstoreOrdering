package com.kyansoftco.instore.ordering.feature.customer.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface CustomerEffect : Effect {
    data class NavigateToOrderCart(val customerInfo: CustomerInfo) : CustomerEffect
    data object NavigateToProfile : CustomerEffect
    data class ShowError(val message: String) : CustomerEffect
}
