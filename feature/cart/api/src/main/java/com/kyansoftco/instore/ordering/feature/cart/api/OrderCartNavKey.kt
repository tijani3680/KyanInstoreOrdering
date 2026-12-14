package com.kyansoftco.instore.ordering.feature.cart.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.model.CustomerInfoArgs
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
data class OrderCartNavKey(
    val customerInfoArgs: CustomerInfoArgs,
    val orderId: String?,
    val isFromStartApp: Boolean = false,
) : NavKey

fun Navigator.navigateToOrderCartScreen(
    customerInfoArgs: CustomerInfoArgs,
    orderId: String? = null,
) {
    navigate(OrderCartNavKey(customerInfoArgs, orderId))
}
