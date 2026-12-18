package com.kyansoftco.instore.ordering.core.data.provider

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.database.dao.CrashLogDao
import com.kyansoftco.instore.ordering.core.database.entity.CrashLogEntity
import com.kyansoftco.instore.ordering.core.domain.api.AppCrashProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DefaultAppCrashProvider @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val crashLogDao: CrashLogDao,
) : AppCrashProvider {

    private val isInitialized = AtomicBoolean(false)

    override fun initialize() {
        if (!isInitialized.compareAndSet(false, true)) return

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val entity = throwable.toCrashLogEntity()

                val worker = Thread {
                    try {
                        crashLogDao.insertCrashSync(entity)
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
                worker.start()
                worker.join(INSERT_TIMEOUT_MS)
            } catch (e: Throwable) {
                e.printStackTrace()
            }

            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    override suspend fun exceptionCaptured(throwable: Throwable) {
        try {
            withContext(ioDispatcher) {
                crashLogDao.insertCrash(throwable.toCrashLogEntity())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    override suspend fun deleteOldCrashes() {
        runCatching {
            withContext(ioDispatcher) {
                val cutoff = System.currentTimeMillis() - RETENTION_MS
                crashLogDao.deleteCrashesOlderThan(cutoff)
            }
        }.onFailure {  }
    }

    private fun Throwable.toCrashLogEntity(): CrashLogEntity = CrashLogEntity(
        exceptionName = javaClass.simpleName,
        exceptionMessage = message.orEmpty(),
        stackTrace = stackTraceToString().take(MAX_STACK_TRACE_LENGTH),
        timestamp = System.currentTimeMillis(),
    )

    private companion object {
        const val INSERT_TIMEOUT_MS = 2_000L
        const val MAX_STACK_TRACE_LENGTH = 2_000
        val RETENTION_MS: Long = TimeUnit.DAYS.toMillis(60)
    }
}
