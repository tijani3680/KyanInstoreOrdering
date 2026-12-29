package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.data.util.parseIsoToMillisOrNull
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderItemDto
import com.kyansoftco.instore.ordering.core.network.model.BookedOrderResponseDto
import java.math.BigDecimal
import java.math.RoundingMode

private const val PRICE_SCALE = 6

internal fun BookedOrderResponseDto.asCartItemEntities(
    customer: CustomerInfo,
    currentWorkerId: Long,
    currentWorkerName: String,
    fallbackServerTimeMillis: Long,
): List<CartItemEntity> {
    val effectiveCustomer = customer.copy(customerId = customerId ?: customer.customerId)
    val fallbackOrderTimeMillis = parseIsoToMillisOrNull(orderDate) ?: fallbackServerTimeMillis

    return items.map { item ->
        item.toCartItemEntity(
            customer = effectiveCustomer,
            currentWorkerId = currentWorkerId,
            currentWorkerName = currentWorkerName,
            fallbackServerTimeMillis = fallbackOrderTimeMillis,
            rowVersion = rowVersion,
            stepSequence = stepSequence,
        )
    }
}

private fun BookedOrderItemDto.toCartItemEntity(
    customer: CustomerInfo,
    currentWorkerId: Long,
    currentWorkerName: String,
    fallbackServerTimeMillis: Long,
    rowVersion: String?,
    stepSequence: Int,
): CartItemEntity {
    val isSelfLine = workerId == currentWorkerId
    val resolvedSellerName = workerName.trim().ifBlank { currentWorkerName }
    val resolvedTimeMillis = parseIsoToMillisOrNull(workerLastUpdateDate)
        ?: fallbackServerTimeMillis

    val unitPrice = resolveUnitPrice()
    val salePrice = resolveSalePrice(unitPrice)

    val lineItem = CartLineItem(
        itemId = itemId,
        barcode = itemBarcode,
        itemName = itemName,
        imageUrl = null,
        consumerPrice = unitPrice,
        permanentPrice = unitPrice,
        onSalePrice = salePrice,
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
        taxPercent = taxPercent,
        chargePercent = chargePercent,
        overallTaxAmount = overallTaxAmount,
        stepSequence = stepSequence,
    )

    return lineItem.asEntity(
        customer = customer,
        initialServerQuantity = quantity,
        addedAt = resolvedTimeMillis,
    )
}

/** قیمت واحد (نه جمع ردیف). اگر unitAmount نبود، از grossAmount ÷ quantity به‌دست می‌آید. */
private fun BookedOrderItemDto.resolveUnitPrice(): BigDecimal = when {
    unitAmount.signum() > 0 -> unitAmount

    grossAmount.signum() > 0 && quantity.signum() > 0 ->
        grossAmount.divide(quantity, PRICE_SCALE, RoundingMode.HALF_UP)

    else -> BigDecimal.ZERO
}

/**
 * تخفیف سرور (جمع تخفیف ردیف) را به قیمت واحدِ حراج تبدیل می‌کند تا
 * [CartLineItem.discountAmount] همان مقدار سرور را بدهد. بدون تخفیف: null.
 */
private fun BookedOrderItemDto.resolveSalePrice(unitPrice: BigDecimal): BigDecimal? {
    if (discount.signum() <= 0 || quantity.signum() <= 0 || unitPrice.signum() <= 0) return null
    val discountPerUnit = discount.divide(quantity, PRICE_SCALE, RoundingMode.HALF_UP)
    return unitPrice.subtract(discountPerUnit).max(BigDecimal.ZERO)
}
