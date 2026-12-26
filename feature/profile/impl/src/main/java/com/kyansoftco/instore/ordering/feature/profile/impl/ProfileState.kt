package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface ProfileState : State {
    data class ShowProfile(
        val isLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val isError: Boolean = false,
        val isLoggingOut: Boolean = false,
        val isCheckingDeviceValidation: Boolean = false,
        val operatorUserName: String = "",
        val orders: List<WorkerDailyOrder> = emptyList(),
    ) : ProfileState
}
