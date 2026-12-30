package com.kyansoftco.instore.ordering.core.data.exception

/**
 * The server's stable errorName strings this app currently needs to react to specifically.
 * These are the backend's enum-class names verbatim — keep in sync with backend naming.
 * Add a new entry here (and a matching AppException subclass) whenever a new server error
 * needs dedicated handling instead of falling into the generic AppException.ServerError bucket.
 */
internal enum class KnownApiError(val errorName: String) {
    // ValidateDeviceDateTimeCommandError
    InvalidDeviceDateTime("ValidateDeviceDateTimeCommandError.DeviceDateTimeIsNotValid"),

    // OrderDomainError
    OrderDateInFuture("OrderDomainError.OrderDateCannotBeMoreThanCurrentDate"),
    ReferenceCodeAlreadyExists("OrderDomainError.SomeOfReferenceCodesAlreadyExists"),

    // AuthenticateDeviceCommandError
    DeviceDoesNotExists("AuthenticateDeviceCommandError.DeviceDoesNotExists"),
    UsernameOrPasswordIsIncorrect("AuthenticateDeviceCommandError.UsernameOrPasswordIsIncorrect"),
    OperatorDoesNotAssignedToTargetRetailStoreId("AuthenticateDeviceCommandError.OperatorDoesNotAssignedToTargetRetailStoreId"),
    LocalDateTimeIsDifferentWithServerDateTime("AuthenticateDeviceCommandError.LocalDateTimeIsDifferentWithServerDateTime"),
    DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId(
        "AuthenticateDeviceCommandError.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId",
    ),
    DeviceIsNotActive("AuthenticateDeviceCommandError.DeviceIsNotActive"),
    DeviceSessionIsInvalid("AuthenticateDeviceCommandError.DeviceSessionIsInvalid"),
    RetailStoreDoesNotExists("AuthenticateDeviceCommandError.RetailStoreDoesNotExists"),

    // ValidateDeviceOperatorSessionCommandError
    SessionDoesNotExists("ValidateDeviceOperatorSessionCommandError.SessionDoesNotExists"),
    CouldNotGetBusinessDayEndTimeForRetailStore("ValidateDeviceOperatorSessionCommandError.CouldNotGetBusinessDayEndTimeForRetailStore"),
    SessionHasFinishedEndTheSession("ValidateDeviceOperatorSessionCommandError.SessionHasFinished_EndTheSession"),
    SessionDoesNotBelongToDevice("ValidateDeviceOperatorSessionCommandError.ThisSessionDoesNotBelongsToThisDevice"),
    SessionDoesNotBelongToOperator("ValidateDeviceOperatorSessionCommandError.ThisSessionDoesNotBelongsToThisOperator"),
    SessionAlreadyEnded("ValidateDeviceOperatorSessionCommandError.SessionHasBeenAlreadyEnded"),

    InvalidBarcode("GetSalesMateItemError.InvalidBarcode"),
    BarcodeNotFound("GetSalesMateItemError.BarcodeNotFound"),
    ItemIsInactive("GetSalesMateItemError.ItemIsInactive"),
    SaleInventoryNotDefined("GetSalesMateItemError.SaleInventoryNotDefined"),
    ItemHasNoPrice("GetSalesMateItemError.ItemHasNoPrice"),
    EmptyRetailStoreIdNotAllowed("GetSalesMateItemError.EmptyRetailStoreIdNotAllowed"),
    RemoteServerHasError("GetSalesMateItemError.RemoteServerHasError"),
    ItemNotFound("GetSalesMateItemError.ItemNotFound"),
    ItemIsNotTemplateItem("GetSalesMateItemError.ItemIsNotTemplateItem"),
    InvalidTemplateLookup("GetSalesMateItemError.InvalidTemplateLookup"),
    TemplateIdMismatch("GetSalesMateItemError.TemplateIdMismatch"),
    ExactlyOneOfBarcodeOrItemIdIsRequired("GetSalesMateItemError.ExactlyOneOfBarcodeOrItemIdIsRequired"),
    InvalidTemplate("GetSalesMateItemError.InvalidTemplate"),
    InvalidSelectedProperties("GetSalesMateItemError.InvalidSelectedProperties"),
    MatchedItemPropertyNotFound("GetSalesMateItemError.MatchedItemPropertyNotFound"),
    RetailStoreNotFound("GetSalesMateItemError.RetailStoreNotFound"),
    ItemInventoryStateNotExist("GetSalesMateItemError.ItemInventoryStateNotExist"),
    PageNumberAndPageSizeShouldBeFill("GetSalesMateItemError.PageNumberAndPageSizeShouldBeFill"),
    RetailStoreNotActive("GetSalesMateItemError.RetailStoreNotActive"),

    // Create customer
    CustomerAlreadyExistsWithThisPhoneNumber("CreateCustomerCommandError.CustomerAlreadyExistsWithThisPhoneNumber"),

    // Order
    NoBookedOrderFoundForCustomer("InStoreOrderCommandErrors.NoBookedOrderFoundForCustomer"),
    OrderDoesNotExists("OrderDomainError.OrderDoesNotExists"),
    RowVersionDoesntMatch("OrderDomainError.RowVersionDoesntMatch"),
    WorkerNotFound("InStoreOrderCommandErrors.WorkerNotFound"),
    CannotAdjustOrderAtThisStep("OrderDomainError.CannotAdjustOrderAtThisStep"),
    TargetRetailStoreIdDoesNotMatchBookRetailStoreId("OrderDomainError.TargetRetailStoreIdDoesNotMatchBookRetailStoreId"),
    OrderNotFound("InStoreOrderCommandErrors.OrderNotFound"),
    WorkerDoesntExistInOrder("InStoreOrderCommandErrors.WorkerDoesntExistInOrder"),
    CantEditOrderInNotBookedStep("InStoreOrderCommandErrors.CantEditOrderInNotBookedStep"),
    MultipleActiveBookedStepsFound("InStoreOrderCommandErrors.MultipleActiveBookedStepsFound"),

    CustomerCantHaveDuplicateBookedOrders("OrderDomainError.CustomerCantHaveDuplicateBookedOrders"),

    ;

    companion object {
        fun fromErrorName(errorName: String?): KnownApiError? = entries.firstOrNull { it.errorName == errorName }
    }
}
