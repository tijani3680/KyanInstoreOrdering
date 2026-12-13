package com.kyansoftco.instore.ordering.core.data.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock.System

fun LocalDateTime.toIsoString(): String {
    val iso = this.toString().substringBefore(".")
    return if (iso.length == 16) "$iso:00" else iso
}

fun getCurrentIsoDateTime(): String {
    val now = System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return now.toIsoString()
}
