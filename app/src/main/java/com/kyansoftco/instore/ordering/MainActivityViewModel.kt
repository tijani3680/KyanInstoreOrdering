package com.kyansoftco.instore.ordering

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.MainActivityEvent.NavigateToLogin
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.mappers.asNavArgs
import com.kyansoftco.instore.ordering.core.model.CustomerInfoArgs
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.ui.KioskFooterUserSession
import com.kyansoftco.instore.ordering.feature.cart.api.OrderCartNavKey
import com.kyansoftco.instore.ordering.feature.login.api.LoginNavKey
import com.kyansoftco.instore.ordering.feature.profile.api.ProfileNavKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val orderCartRepository: OrderCartRepository,
) : ViewModel() {

    private val _events = MutableSharedFlow<MainActivityEvent>()
    val events: SharedFlow<MainActivityEvent> = _events.asSharedFlow()

    private val _startDestination = MutableStateFlow<NavKey?>(null)
    val startDestination: StateFlow<NavKey?> = _startDestination.asStateFlow()

    val userSession = userDataRepository.getUserProfile()
        .filterNotNull()
        .distinctUntilChanged()
        .map { userProfile -> userProfile.toFooterSession() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        determineStartDestination()
        observeTokenExpiry()
    }

    /** Determines the first screen the app should show, based on current login/server or active cart state. */
    private fun determineStartDestination() {
        viewModelScope.launch {
            val userData = userDataRepository.getUserData().firstOrNull()
            val isServerIpSaved = !userData?.serverBaseUrl.isNullOrBlank()
            val isLoggedIn = !userData?.accessToken.isNullOrBlank()

            val destination = when {
                !isServerIpSaved || !isLoggedIn -> LoginNavKey

                orderCartRepository.hasActiveCart() -> {
                    resolveActiveCustomerArgs()?.let { customerArgs ->
                        OrderCartNavKey(
                            customerInfoArgs = customerArgs,
                            orderId = null,
                            isFromStartApp = true,
                        )
                    } ?: ProfileNavKey
                }

                else -> ProfileNavKey
            }

            _startDestination.value = destination
        }
    }

    private suspend fun resolveActiveCustomerArgs(): CustomerInfoArgs? =
        orderCartRepository.getLatestActiveCart()?.customer?.asNavArgs()

    private fun observeTokenExpiry() {
        viewModelScope.launch {
            userDataRepository.isSessionExpired.collect {
                userDataRepository.clearUserProfile()
                userDataRepository.clearAccessToken()
                _events.emit(NavigateToLogin)
            }
        }
    }

    private fun UserSession.toFooterSession(): KioskFooterUserSession = KioskFooterUserSession(
        userDisplayName = "کاربر: $workerFullName",
        storeDisplayName = "فروشگاه: $targetRetailStoreName",
        rmcVersionName = "نسخه RMC: -",
        kioskVersionName = "نسخه دستگاه : ${BuildConfig.VERSION_NAME}",
    )

    fun clearCart() = viewModelScope.launch {
        orderCartRepository.clearCart()
    }
}

sealed interface MainActivityEvent {
    data object NavigateToLogin : MainActivityEvent
}
