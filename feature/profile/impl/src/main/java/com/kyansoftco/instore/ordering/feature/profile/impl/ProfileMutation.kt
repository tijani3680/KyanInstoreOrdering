package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileState.ShowProfile

sealed interface ProfileMutation : Mutation<ProfileState> {
    data class SetLoading(val isLoading: Boolean) : ProfileMutation
    data class SetRefreshing(val isRefreshing: Boolean) : ProfileMutation
    data class SetLoggingOut(val isLoggingOut: Boolean) : ProfileMutation
    data class SetError(val isError: Boolean) : ProfileMutation
    data class SetCheckingValidation(val isChecking: Boolean) : ProfileMutation

    data class SetProfileName(val userName: String) : ProfileMutation
    data class SetProfileOrderHistory(val orders: List<WorkerDailyOrder>) : ProfileMutation

    override fun reduce(state: ProfileState): ProfileState = when (this) {
        is SetLoading -> when (state) {
            is ShowProfile -> state.copy(isLoading = isLoading, isError = false)
        }

        is SetRefreshing -> when (state) {
            is ShowProfile -> state.copy(isRefreshing = isRefreshing)
        }

        is SetProfileName -> when (state) {
            is ShowProfile -> state.copy(operatorUserName = userName)
        }

        is SetProfileOrderHistory -> when (state) {
            is ShowProfile -> state.copy(
                isLoading = false,
                isRefreshing = false,
                isError = false,
                orders = orders,
            )
        }

        is SetError -> when (state) {
            is ShowProfile -> state.copy(isError = isError, isLoading = false, isRefreshing = false)
        }

        is SetLoggingOut -> when (state) {
            is ShowProfile -> state.copy(isLoggingOut = isLoggingOut)
        }

        is SetCheckingValidation -> when (state) {
            is ShowProfile -> state.copy(isCheckingDeviceValidation = isChecking)
        }
    }
}
