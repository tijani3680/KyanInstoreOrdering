package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface ProfileEffect : Effect {
    data object NavigateToCustomer : ProfileEffect
    data class NavigateToOrderDetail(val orderId: String) : ProfileEffect
    data class NavigateToOrderEdit(val customerInfo: CustomerInfo, val orderId: String) : ProfileEffect
    data object NavigateToLogin : ProfileEffect
    data class ShowError(val message: String) : ProfileEffect
    data object ShowSessionFinishedDialog : ProfileEffect
    data object ShowSessionAlreadyEndedDialog : ProfileEffect
}
