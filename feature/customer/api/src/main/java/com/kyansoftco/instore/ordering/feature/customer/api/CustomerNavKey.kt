package com.kyansoftco.instore.ordering.feature.customer.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object CustomerNavKey : NavKey

fun Navigator.navigateToCustomerScreen() {
    navigate(CustomerNavKey)
}
