package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter
import com.kyansoftco.instore.ordering.core.ui.util.toHourMinuteString
import com.kyansoftco.instore.ordering.core.ui.util.toLocalZonedDateTimeOrNull
import com.kyansoftco.instore.ordering.feature.profile.api.R
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale

private const val META_SEPARATOR = " - "

/**
 * متن اطلاعات جانبی کارت سفارش، مثلاً: «امروز - 10:14 - شماره 216541561»
 *
 * اگر تاریخ سفارش قابل پارس نباشد، بخش‌های «روز» و «ساعت» حذف می‌شوند و بقیه نمایش داده می‌شود.
 */
@Composable
internal fun rememberOrderMetaInfo(order: OrderHistoryModel): String {
    val orderNumberText = stringResource(
        R.string.feature_profile_api_meta_order_number,
        order.orderId,
    )
    val todayText = stringResource(R.string.feature_profile_api_meta_today)
    val yesterdayText = stringResource(R.string.feature_profile_api_meta_yesterday)

    val dateTime = remember(order.orderDate) { order.orderDate.toLocalZonedDateTimeOrNull() }

    return remember(orderNumberText, todayText, yesterdayText, dateTime) {
        listOfNotNull(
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

private fun formatOtherDate(dateTime: ZonedDateTime): String {
    val (jy, jm, jd) = JalaliCalendarConverter.toJalali(
        gYear = dateTime.year,
        gMonth = dateTime.monthValue,
        gDay = dateTime.dayOfMonth,
    )
    return String.format(Locale.ENGLISH, "%04d/%02d/%02d", jy, jm, jd)
}
