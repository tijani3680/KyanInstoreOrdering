package com.kyansoftco.instore.ordering.feature.receipt.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
data class OrderReceiptNavKey(val orderReceiptArgs: OrderReceiptArgs) : NavKey

fun Navigator.navigateToOrderReceiptScreen(orderReceiptArgs: OrderReceiptArgs) {
    navigateAndReplaceTop(OrderReceiptNavKey(orderReceiptArgs))
}
