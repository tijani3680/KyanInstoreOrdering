package com.kyansoftco.instore.ordering.feature.inspector.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.inspector.api.InspectorNavKey
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorScreen

fun EntryProviderScope<NavKey>.inspectorEntry(navigator: Navigator) {
    entry<InspectorNavKey> {
        InspectorScreen(
            onBackClick = navigator::goBack,
        )
    }
}
