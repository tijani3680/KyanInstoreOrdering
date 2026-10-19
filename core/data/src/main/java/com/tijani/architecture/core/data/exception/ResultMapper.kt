package com.tijani.architecture.core.data.exception

import com.tijani.architecture.core.model.exception.AppException.Unknown
import com.tijani.architecture.core.network.exeption.NetworkOperationException

/** Boundary point: every repository function should end its call chain with this. */
internal fun <T> Result<T>.mapToAppException(): Result<T> {
    val throwable = exceptionOrNull() ?: return this
    val appException = (throwable as? NetworkOperationException)?.toAppException()
        ?: Unknown(throwable)
    return Result.failure(appException)
}
