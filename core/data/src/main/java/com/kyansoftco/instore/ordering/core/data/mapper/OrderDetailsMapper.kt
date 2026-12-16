package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.OrderDetails
import com.kyansoftco.instore.ordering.core.model.OrderDetailsLine
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderItemDto
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/**
 * @param currentWorkerId شناسه‌ی اپراتور فعلی (از دیتابیس)؛ ردیف‌هایی که [BookedOrderItemDto.workerId]
 * آن‌ها با این مقدار برابر باشد «ردیف خودی» حساب می‌شوند.
 */
internal fun BookedOrderResponseDto.asExternalModel(currentWorkerId: Long): OrderDetails {
    val lines = items.map { it.asOrderDetailsLine(currentWorkerId) }

    return OrderDetails(
        orderId = orderId.orEmpty(),
        externalCode = externalCode,
        stepType = CustomOrderStepType.fromValue(stepType),
        customerId = customerId,
        customerName = customerName.trim(),
        description = description,
        registeredByName = bookDetail?.bookOperatorDisplayName.orEmpty().trim(),
        createdAt = parseIsoToMillisOrNull(bookDetail?.bookDateTime)
            ?: parseIsoToMillisOrNull(orderDate),
        lastUpdatedAt = lines.mapNotNull { it.lastUpdatedAt }.maxOrNull(),
        rowVersion = rowVersion,
        lines = lines,
        totalAmount = totalAmount,
        totalDiscount = totalDiscount,
    )
}

private fun BookedOrderItemDto.asOrderDetailsLine(currentWorkerId: Long): OrderDetailsLine =
    OrderDetailsLine(
        itemId = itemId,
        barcode = itemBarcode,
        itemName = itemName,
        quantity = quantity,
        unitPrice = unitAmount,
        discount = discount,
        lineAmount = lineAmount,
        workerId = workerId,
        workerName = workerName.trim(),
        isOwnLine = workerId == currentWorkerId,
        lastUpdatedAt = parseIsoToMillisOrNull(workerLastUpdateDate),
    )

private fun parseIsoToMillisOrNull(iso: String?): Long? {
    val trimmed = iso?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    return runCatching { Instant.parse(trimmed).toEpochMilli() }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(trimmed).toInstant().toEpochMilli() }.getOrNull()
        ?: runCatching {
            LocalDateTime.parse(trimmed).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
}
