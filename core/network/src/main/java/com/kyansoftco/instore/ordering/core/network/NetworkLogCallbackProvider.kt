package com.kyansoftco.instore.ordering.core.network

interface NetworkLogCallbackProvider {
    fun onApiCallCaptured(
        routePath: String,
        url: String,
        method: String,
        requestBody: String?,
        responseBody: String,
        statusCode: Int,
        timestamp: Long,
    )

    fun onApiExceptionCaptured(throwable: Throwable)
}
