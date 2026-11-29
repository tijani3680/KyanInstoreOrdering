package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import kotlinx.coroutines.flow.Flow

interface InspectorRepository {
    fun getNetworkLogs(): Flow<List<NetworkLog>>
    fun getCrashLogs(): Flow<List<CrashLog>>
    suspend fun clearAllLogs()
}
