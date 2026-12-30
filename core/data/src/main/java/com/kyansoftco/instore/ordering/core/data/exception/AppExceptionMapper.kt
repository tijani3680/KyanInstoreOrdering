package com.kyansoftco.instore.ordering.core.data.exception

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.BarcodeNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CannotAdjustOrderAtThisStep
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CantEditOrderInNotBookedStep
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CouldNotGetBusinessDayEndTimeForRetailStore
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CustomerAlreadyExistsWithThisPhoneNumber
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CustomerCantHaveDuplicateBookedOrders
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceIsNotActive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceSessionIsInvalid
import com.kyansoftco.instore.ordering.core.model.exception.AppException.EmptyRetailStoreIdNotAllowed
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ExactlyOneOfBarcodeOrItemIdIsRequired
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidBarcode
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidDeviceDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidSelectedProperties
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidTemplate
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidTemplateLookup
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ItemHasNoPrice
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ItemInventoryStateNotExist
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ItemIsInactive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ItemIsNotTemplateItem
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ItemNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.LocalDateTimeIsDifferentWithServerDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.MatchedItemPropertyNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.MultipleActiveBookedStepsFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.NoBookedOrderFoundForCustomer
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OperatorDoesNotAssignedToTargetRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OrderDateInFuture
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OrderDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OrderNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.PageNumberAndPageSizeShouldBeFill
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ReferenceCodeAlreadyExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RemoteServerHasError
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RetailStoreDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RetailStoreNotActive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RetailStoreNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.RowVersionDoesntMatch
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SaleInventoryNotDefined
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ServerError
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionAlreadyEnded
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotBelongToDevice
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotBelongToOperator
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.SessionHasFinishedEndTheSession
import com.kyansoftco.instore.ordering.core.model.exception.AppException.TargetRetailStoreIdDoesNotMatchBookRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.TemplateIdMismatch
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unauthorized
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.model.exception.AppException.UsernameOrPasswordIsIncorrect
import com.kyansoftco.instore.ordering.core.model.exception.AppException.WorkerDoesntExistInOrder
import com.kyansoftco.instore.ordering.core.model.exception.AppException.WorkerNotFound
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

    KnownApiError.InvalidBarcode -> InvalidBarcode()

    KnownApiError.BarcodeNotFound -> BarcodeNotFound()

    KnownApiError.ItemIsInactive -> ItemIsInactive()

    KnownApiError.SaleInventoryNotDefined -> SaleInventoryNotDefined()

    KnownApiError.ItemHasNoPrice -> ItemHasNoPrice()

    KnownApiError.EmptyRetailStoreIdNotAllowed -> EmptyRetailStoreIdNotAllowed()

    KnownApiError.RemoteServerHasError -> RemoteServerHasError()

    KnownApiError.ItemNotFound -> ItemNotFound()

    KnownApiError.ItemIsNotTemplateItem -> ItemIsNotTemplateItem()

    KnownApiError.InvalidTemplateLookup -> InvalidTemplateLookup()

    KnownApiError.TemplateIdMismatch -> TemplateIdMismatch()

    KnownApiError.ExactlyOneOfBarcodeOrItemIdIsRequired -> ExactlyOneOfBarcodeOrItemIdIsRequired()

    KnownApiError.InvalidTemplate -> InvalidTemplate()

    KnownApiError.InvalidSelectedProperties -> InvalidSelectedProperties()

    KnownApiError.MatchedItemPropertyNotFound -> MatchedItemPropertyNotFound()

    KnownApiError.RetailStoreNotFound -> RetailStoreNotFound()

    KnownApiError.ItemInventoryStateNotExist -> ItemInventoryStateNotExist()

    KnownApiError.PageNumberAndPageSizeShouldBeFill -> PageNumberAndPageSizeShouldBeFill()

    KnownApiError.RetailStoreNotActive -> RetailStoreNotActive()

    KnownApiError.CustomerAlreadyExistsWithThisPhoneNumber -> CustomerAlreadyExistsWithThisPhoneNumber()

    KnownApiError.NoBookedOrderFoundForCustomer -> NoBookedOrderFoundForCustomer()

    KnownApiError.OrderDoesNotExists -> OrderDoesNotExists()

    KnownApiError.RowVersionDoesntMatch -> RowVersionDoesntMatch()

    KnownApiError.WorkerNotFound -> WorkerNotFound()

    KnownApiError.CannotAdjustOrderAtThisStep -> CannotAdjustOrderAtThisStep()

    KnownApiError.TargetRetailStoreIdDoesNotMatchBookRetailStoreId -> TargetRetailStoreIdDoesNotMatchBookRetailStoreId()

    KnownApiError.OrderNotFound -> OrderNotFound()

    KnownApiError.WorkerDoesntExistInOrder -> WorkerDoesntExistInOrder()

    KnownApiError.CantEditOrderInNotBookedStep -> CantEditOrderInNotBookedStep()

    KnownApiError.MultipleActiveBookedStepsFound -> MultipleActiveBookedStepsFound()

    KnownApiError.CustomerCantHaveDuplicateBookedOrders -> CustomerCantHaveDuplicateBookedOrders()
}
