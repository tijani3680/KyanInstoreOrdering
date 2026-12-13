package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderItemDto
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

fun BookedOrderResponseDto.asCartItemEntities(
    customer: CustomerInfo,
    currentWorkerId: Long,
    currentWorkerName: String,
    fallbackServerTimeMillis: Long,
): List<CartItemEntity> {
    val effectiveCustomerId = customerId ?: customer.customerId
    val fallbackOrderTimeMillis = parseIsoToMillisOrNull(orderDate) ?: fallbackServerTimeMillis

    return items.map { item ->
        item.toCartItemEntity(
            customer = customer.copy(customerId = effectiveCustomerId),
            currentWorkerId = currentWorkerId,
            currentWorkerName = currentWorkerName,
            fallbackServerTimeMillis = fallbackOrderTimeMillis,
            rowVersion = rowVersion,
        )
    }
}

private fun BookedOrderItemDto.toCartItemEntity(
    customer: CustomerInfo,
    currentWorkerId: Long,
    currentWorkerName: String,
    fallbackServerTimeMillis: Long,
    rowVersion: String?,
): CartItemEntity {
    val isSelfLine = workerId == currentWorkerId
    val resolvedSellerName = workerName.trim().ifBlank { currentWorkerName }
    val resolvedTimeMillis = parseIsoToMillisOrNull(workerLastUpdateDate)
        ?: fallbackServerTimeMillis

    val effectiveGrossPrice = if (grossAmount.signum() > 0) grossAmount else unitAmount

    val lineItem = CartLineItem(
        itemId = itemId,
        barcode = itemBarcode,
        itemName = itemName,
        imageUrl = null,
        consumerPrice = effectiveGrossPrice,
        permanentPrice = effectiveGrossPrice,
        onSalePrice = null,
        onSalePriceEndDate = null,
        shouldShowPrice = quantity.signum() > 0,
        quantity = quantity,
        isEditable = isSelfLine,
        source = CartItemSource.SERVER,
        workerId = workerId,
        orderItemId = null,
        rowVersion = rowVersion,
        workerName = resolvedSellerName,
        serverUpdatedAt = resolvedTimeMillis,
        localUpdatedAt = null,
        initialServerQuantity = quantity,
        isDeleted = false,
        taxPercent = currentTaxPercent,
        chargePercent = currentChargePercent,
        overallTaxAmount = BigDecimal.ZERO,
    )

    return lineItem.asEntity(
        customer = customer,
        initialServerQuantity = quantity,
        addedAt = resolvedTimeMillis,
    )
}

private fun parseIsoToMillisOrNull(iso: String?): Long? {
    val trimmed = iso?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    return runCatching { Instant.parse(trimmed).toEpochMilli() }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(trimmed).toInstant().toEpochMilli() }.getOrNull()
        ?: runCatching {
            LocalDateTime.parse(trimmed).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
}
