package com.kyansoftco.instore.ordering.core.data.util

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/**
 * تبدیل رشته تاریخ/زمان ISO به میلی‌ثانیه از Epoch.
 * در صورت خالی بودن یا نامعتبر بودن فرمت، `null` برمی‌گرداند.
 */
fun parseIsoToMillisOrNull(
    iso: String?,
    zoneId: ZoneId = ZoneId.systemDefault(),
): Long? {
    val trimmed = iso?.trim().orEmpty()
    if (trimmed.isEmpty()) return null

    return runCatching { Instant.parse(trimmed).toEpochMilli() }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(trimmed).toInstant().toEpochMilli() }.getOrNull()
        ?: runCatching {
            LocalDateTime.parse(trimmed).atZone(zoneId).toInstant().toEpochMilli()
        }.getOrNull()
}
