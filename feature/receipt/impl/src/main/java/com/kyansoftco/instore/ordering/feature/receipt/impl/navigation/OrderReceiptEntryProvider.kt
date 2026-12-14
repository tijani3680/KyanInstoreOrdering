package com.kyansoftco.instore.ordering.feature.receipt.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.customer.api.navigateAndPopUpToCustomerScreen
import com.kyansoftco.instore.ordering.feature.profile.api.resetToProfileScreen
import com.kyansoftco.instore.ordering.feature.receipt.api.OrderReceiptNavKey
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptScreen

fun EntryProviderScope<NavKey>.orderReceiptEntry(navigator: Navigator) {
    entry<OrderReceiptNavKey> { key ->
        val orderReceiptArgs = key.orderReceiptArgs
        OrderReceiptScreen(
            receipt = orderReceiptArgs,
            onNewOrderClick = {
                navigator.navigateAndPopUpToCustomerScreen()
            },
            onOrdersListClick = {
                navigator.resetToProfileScreen()
            },
        )
    }
}
