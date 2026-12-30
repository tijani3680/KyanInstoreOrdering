package com.kyansoftco.instore.ordering.core.ui.util

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.BarcodeNotFound
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CannotAdjustOrderAtThisStep
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CantEditOrderInNotBookedStep
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CouldNotGetBusinessDayEndTimeForRetailStore
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CustomerAlreadyExistsWithThisPhoneNumber
import com.kyansoftco.instore.ordering.core.model.exception.AppException.CustomerCantHaveDuplicateBookedOrders
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceDoesNotExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceIsNotActive
import com.kyansoftco.instore.ordering.core.model.exception.AppException.DeviceNotConfiguredException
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
import com.kyansoftco.instore.ordering.core.model.exception.AppException.NoInternet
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
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Timeout
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unauthorized
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unknown
import com.kyansoftco.instore.ordering.core.model.exception.AppException.UsernameOrPasswordIsIncorrect
import com.kyansoftco.instore.ordering.core.model.exception.AppException.WorkerDoesntExistInOrder
import com.kyansoftco.instore.ordering.core.model.exception.AppException.WorkerNotFound
import com.kyansoftco.instore.ordering.core.ui.util.UiExceptionMessage.CUSTOMER_CANT_HAVE_DUPLICATE_BOOKED_ORDERS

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
    is BarcodeNotFound -> UiExceptionMessage.BARCODE_NOT_FOUND
    is EmptyRetailStoreIdNotAllowed -> UiExceptionMessage.EMPTY_RETAIL_STORE_ID_NOT_ALLOWED
    is ExactlyOneOfBarcodeOrItemIdIsRequired -> UiExceptionMessage.EXACTLY_ONE_OF_BARCODE_OR_ITEM_ID_IS_REQUIRED
    is InvalidBarcode -> UiExceptionMessage.INVALID_BARCODE
    is InvalidSelectedProperties -> UiExceptionMessage.INVALID_SELECTED_PROPERTIES
    is InvalidTemplate -> UiExceptionMessage.INVALID_TEMPLATE
    is InvalidTemplateLookup -> UiExceptionMessage.INVALID_TEMPLATE_LOOKUP
    is ItemHasNoPrice -> UiExceptionMessage.ITEM_HAS_NO_PRICE
    is ItemInventoryStateNotExist -> UiExceptionMessage.ITEM_INVENTORY_STATE_NOT_EXIST
    is ItemIsInactive -> UiExceptionMessage.ITEM_IS_INACTIVE
    is ItemIsNotTemplateItem -> UiExceptionMessage.ITEM_IS_NOT_TEMPLATE_ITEM
    is ItemNotFound -> UiExceptionMessage.ITEM_NOT_FOUND
    is MatchedItemPropertyNotFound -> UiExceptionMessage.MATCHED_ITEM_PROPERTY_NOT_FOUND
    is PageNumberAndPageSizeShouldBeFill -> UiExceptionMessage.PAGE_NUMBER_AND_PAGE_SIZE_SHOULD_BE_FILL
    is RemoteServerHasError -> UiExceptionMessage.REMOTE_SERVER_HAS_ERROR
    is RetailStoreNotFound -> UiExceptionMessage.RETAIL_STORE_NOT_FOUND
    is SaleInventoryNotDefined -> UiExceptionMessage.SALE_INVENTORY_NOT_DEFINED
    is TemplateIdMismatch -> UiExceptionMessage.TEMPLATE_ID_MISMATCH
    is RetailStoreNotActive -> UiExceptionMessage.RETAIL_STORE_NOT_ACTIVE
    is CustomerAlreadyExistsWithThisPhoneNumber -> UiExceptionMessage.CUSTOMER_ALREADY_EXISTS_WITH_THIS_PHONE_NUMBER
    is NoBookedOrderFoundForCustomer -> UiExceptionMessage.NO_BOOKED_ORDER_FOUND_FOR_CUSTOMER
    is CannotAdjustOrderAtThisStep -> UiExceptionMessage.CANNOT_ADJUST_ORDER_AT_THIS_STEP
    is CantEditOrderInNotBookedStep -> UiExceptionMessage.CANT_EDIT_ORDER_IN_NOT_BOOKED_STEP
    is MultipleActiveBookedStepsFound -> UiExceptionMessage.MULTIPLE_ACTIVE_BOOKED_STEPS_FOUND
    is OrderDoesNotExists, is OrderNotFound -> UiExceptionMessage.ORDER_NOT_FOUND
    is RowVersionDoesntMatch -> UiExceptionMessage.ROW_VERSION_DOESNT_MATCH
    is TargetRetailStoreIdDoesNotMatchBookRetailStoreId -> UiExceptionMessage.TARGET_RETAIL_STORE_ID_DOES_NOT_MATCH_BOOK_RETAIL_STORE_ID
    is WorkerDoesntExistInOrder -> UiExceptionMessage.WORKER_DOESNT_EXIST_IN_ORDER
    is WorkerNotFound -> UiExceptionMessage.WORKER_NOT_FOUND
    is CustomerCantHaveDuplicateBookedOrders -> CUSTOMER_CANT_HAVE_DUPLICATE_BOOKED_ORDERS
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

    const val BARCODE_NOT_FOUND = "بارکد واردشده معتبر نیست. لطفاً بارکد را بررسی کنید."
    const val EMPTY_RETAIL_STORE_ID_NOT_ALLOWED =
        "اطلاعات فروشگاه مشخص نشده است. لطفاً مجدداً تلاش کنید."
    const val EXACTLY_ONE_OF_BARCODE_OR_ITEM_ID_IS_REQUIRED =
        "لطفاً بارکد یا شماره کالا را وارد کنید."
    const val INVALID_BARCODE = "بارکد واردشده معتبر نیست. لطفاً بارکد را بررسی کنید."
    const val INVALID_SELECTED_PROPERTIES =
        "مشخصات انتخاب شده معتبر نیستند. لطفا مجددا انتخاب کنید."
    const val INVALID_TEMPLATE = "الگوی کالای موردنظر یافت نشد."
    const val INVALID_TEMPLATE_LOOKUP =
        "تنظیمات الگوی کالا معتبر نیست. لطفاً تنظیمات را بررسی کنید."
    const val ITEM_HAS_NO_PRICE = "برای این کالا قیمت فروش تعریف نشده است."
    const val ITEM_INVENTORY_STATE_NOT_EXIST = "این کالا در انبار فروشگاه تعریف نشده است."
    const val ITEM_IS_INACTIVE = "این کالا غیرفعال است."
    const val ITEM_IS_NOT_TEMPLATE_ITEM = "کالای انتخاب شده از نوع کالای الگو نیست."
    const val ITEM_NOT_FOUND = "کالای موردنظر یافت نشد."
    const val MATCHED_ITEM_PROPERTY_NOT_FOUND = "کالایی با مشخصات انتخاب شده یافت نشد."
    const val PAGE_NUMBER_AND_PAGE_SIZE_SHOULD_BE_FILL =
        "دریافت اطلاعات با مشکل مواجه شد. لطفاً مجدداً تلاش کنید."
    const val REMOTE_SERVER_HAS_ERROR =
        "دریافت اطلاعات با مشکل مواجه شد. لطفاً کمی بعد دوباره تلاش کنید."
    const val RETAIL_STORE_NOT_FOUND = "اطلاعات فروشگاه یافت نشد."
    const val SALE_INVENTORY_NOT_DEFINED = "انبار فروش برای این فروشگاه تعریف نشده است."
    const val TEMPLATE_ID_MISMATCH = "الگوی انتخاب شده با کالای موردنظر مطابقت ندارد."
    const val RETAIL_STORE_NOT_ACTIVE = "فروشگاه فعال نمی باشد."
    const val CUSTOMER_ALREADY_EXISTS_WITH_THIS_PHONE_NUMBER =
        "مشتری با این شماره تلفن قبلاً ثبت شده است."

    const val NO_BOOKED_ORDER_FOUND_FOR_CUSTOMER = "سفارش ثبت شده ای برای این مشتری وجود ندارد."
    const val ROW_VERSION_DOESNT_MATCH = "اطلاعات سفارش به روزرسانی شده است، لطفاً صفحه را مجدداً بارگذاری کنید."
    const val WORKER_NOT_FOUND = "کارمند موردنظر یافت نشد."
    const val CANNOT_ADJUST_ORDER_AT_THIS_STEP = "در مرحله فعلی، امکان ویرایش سفارش وجود ندارد."
    const val TARGET_RETAIL_STORE_ID_DOES_NOT_MATCH_BOOK_RETAIL_STORE_ID = "فروشگاه انتخاب شده با فروشگاه ثبت کننده سفارش مطابقت ندارد."
    const val CANT_EDIT_ORDER_IN_NOT_BOOKED_STEP = "امکان ویرایش سفارش فقط در وضعیت ثبت شده وجود دارد."
    const val MULTIPLE_ACTIVE_BOOKED_STEPS_FOUND = "بیش از یک سفارش فعال برای این مشتری یافت شده است."
    const val ORDER_NOT_FOUND = "سفارش موردنظر یافت نشد."
    const val WORKER_DOESNT_EXIST_IN_ORDER = "کارمند موردنظر در این سفارش وجود ندارد یا قبلاً از سفارش حذف شده است."
    const val CUSTOMER_CANT_HAVE_DUPLICATE_BOOKED_ORDERS = "برای این مشتری سفارش ثبت شده است، لطفاً صفحه را مجدداً بارگذاری کنید."
}
