package com.kyansoftco.instore.ordering.feature.inspector.impl

import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorState.Init

sealed interface InspectorMutation : Mutation<InspectorState> {
    data class LogsLoaded(
        val networkLogs: List<NetworkLog>,
        val crashLogs: List<CrashLog>,
    ) : InspectorMutation

    data class ToggleNetworkExpanded(val routePath: String) : InspectorMutation
    data class ToggleCrashExpanded(val crashId: Long) : InspectorMutation

    override fun reduce(state: InspectorState): InspectorState = when (this) {
        is LogsLoaded -> when (state) {
            is Init -> state.copy(
                isLoading = false,
                networkLogs = networkLogs,
                crashLogs = crashLogs,
                networkCount = networkLogs.size,
                crashCount = crashLogs.size,
            )
        }

        is ToggleCrashExpanded -> when (state) {
            is Init -> {
                val newExpanded = if (state.expandedCrashId == crashId) null else crashId
                state.copy(expandedCrashId = newExpanded)
            }
        }

        is ToggleNetworkExpanded -> when (state) {
            is Init -> {
                val newExpanded = if (state.expandedNetworkPath == routePath) null else routePath
                state.copy(expandedNetworkPath = newExpanded)
            }
        }
    }
}
