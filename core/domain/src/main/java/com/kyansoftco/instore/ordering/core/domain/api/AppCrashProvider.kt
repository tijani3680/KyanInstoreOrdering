package com.kyansoftco.instore.ordering.core.domain.api

interface AppCrashProvider {
    fun initialize()

    suspend fun exceptionCaptured(throwable: Throwable)

    suspend fun deleteOldCrashes()
}
