package com.kyansoftco.instore.ordering.feature.cart.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.mappers.asExternalModel
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.cart.api.OrderCartNavKey
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartScreen
import com.kyansoftco.instore.ordering.feature.profile.api.navigateAndReplaceTopToProfileScreen
import com.kyansoftco.instore.ordering.feature.receipt.api.navigateToOrderReceiptScreen

fun EntryProviderScope<NavKey>.orderCartEntry(navigator: Navigator) {
    entry<OrderCartNavKey> { key ->
        val customerInfo = key.customerInfoArgs.asExternalModel()
        val orderId = key.orderId
        val fromStartApp = key.isFromStartApp
        OrderCartScreen(
            orderId,
            customerInfo,
            onBackClick = {
                if (fromStartApp) navigator.navigateAndReplaceTopToProfileScreen() else navigator.goBack()
            },
            onNavigateToReceipt = { orderReceiptArgs ->
                navigator.navigateToOrderReceiptScreen(orderReceiptArgs)
            },
        )
    }
}
