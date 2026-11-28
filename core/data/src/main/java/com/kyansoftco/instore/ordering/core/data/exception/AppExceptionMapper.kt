package com.kyansoftco.instore.ordering.core.data.exception

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CouldNotGetBusinessDayEndTimeForRetailStore
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceIsNotActive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceSessionIsInvalid
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidDeviceDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.LocalDateTimeIsDifferentWithServerDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OperatorDoesNotAssignedToTargetRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OrderDateInFuture
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ReferenceCodeAlreadyExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RetailStoreDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ServerError
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionAlreadyEnded
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotBelongToDevice
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotBelongToOperator
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionHasFinishedEndTheSession
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unauthorized
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.model.exception.AppException.UsernameOrPasswordIsIncorrect
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Http
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.NoInternet
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Timeout
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Unexpected

internal fun NetworkOperationException.toAppException(): AppException = when (this) {
    is NoInternet -> AppException.NoInternet(this)
    is Timeout -> AppException.Timeout(this)
    is Unexpected -> Unknown(this)
    is Http -> toAppException()
}

private fun Http.toAppException(): AppException = when (httpCode) {
    401 -> Unauthorized(this)

    400 -> KnownApiError.fromErrorName(errorName)?.toAppException(this)
        ?: ServerError(httpCode, this)

    else -> ServerError(httpCode, this)
}

private fun KnownApiError.toAppException(cause: Throwable): AppException = when (this) {
    KnownApiError.InvalidDeviceDateTime -> InvalidDeviceDateTime(cause)

    KnownApiError.OrderDateInFuture -> OrderDateInFuture(cause)

    KnownApiError.ReferenceCodeAlreadyExists -> ReferenceCodeAlreadyExists(cause)

    KnownApiError.DeviceDoesNotExists -> DeviceDoesNotExists(cause)

    KnownApiError.UsernameOrPasswordIsIncorrect -> UsernameOrPasswordIsIncorrect(cause)

    KnownApiError.OperatorDoesNotAssignedToTargetRetailStoreId -> OperatorDoesNotAssignedToTargetRetailStoreId(
        cause,
    )

    KnownApiError.LocalDateTimeIsDifferentWithServerDateTime -> LocalDateTimeIsDifferentWithServerDateTime(
        cause,
    )

    KnownApiError.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId -> DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId(
        cause,
    )

    KnownApiError.DeviceIsNotActive -> DeviceIsNotActive(cause)

    KnownApiError.DeviceSessionIsInvalid -> DeviceSessionIsInvalid(cause)

    KnownApiError.RetailStoreDoesNotExists -> RetailStoreDoesNotExists(cause)

    KnownApiError.SessionDoesNotExists -> SessionDoesNotExists(cause)

    KnownApiError.CouldNotGetBusinessDayEndTimeForRetailStore -> CouldNotGetBusinessDayEndTimeForRetailStore(
        cause,
    )

    KnownApiError.SessionHasFinishedEndTheSession -> SessionHasFinishedEndTheSession(cause)

    KnownApiError.SessionDoesNotBelongToDevice -> SessionDoesNotBelongToDevice(cause)

    KnownApiError.SessionDoesNotBelongToOperator -> SessionDoesNotBelongToOperator(cause)

    KnownApiError.SessionAlreadyEnded -> SessionAlreadyEnded(cause)
}
