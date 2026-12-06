package com.kyansoftco.instore.ordering.feature.customer.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.mappers.asNavArgs
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.cart.api.navigateToOrderCartScreen
import com.kyansoftco.instore.ordering.feature.customer.api.CustomerNavKey
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerScreen

fun EntryProviderScope<NavKey>.customerEntry(navigator: Navigator) {
    entry<CustomerNavKey> {
        CustomerScreen(
            onBackClick = navigator::goBack,
            onNavigateToOrderCart = { customerInfo ->
                navigator.navigateToOrderCartScreen(customerInfo.asNavArgs())
            },
        )
    }
}
