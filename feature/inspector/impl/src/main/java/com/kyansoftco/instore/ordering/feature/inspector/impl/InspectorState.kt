package com.kyansoftco.instore.ordering.feature.inspector.impl

import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface InspectorState : State {
    data class Init(
        val isLoading: Boolean = false,
        val networkLogs: List<NetworkLog> = emptyList(),
        val crashLogs: List<CrashLog> = emptyList(),
        val expandedNetworkPath: String? = null,
        val expandedCrashId: Long? = null,
        val networkCount: Int = 0,
        val crashCount: Int = 0,
    ) : InspectorState
}
