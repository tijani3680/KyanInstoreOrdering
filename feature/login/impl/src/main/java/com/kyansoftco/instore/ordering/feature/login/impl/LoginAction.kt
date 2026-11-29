package com.kyansoftco.instore.ordering.feature.login.impl

import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface LoginAction : Action<LoginState> {
    data object LoadData : LoginAction
    data class LoginWithServerConfig(
        val host: String,
        val port: String,
        val username: String,
        val password: String,
        val deviceId: String,
    ) : LoginAction
}
