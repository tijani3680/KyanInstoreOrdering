package com.tijani.architecture.core.domain.business

import com.tijani.architecture.core.common.network.ApplicationScope
import com.tijani.architecture.core.common.network.IoDispatcher
import com.tijani.architecture.core.domain.api.IpInfoRepository
import dagger.Lazy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleManager @Inject constructor(
    private val ipInfoRepository: Lazy<IpInfoRepository>,
    @param:ApplicationScope private val scope: CoroutineScope,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    // // Note: We should never cancel the scope and in managers we are only allowed to cancel the job.

    private var sampleJob: Job? = null

    suspend fun init() {
        sampleJob?.cancelAndJoin()
        sampleJob = scope.launch(ioDispatcher) {
            // / DO Somethings
            println("SampleManagerLog init()")
        }
    }
}
