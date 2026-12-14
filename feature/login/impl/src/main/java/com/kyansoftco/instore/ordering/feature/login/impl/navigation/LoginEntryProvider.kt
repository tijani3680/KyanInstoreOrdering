package com.kyansoftco.instore.ordering.feature.login.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.login.api.LoginNavKey
import com.kyansoftco.instore.ordering.feature.login.impl.LoginScreen
import com.kyansoftco.instore.ordering.feature.profile.api.navigateAndReplaceTopToProfileScreen

fun EntryProviderScope<NavKey>.loginEntry(navigator: Navigator) {
    entry<LoginNavKey> {
        LoginScreen(
            onLoginSuccess = {
                navigator.navigateAndReplaceTopToProfileScreen()
            },
        )
    }
}
