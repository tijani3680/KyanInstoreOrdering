package com.kyansoftco.instore.ordering.feature.receipt.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object OrderReceiptNavKey : NavKey

fun Navigator.navigateToOrderReceiptScreen() {
    navigate(OrderReceiptNavKey)
}
