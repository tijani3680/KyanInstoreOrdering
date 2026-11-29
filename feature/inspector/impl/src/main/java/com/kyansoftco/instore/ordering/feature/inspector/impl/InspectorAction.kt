package com.kyansoftco.instore.ordering.feature.inspector.impl

import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface InspectorAction : Action<InspectorState> {
    data object Init : InspectorAction
    data object BackClicked : InspectorAction
    data object ClearAllLogs : InspectorAction
    data class NetworkItemClicked(val routePath: String) : InspectorAction
    data class CrashItemClicked(val crashId: Long) : InspectorAction
}
