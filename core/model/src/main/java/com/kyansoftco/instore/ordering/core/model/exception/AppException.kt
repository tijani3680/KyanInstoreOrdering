package com.kyansoftco.instore.ordering.core.model.exception

/**
 * Every error the rest of the app (ViewModels, use cases) reacts to. Pure Kotlin — no Android,
 * Retrofit, or serialization types — so core:domain has zero infra dependency.
 *
 * Deliberately carries no human-readable message: this app never shows server text, always its
 * own copy, so mapping to displayed text belongs at the UI layer, keyed off these types.
 */
sealed class AppException(cause: Throwable? = null) : Exception(cause) {
    class NoInternet(cause: Throwable? = null) : AppException(cause)
    class Timeout(cause: Throwable? = null) : AppException(cause)
    class DeviceNotConfiguredException(cause: Throwable? = null) : AppException(cause)

    class Unauthorized(cause: Throwable? = null) : AppException(cause)

    // ValidateDeviceDateTimeCommandError & OrderDomainError
    class InvalidDeviceDateTime(cause: Throwable? = null) : AppException(cause)
    class OrderDateInFuture(cause: Throwable? = null) : AppException(cause)
    class ReferenceCodeAlreadyExists(cause: Throwable? = null) : AppException(cause)

    // AuthenticateDeviceCommandError
    class DeviceDoesNotExists(cause: Throwable? = null) : AppException(cause)
    class UsernameOrPasswordIsIncorrect(cause: Throwable? = null) : AppException(cause)
    class OperatorDoesNotAssignedToTargetRetailStoreId(cause: Throwable? = null) : AppException(cause)

    class LocalDateTimeIsDifferentWithServerDateTime(cause: Throwable? = null) : AppException(cause)
    class DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId(cause: Throwable? = null) : AppException(cause)

    class DeviceIsNotActive(cause: Throwable? = null) : AppException(cause)
    class DeviceSessionIsInvalid(cause: Throwable? = null) : AppException(cause)
    class RetailStoreDoesNotExists(cause: Throwable? = null) : AppException(cause)

    // ValidateDeviceOperatorSessionCommandError
    class SessionDoesNotExists(cause: Throwable? = null) : AppException(cause)
    class CouldNotGetBusinessDayEndTimeForRetailStore(cause: Throwable? = null) : AppException(cause)

    class SessionHasFinishedEndTheSession(cause: Throwable? = null) : AppException(cause)
    class SessionDoesNotBelongToDevice(cause: Throwable? = null) : AppException(cause)
    class SessionDoesNotBelongToOperator(cause: Throwable? = null) : AppException(cause)
    class SessionAlreadyEnded(cause: Throwable? = null) : AppException(cause)

    // Barcode and Store
    class InvalidBarcode(cause: Throwable? = null) : AppException(cause)
    class BarcodeNotFound(cause: Throwable? = null) : AppException(cause)
    class ItemIsInactive(cause: Throwable? = null) : AppException(cause)
    class SaleInventoryNotDefined(cause: Throwable? = null) : AppException(cause)
    class ItemHasNoPrice(cause: Throwable? = null) : AppException(cause)
    class EmptyRetailStoreIdNotAllowed(cause: Throwable? = null) : AppException(cause)
    class RemoteServerHasError(cause: Throwable? = null) : AppException(cause)
    class ItemNotFound(cause: Throwable? = null) : AppException(cause)
    class ItemIsNotTemplateItem(cause: Throwable? = null) : AppException(cause)
    class InvalidTemplateLookup(cause: Throwable? = null) : AppException(cause)
    class TemplateIdMismatch(cause: Throwable? = null) : AppException(cause)
    class ExactlyOneOfBarcodeOrItemIdIsRequired(cause: Throwable? = null) : AppException(cause)
    class InvalidTemplate(cause: Throwable? = null) : AppException(cause)
    class InvalidSelectedProperties(cause: Throwable? = null) : AppException(cause)
    class MatchedItemPropertyNotFound(cause: Throwable? = null) : AppException(cause)
    class RetailStoreNotFound(cause: Throwable? = null) : AppException(cause)
    class ItemInventoryStateNotExist(cause: Throwable? = null) : AppException(cause)
    class PageNumberAndPageSizeShouldBeFill(cause: Throwable? = null) : AppException(cause)
    class RetailStoreNotActive(cause: Throwable? = null) : AppException(cause)

    // Create Customer

    class CustomerAlreadyExistsWithThisPhoneNumber(cause: Throwable? = null) : AppException(cause)

    // Order

    class NoBookedOrderFoundForCustomer(cause: Throwable? = null) : AppException(cause)
    class OrderDoesNotExists(cause: Throwable? = null) : AppException(cause)
    class RowVersionDoesntMatch(cause: Throwable? = null) : AppException(cause)
    class WorkerNotFound(cause: Throwable? = null) : AppException(cause)
    class CannotAdjustOrderAtThisStep(cause: Throwable? = null) : AppException(cause)
    class TargetRetailStoreIdDoesNotMatchBookRetailStoreId(cause: Throwable? = null) : AppException(cause)

    class OrderNotFound(cause: Throwable? = null) : AppException(cause)
    class WorkerDoesntExistInOrder(cause: Throwable? = null) : AppException(cause)
    class CantEditOrderInNotBookedStep(cause: Throwable? = null) : AppException(cause)
    class MultipleActiveBookedStepsFound(cause: Throwable? = null) : AppException(cause)

    class CustomerCantHaveDuplicateBookedOrders(cause: Throwable? = null) : AppException(cause)

    /** A 400 whose errorName matched nothing known, or any other unrecognized HTTP code. */
    class ServerError(val httpCode: Int, cause: Throwable? = null) : AppException(cause)

    class Unknown(cause: Throwable? = null) : AppException(cause)
}
