package com.kyansoftco.instore.ordering.core.data.provider

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.database.dao.NetworkLogDao
import com.kyansoftco.instore.ordering.core.database.entity.NetworkLogEntity
import com.kyansoftco.instore.ordering.core.domain.api.AppCrashProvider
import com.kyansoftco.instore.ordering.core.network.NetworkLogCallbackProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class LogCallbackProvider @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val crashProvider: AppCrashProvider,
    private val networkLogDao: NetworkLogDao,
) : NetworkLogCallbackProvider {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    override fun onApiCallCaptured(
        routePath: String,
        url: String,
        method: String,
        requestBody: String?,
        responseBody: String,
        statusCode: Int,
        timestamp: Long,
    ) {
        scope.launch {
            networkLogDao.insertLog(
                NetworkLogEntity(
                    routePath = routePath,
                    url = url,
                    method = method,
                    requestBody = requestBody,
                    responseBody = responseBody,
                    statusCode = statusCode,
                    timestamp = timestamp,
                ),
            )
        }
    }

    override fun onApiExceptionCaptured(throwable: Throwable) {
        scope.launch { crashProvider.exceptionCaptured(throwable) }
    }
}
