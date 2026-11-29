package com.kyansoftco.instore.ordering.core.model.log

data class CrashLog(
    val id: Long,
    val exceptionName: String,
    val exceptionMessage: String,
    val stackTrace: String,
    val timestamp: Long,
)
