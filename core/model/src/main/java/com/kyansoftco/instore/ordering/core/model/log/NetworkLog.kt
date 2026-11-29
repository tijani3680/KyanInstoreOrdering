package com.kyansoftco.instore.ordering.core.model.log

data class NetworkLog(
    val routePath: String,
    val url: String,
    val method: String,
    val requestBody: String?,
    val responseBody: String,
    val statusCode: Int,
    val timestamp: Long,
)
