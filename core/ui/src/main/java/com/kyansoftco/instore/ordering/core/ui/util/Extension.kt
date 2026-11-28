package com.kyansoftco.instore.ordering.core.ui.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock.System
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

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
