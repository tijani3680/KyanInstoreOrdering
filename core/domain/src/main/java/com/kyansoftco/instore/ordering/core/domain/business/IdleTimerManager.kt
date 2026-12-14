package com.kyansoftco.instore.ordering.core.domain.business

import com.kyansoftco.instore.ordering.core.common.network.ApplicationScope
import com.kyansoftco.instore.ordering.core.common.network.DefaultDispatcher
import com.kyansoftco.instore.ordering.core.domain.api.AppLogger
import dagger.Reusable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * Manages a single debounced idle timer for the whole app.
 * Call [resetTimer] on any user interaction to restart the countdown;
 * call [stopTimer] to cancel it outright. Emits once via [idleEvent]
 * when the countdown reaches zero without being reset.
 */
@Reusable
class IdleTimerManager @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val appLogger: AppLogger,
) {
    companion object {
        private const val IDLE_TIMER_TAG = "IdleTimerManager"
        private val DEFAULT_IDLE_TIMEOUT: Duration = 3.minutes
    }

    // Volatile since this Singleton may be reset/stopped from different
    // dispatchers/threads across the app, not just the Compose main thread.
    @Volatile
    private var idleJob: Job? = null

    private val _idleEvent = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 1,
    )
    val idleEvent: SharedFlow<Unit> = _idleEvent.asSharedFlow()

    private val defaultDuration: Duration = DEFAULT_IDLE_TIMEOUT

    fun resetTimer(customDuration: Duration? = null) {
        appLogger.d(IDLE_TIMER_TAG, "resetTimer()")

        idleJob?.cancel()
        val duration = customDuration ?: defaultDuration
        idleJob = scope.launch(defaultDispatcher) {
            delay(duration)
            appLogger.d(IDLE_TIMER_TAG, "emit")

            _idleEvent.emit(Unit)
        }
    }

    fun stopTimer() {
        appLogger.d(IDLE_TIMER_TAG, "stopTimer()")
        idleJob?.cancel()
        idleJob = null
    }
}
