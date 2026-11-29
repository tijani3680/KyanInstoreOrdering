package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.CrashLogEntity
import com.kyansoftco.instore.ordering.core.database.entity.NetworkLogEntity
import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog

internal fun NetworkLogEntity.asExternalModel() = NetworkLog(
    routePath = routePath,
    url = url,
    method = method,
    requestBody = requestBody,
    responseBody = responseBody,
    statusCode = statusCode,
    timestamp = timestamp,
)

internal fun CrashLogEntity.asExternalModel() = CrashLog(
    id = id,
    exceptionName = exceptionName,
    exceptionMessage = exceptionMessage,
    stackTrace = stackTrace,
    timestamp = timestamp,
)
