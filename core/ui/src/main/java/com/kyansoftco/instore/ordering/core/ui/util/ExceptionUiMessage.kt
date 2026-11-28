package com.kyansoftco.instore.ordering.core.ui.util

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CouldNotGetBusinessDayEndTimeForRetailStore
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceIsNotActive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceNotConfiguredException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceSessionIsInvalid
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidDeviceDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.LocalDateTimeIsDifferentWithServerDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.NoInternet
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
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Timeout
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unauthorized
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.model.exception.AppException.UsernameOrPasswordIsIncorrect

fun AppException.toUiText(): String = when (this) {
    is NoInternet -> UiExceptionMessage.NO_INTERNET
    is InvalidDeviceDateTime -> UiExceptionMessage.DEVICE_TIME_MISMATCH
    is ReferenceCodeAlreadyExists -> UiExceptionMessage.REFERENCE_CODE_EXISTS
    is ServerError -> UiExceptionMessage.ERROR_SERVER_GENERIC
    is Timeout -> UiExceptionMessage.TIMEOUT
    is Unauthorized -> UiExceptionMessage.UNAUTHORIZED
    is Unknown -> UiExceptionMessage.ERROR_UNKNOWN
    is OrderDateInFuture -> UiExceptionMessage.ORDER_DATE_IN_FUTURE
    is DeviceDoesNotExists -> UiExceptionMessage.DEVICE_DOES_NOT_EXIST
    is DeviceIsNotActive -> UiExceptionMessage.DEVICE_IS_NOT_ACTIVE
    is DeviceRetailStoreIdIsNotEqualToCurrentRetailStoreId -> UiExceptionMessage.DEVICE_STORE_MISMATCH
    is DeviceSessionIsInvalid -> UiExceptionMessage.DEVICE_SESSION_INVALID
    is LocalDateTimeIsDifferentWithServerDateTime -> UiExceptionMessage.SERVER_TIME_MISMATCH
    is OperatorDoesNotAssignedToTargetRetailStoreId -> UiExceptionMessage.OPERATOR_NOT_ASSIGNED_TO_STORE
    is RetailStoreDoesNotExists -> UiExceptionMessage.RETAIL_STORE_DOES_NOT_EXIST
    is UsernameOrPasswordIsIncorrect -> UiExceptionMessage.USERNAME_OR_PASSWORD_INCORRECT
    is CouldNotGetBusinessDayEndTimeForRetailStore -> UiExceptionMessage.BUSINESS_DAY_END_TIME_NOT_FOUND
    is SessionAlreadyEnded -> UiExceptionMessage.SESSION_ALREADY_ENDED
    is SessionDoesNotBelongToDevice -> UiExceptionMessage.SESSION_NOT_BELONG_TO_DEVICE
    is SessionDoesNotBelongToOperator -> UiExceptionMessage.SESSION_NOT_BELONG_TO_OPERATOR
    is SessionDoesNotExists -> UiExceptionMessage.SESSION_DOES_NOT_EXIST
    is SessionHasFinishedEndTheSession -> UiExceptionMessage.SESSION_HAS_FINISHED
    is DeviceNotConfiguredException -> UiExceptionMessage.DEVICE_NOT_CONFIGURED
}

internal object UiExceptionMessage {
    const val NO_INTERNET = "اتصال اینترنت برقرار نیست. لطفاً اتصال شبکه را بررسی کنید."
    const val DEVICE_TIME_MISMATCH =
        "ساعت دستگاه با ساعت سرور مطابقت ندارد. لطفاً ساعت دستگاه را تنظیم کنید."
    const val ORDER_DATE_IN_FUTURE = "تاریخ سفارش نمی‌تواند از تاریخ فعلی جلوتر باشد."
    const val TIMEOUT = "پاسخی از سرور دریافت نشد. لطفاً دوباره تلاش کنید."
    const val UNAUTHORIZED = "اعتبار ورود شما منقضی شده است. لطفاً دوباره وارد شوید."

    const val REFERENCE_CODE_EXISTS = "این شماره مرجع قبلاً در سیستم ثبت شده است."
    const val ERROR_SERVER_GENERIC = "خطایی در سرور رخ داده است. لطفاً کمی بعد دوباره تلاش کنید."
    const val ERROR_UNKNOWN = "خطایی غیرمنتظره رخ داده است. لطفاً دوباره تلاش کنید."

    const val DEVICE_DOES_NOT_EXIST = "دستگاه مورد نظر در سیستم یافت نشد."
    const val DEVICE_IS_NOT_ACTIVE = "این دستگاه غیرفعال شده است. لطفاً با پشتیبانی تماس بگیرید."
    const val DEVICE_STORE_MISMATCH = "فروشگاه اختصاص‌یافته به دستگاه با فروشگاه فعلی مطابقت ندارد."
    const val DEVICE_SESSION_INVALID = "اطلاعات ورود دستگاه نامعتبر است. لطفاً دوباره وارد شوید."
    const val SERVER_TIME_MISMATCH = "اختلاف زمانی بین تاریخ دستگاه و سرور وجود دارد."
    const val OPERATOR_NOT_ASSIGNED_TO_STORE = "کاربر جاری به این فروشگاه دسترسی ندارد."
    const val RETAIL_STORE_DOES_NOT_EXIST = "فروشگاه مورد نظر در سیستم یافت نشد."
    const val USERNAME_OR_PASSWORD_INCORRECT = "نام کاربری یا رمز عبور اشتباه است."

    const val BUSINESS_DAY_END_TIME_NOT_FOUND = "دریافت زمان پایان روز کاری فروشگاه انجام نشد."
    const val SESSION_ALREADY_ENDED = "این شیفت کاری قبلاً بسته شده است."
    const val SESSION_NOT_BELONG_TO_DEVICE = "این شیفت کاری متعلق به این دستگاه نیست."
    const val SESSION_NOT_BELONG_TO_OPERATOR = "این شیفت کاری متعلق به این کاربر نیست."
    const val SESSION_DOES_NOT_EXIST = "شیفت کاری فعالی یافت نشد. لطفاً دوباره وارد شوید."
    const val SESSION_HAS_FINISHED = "زمان شیفت کاری به پایان رسیده است. لطفاً شیفت را ببندید."
    const val DEVICE_NOT_CONFIGURED = "اطلاعات دستگاه یافت نشد. لطفاً تنظیمات کیوسک را بررسی کنید."
}
