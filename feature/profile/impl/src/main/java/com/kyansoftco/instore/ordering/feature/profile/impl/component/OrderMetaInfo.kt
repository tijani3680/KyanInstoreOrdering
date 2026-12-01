package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.ui.util.toCleanString
import com.kyansoftco.instore.ordering.core.ui.util.toHourMinuteString
import com.kyansoftco.instore.ordering.core.ui.util.toLocalZonedDateTimeOrNull
import com.kyansoftco.instore.ordering.feature.profile.api.R
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private const val META_SEPARATOR = " - "

/**
 * متن اطلاعات جانبی کارت سفارش، مثلاً: «2 قلم - امروز - 10:14 - شماره 216541561»
 *
 * اگر تاریخ سفارش قابل پارس نباشد، بخش‌های «روز» و «ساعت» حذف می‌شوند و بقیه نمایش داده می‌شود.
 */
@Composable
internal fun rememberOrderMetaInfo(order: OrderHistoryModel): String {
    val itemsText = stringResource(
        R.string.feature_profile_api_meta_items_count,
        order.totalQuantities.toCleanString(),
    )
    val orderNumberText = stringResource(
        R.string.feature_profile_api_meta_order_number,
        order.orderId,
    )
    val todayText = stringResource(R.string.feature_profile_api_meta_today)
    val yesterdayText = stringResource(R.string.feature_profile_api_meta_yesterday)

    val dateTime = remember(order.orderData) { order.orderData.toLocalZonedDateTimeOrNull() }

    return remember(itemsText, orderNumberText, todayText, yesterdayText, dateTime) {
        listOfNotNull(
            itemsText,
            dateTime?.toDayLabel(todayText, yesterdayText),
            dateTime?.toHourMinuteString(),
            orderNumberText,
        ).joinToString(META_SEPARATOR)
    }
}

private fun ZonedDateTime.toDayLabel(todayText: String, yesterdayText: String): String {
    val daysAgo = ChronoUnit.DAYS.between(toLocalDate(), LocalDate.now(zone))
    return when {
        daysAgo <= 0L -> todayText
        daysAgo == 1L -> yesterdayText
        else -> formatOtherDate(this)
    }
}

/**
 * TODO: این تابع فقط جای‌نگهدار است و تاریخ میلادی برمی‌گرداند.
 * اینجا کامپوننت/فرمتر تاریخ شمسی خودت را صدا بزن.
 */
private fun formatOtherDate(dateTime: ZonedDateTime): String =
    dateTime.format(DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH))
