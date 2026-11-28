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
    DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId("AuthenticateDeviceCommandError.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId"),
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
    ;

    companion object {
        fun fromErrorName(errorName: String?): KnownApiError? =
            entries.firstOrNull { it.errorName == errorName }
    }
}
