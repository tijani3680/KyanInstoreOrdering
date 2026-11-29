package com.kyansoftco.instore.ordering.feature.login.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object LoginNavKey : NavKey

fun Navigator.navigateToLoginScreen() {
    navigateAndReplaceTop(LoginNavKey)
}
