package com.kyansoftco.instore.ordering.feature.profile.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object ProfileNavKey : NavKey

fun Navigator.navigateToProfileScreen() {
    navigateAndReplaceTop(ProfileNavKey)
}
