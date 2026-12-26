package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface ProfileAction : Action<ProfileState> {
    data object LoadProfile : ProfileAction
    data object RetryLoadOrderHistory : ProfileAction
    data object StartNewOrder : ProfileAction
    data class ShowOrder(val orderId: String) : ProfileAction
    data class EditOrder(val customerInfo: CustomerInfo, val orderId: String) : ProfileAction
    data object Logout : ProfileAction

    data object ReLoginRequested : ProfileAction

    data object RefreshOrderHistory : ProfileAction
    data object ClearToken : ProfileAction
}
