package com.kyansoftco.instore.ordering.feature.login.impl

import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.login.impl.LoginState.Init

sealed interface LoginMutation : Mutation<LoginState> {
    data class SetLoading(val isLoading: Boolean) : LoginMutation
    data class SetServerInfo(val host: String, val port: String, val isHttps: Boolean) :
        LoginMutation

    data class SetUserData(val username: String, val deviceId: String) : LoginMutation

    override fun reduce(state: LoginState): LoginState = when (this) {
        is SetLoading -> when (state) {
            is Init -> state.copy(isLoading = isLoading)
        }

        is SetServerInfo -> when (state) {
            is Init -> state.copy(hostValue = host, portValue = port, isHttps = isHttps)
        }

        is SetUserData -> when (state) {
            is Init -> state.copy(usernameValue = username, deviceIdValue = deviceId)
        }
    }
}
