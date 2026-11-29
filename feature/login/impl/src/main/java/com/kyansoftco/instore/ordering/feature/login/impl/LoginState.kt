package com.kyansoftco.instore.ordering.feature.login.impl

import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface LoginState : State {
    data class Init(
        val isLoading: Boolean = false,
        // بخش سرور
        val hostValue: String = "",
        val portValue: String = "",
        val isHttps: Boolean = false,
        // بخش کاربر
        val usernameValue: String = "",
        val passwordValue: String = "",
        val deviceIdValue: String = "",
        val deviceName: String = "",
    ) : LoginState
}
