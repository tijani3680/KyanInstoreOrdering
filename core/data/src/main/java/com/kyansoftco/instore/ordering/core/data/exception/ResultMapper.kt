package com.kyansoftco.instore.ordering.core.data.exception

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException

/** Boundary point: every repository function should end its call chain with this. */
internal fun <T> Result<T>.mapToAppException(): Result<T> {
    val throwable = exceptionOrNull() ?: return this

    // خطای دامنه‌ای که خودمان پرتاب کرده‌ایم (مثل NoValidPaymentMethodException) باید دست‌نخورده برسد.
    if (throwable is AppException) return this

    val appException = (throwable as? NetworkOperationException)?.toAppException()
        ?: Unknown(throwable)
    return Result.failure(appException)
}
