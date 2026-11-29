package com.kyansoftco.instore.ordering.core.domain.interactor

import com.kyansoftco.instore.ordering.core.domain.api.DeviceConfigRepository
import com.kyansoftco.instore.ordering.core.domain.interactor.PreOrderCheckResult.Failed
import com.kyansoftco.instore.ordering.core.domain.interactor.PreOrderCheckResult.Ready
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import javax.inject.Inject

/**
 * Runs the two checks required before starting an order, in sequence: device time first, then
 * operator session. Intentionally sequential, not parallel — a stale device clock is the more
 * likely root cause and should be surfaced before a second, potentially confusing error about
 * the operator session. If the device time check fails, the session check is skipped entirely.
 */
class ValidateDeviceAndOperatorSessionInteractor @Inject constructor(
    private val deviceConfigRepository: DeviceConfigRepository,
) {
    suspend operator fun invoke(deviceDateTime: String): PreOrderCheckResult {
        val deviceTimeError =
            deviceConfigRepository.validateDeviceDate(deviceDateTime).exceptionOrNull()
        if (deviceTimeError != null) {
            return Failed(deviceTimeError.toAppException())
        }

        val sessionError = deviceConfigRepository.validateOperatorSession().exceptionOrNull()
        if (sessionError != null) {
            return Failed(sessionError.toAppException())
        }

        return Ready
    }

    private fun Throwable.toAppException(): AppException = this as? AppException ?: Unknown(this)
}

sealed interface PreOrderCheckResult {
    data object Ready : PreOrderCheckResult
    data class Failed(val error: AppException) : PreOrderCheckResult
}
