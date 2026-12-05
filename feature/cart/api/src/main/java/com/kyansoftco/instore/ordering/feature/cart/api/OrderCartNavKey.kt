package com.kyansoftco.instore.ordering.feature.cart.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object OrderCartNavKey : NavKey

fun Navigator.navigateToOrderCartScreen() {
    navigate(OrderCartNavKey)
}
