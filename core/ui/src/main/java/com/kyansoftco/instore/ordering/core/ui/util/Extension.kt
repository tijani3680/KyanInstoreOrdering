package com.kyansoftco.instore.ordering.core.ui.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.time.Clock.System
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val persianLocale = Locale.forLanguageTag("fa-IR")
private val HourMinuteFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

/**
 * Extension function on [Int] to create a countdown flow.
 * Example: 10.countdownTo(0)
 */
fun Int.countdownTo(
    to: Int = 0,
    period: Duration = 1.seconds,
): Flow<Int> = flow {
    for (i in this@countdownTo downTo to) {
        emit(i)
        if (i > to) {
            delay(period)
        }
    }
}

fun LocalDateTime.toIsoString(): String {
    val iso = this.toString().substringBefore(".")
    return if (iso.length == 16) "$iso:00" else iso
}

fun getCurrentIsoDateTime(): String {
    val now = System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return now.toIsoString()
}

fun Long.toFormattedTime(): String {
    return SimpleDateFormat("HH:mm", persianLocale).format(Date(this))
}

/** پارس یک تاریخ ISO با offset (مثل 2026-12-01T10:14:00+03:30) به ساعت محلی دستگاه؛ اگر نامعتبر بود null. */
fun String.toLocalZonedDateTimeOrNull(zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime? =
    runCatching { OffsetDateTime.parse(this).atZoneSameInstant(zone) }.getOrNull()

/** ساعت و دقیقه با ارقام انگلیسی، مثل 10:14. (برخلاف Long.toFormattedTime که ارقام فارسی می‌دهد.) */
fun ZonedDateTime.toHourMinuteString(): String = format(HourMinuteFormatter)

/**
 * حذف صفرهای اعشاری اضافی از BigDecimal برای نمایش تمیز در UI
 * مثال: 16.000 -> 16
 * مثال: 1.500 -> 1.5
 * مثال: 0.000 -> 0
 */
fun BigDecimal.toCleanString(): String {
    return try {
        this.stripTrailingZeros().toPlainString()
    } catch (e: Exception) {
        this.toPlainString()
    }
}
