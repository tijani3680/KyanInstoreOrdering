package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface ProfileState : State {
    data class ShowProfile(
        val isLoading: Boolean = true,
        val isError: Boolean = false,
        val isLoggingOut: Boolean = false,
        val isCheckingDeviceValidation: Boolean = false,
        val operatorUserName: String = "",
        val orders: List<OrderHistoryModel> = emptyList(),
    ) : ProfileState
}
