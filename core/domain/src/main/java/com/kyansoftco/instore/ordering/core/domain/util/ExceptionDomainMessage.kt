package com.kyansoftco.instore.ordering.core.domain.util

import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.model.exception.AppException.InvalidDeviceDateTime
import com.kyansoftco.instore.ordering.core.model.exception.AppException.NoInternet
import com.kyansoftco.instore.ordering.core.model.exception.AppException.OrderDateInFuture
import com.kyansoftco.instore.ordering.core.model.exception.AppException.ReferenceCodeAlreadyExists
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Timeout
import com.kyansoftco.instore.ordering.core.model.exception.AppException.Unauthorized

fun AppException.toPrintableReason(): String = when (this) {
    is NoInternet -> PrintableExceptionMessage.NO_INTERNET
    is Timeout -> PrintableExceptionMessage.TIMEOUT
    is Unauthorized -> PrintableExceptionMessage.UNAUTHORIZED
    is OrderDateInFuture, is InvalidDeviceDateTime -> PrintableExceptionMessage.DEVICE_TIME_MISMATCH
    is ReferenceCodeAlreadyExists -> PrintableExceptionMessage.REFERENCE_CODE_EXISTS
    else -> PrintableExceptionMessage.ERROR_UNKNOWN
}

internal object PrintableExceptionMessage {
    const val NO_INTERNET = "قطعی اینترنت دستگاه"
    const val DEVICE_TIME_MISMATCH = "تاریخ دستگاه با سرور همخوانی ندارد"
    const val TIMEOUT = "عدم پاسخ سرور در زمان مناسب"
    const val UNAUTHORIZED = "عدم احراز هویت دستگاه (نیاز به ورود مجدد)"

    const val REFERENCE_CODE_EXISTS = "شماره مرجع تکراری بود"
    const val ERROR_UNKNOWN = "خطای نامشخص"
}
