package com.kyansoftco.instore.ordering.feature.inspector.api

import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
object InspectorNavKey : NavKey

fun Navigator.navigateToInspectorScreen() {
    navigate(InspectorNavKey)
}
