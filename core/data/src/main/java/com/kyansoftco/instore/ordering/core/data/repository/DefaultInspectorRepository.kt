package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.database.dao.CrashLogDao
import com.kyansoftco.instore.ordering.core.database.dao.NetworkLogDao
import com.kyansoftco.instore.ordering.core.domain.api.InspectorRepository
import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DefaultInspectorRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val networkLogDao: NetworkLogDao,
    private val crashLogDao: CrashLogDao,
) : InspectorRepository {

    override fun getNetworkLogs(): Flow<List<NetworkLog>> =
        networkLogDao.getAllLogs().map { networkLogs -> networkLogs.map { it.asExternalModel() } }
            .flowOn(ioDispatcher)

    override fun getCrashLogs(): Flow<List<CrashLog>> =
        crashLogDao.getAllCrashes().map { crashLogs ->
            crashLogs.map { it.asExternalModel() }
        }.flowOn(ioDispatcher)

    override suspend fun clearAllLogs() = withContext(ioDispatcher) {
        networkLogDao.clearAllLogs()
        crashLogDao.clearAllCrashes()
    }
}
