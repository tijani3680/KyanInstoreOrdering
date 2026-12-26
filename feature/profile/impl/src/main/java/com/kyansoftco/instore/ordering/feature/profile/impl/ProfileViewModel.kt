package com.kyansoftco.instore.ordering.feature.profile.impl

import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.domain.interactor.LogoutInteractor
import com.kyansoftco.instore.ordering.core.domain.interactor.PreOrderCheckResult
import com.kyansoftco.instore.ordering.core.domain.interactor.ValidateDeviceAndOperatorSessionInteractor
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionAlreadyEnded
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionHasFinishedEndTheSession
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.core.ui.util.getCurrentIsoDateTime
import com.kyansoftco.instore.ordering.core.ui.util.toUiText
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.ClearToken
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.EditOrder
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.LoadProfile
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.Logout
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.ReLoginRequested
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.RefreshOrderHistory
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.RetryLoadOrderHistory
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.ShowOrder
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileAction.StartNewOrder
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToLogin
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToOrderDetail
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToOrderEdit
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowError
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowSessionAlreadyEndedDialog
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowSessionFinishedDialog
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetError
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetLoading
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetLoggingOut
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetProfileName
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetProfileOrderHistory
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileMutation.SetRefreshing
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileState.ShowProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val orderCartRepository: OrderCartRepository,
    private val logoutInteractor: LogoutInteractor,
    private val validateDeviceAndOperatorSessionInteractor: ValidateDeviceAndOperatorSessionInteractor,
) : BaseViewModel<ProfileState, ProfileAction, ProfileEffect, ProfileMutation>() {

    override fun initialState(): ProfileState = ShowProfile()

    override fun handleAction(
        action: ProfileAction,
        currentState: ProfileState,
    ): Flow<ProfileMutation> = flow {
        when (action) {
            LoadProfile -> loadOperatorProfile()

            RetryLoadOrderHistory -> loadOrderHistory()

            StartNewOrder -> checkValidation()

            is ShowOrder -> emitEffect(NavigateToOrderDetail(action.orderId))

            is EditOrder -> emitEffect(NavigateToOrderEdit(action.customerInfo, action.orderId))

            Logout -> logout(currentState)

            ClearToken -> {
                userDataRepository.clearAccessToken()
                emitEffect(NavigateToLogin)
            }

            ReLoginRequested -> logout(currentState)

            RefreshOrderHistory -> refreshOrderHistory(currentState)
        }
    }

    private suspend fun loadOperatorProfile() {
        val userName = userDataRepository.getUserProfile().firstOrNull()?.workerFullName.orEmpty()
        changeState(SetProfileName(userName = userName))
        loadOrderHistory()
    }

    private suspend fun refreshOrderHistory(currentState: ProfileState) {
        if (currentState is ShowProfile && (currentState.isLoading || currentState.isRefreshing)) return
        loadOrderHistory(isRefresh = true)
    }

    private suspend fun loadOrderHistory(isRefresh: Boolean = false) {
        changeState(if (isRefresh) SetRefreshing(true) else SetLoading(isLoading = true))

        orderCartRepository.getWorkerDailyOrders().fold(
            onSuccess = { orders -> changeState(SetProfileOrderHistory(orders)) },
            onFailure = { error -> handleOrderHistoryFailure(error, isRefresh) },
        )
    }

    private fun handleOrderHistoryFailure(error: Throwable, isRefresh: Boolean) {
        val hasOrders = (state.value as? ShowProfile)?.orders?.isNotEmpty() == true

        if (isRefresh && hasOrders) {
            changeState(SetRefreshing(false))
        } else {
            changeState(SetError(isError = true))
        }
        emitError(error)
    }

    private suspend fun logout(currentState: ProfileState) {
        if (!currentState.canLogout) return

        changeState(SetLoggingOut(isLoggingOut = true))
        val result = logoutInteractor()
        changeState(SetLoggingOut(isLoggingOut = false))

        result.fold(
            onSuccess = { emitEffect(NavigateToLogin) },
            onFailure = ::emitError,
        )
    }

    private suspend fun checkValidation() {
        changeState(ProfileMutation.SetCheckingValidation(isChecking = true))

        when (val result = validateDeviceAndOperatorSessionInteractor(getCurrentIsoDateTime())) {
            is PreOrderCheckResult.Ready -> {
                changeState(ProfileMutation.SetCheckingValidation(isChecking = false))
                emitEffect(ProfileEffect.NavigateToCustomer)
            }

            is PreOrderCheckResult.Failed -> {
                changeState(ProfileMutation.SetCheckingValidation(isChecking = false))
                when (result.error) {
                    is SessionHasFinishedEndTheSession -> emitEffect(ShowSessionFinishedDialog)
                    is SessionAlreadyEnded -> emitEffect(ShowSessionAlreadyEndedDialog)
                    else -> emitEffect(ShowError(result.error.toUiText()))
                }
            }
        }
    }

    private fun emitError(error: Throwable) {
        emitEffect(ShowError(error.toUiMessage()))
    }

    private val ProfileState.canLogout: Boolean
        get() = this is ShowProfile && !isLoading && !isLoggingOut

    private fun Throwable.toUiMessage(): String =
        (this as? AppException ?: Unknown(this)).toUiText()
}
