package com.kyansoftco.instore.ordering.feature.customer.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.profile.api.ProfileNavKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class CustomerNavKey(val sessionId: String) : NavKey {
    companion object {
        fun newSession(): CustomerNavKey = CustomerNavKey(sessionId = UUID.randomUUID().toString())
    }
}

fun Navigator.navigateToCustomerScreen() {
    navigate(CustomerNavKey.newSession())
}

fun Navigator.navigateAndPopUpToCustomerScreen() {
    navigateAndPopUpTo(CustomerNavKey.newSession(), ProfileNavKey, inclusive = false)
}
