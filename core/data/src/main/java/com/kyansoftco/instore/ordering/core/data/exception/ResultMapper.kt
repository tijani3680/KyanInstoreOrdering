package com.kyansoftco.instore.ordering.core.data.exception

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException

/** Boundary point: every repository function should end its call chain with this. */
internal fun <T> Result<T>.mapToAppException(): Result<T> {
    val throwable = exceptionOrNull() ?: return this
    return Result.failure(throwable.toMappedAppException())
}

internal fun Throwable.toMappedAppException(): AppException = when (this) {
    is AppException -> this
    is NetworkOperationException -> toAppException()
    else -> Unknown(this)
}
