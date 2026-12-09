package com.kyansoftco.instore.ordering.feature.profile.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.mappers.asNavArgs
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.cart.api.navigateToOrderCartScreen
import com.kyansoftco.instore.ordering.feature.customer.api.navigateToCustomerScreen
import com.kyansoftco.instore.ordering.feature.login.api.navigateToLoginScreen
import com.kyansoftco.instore.ordering.feature.profile.api.ProfileNavKey
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileScreen

fun EntryProviderScope<NavKey>.profileEntry(navigator: Navigator) {
    entry<ProfileNavKey> {
        ProfileScreen(
            navigateToCustomerScreen = { navigator.navigateToCustomerScreen() },
            onOrderClick = {},
            onOrderEditClick = { customerInfo, orderId ->
                navigator.navigateToOrderCartScreen(customerInfo.asNavArgs(), orderId)
            },
            onLogoutSuccess = { navigator.navigateToLoginScreen() },
        )
    }
}
