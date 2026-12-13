package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.GeneralTraitModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.network.model.GeneralTraitDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import java.math.BigDecimal

internal fun ProductResponseDto.asExternalModel(): ProductModel = ProductModel(
    itemId = itemId,
    barcode = barcode,
    itemName = name,
    images = images ?: emptyList(),
    description = description,
    consumerPrice = consumerPrice,
    permanentPrice = permanentPrice,
    onSalePrice = onSalePrice,
    onSalePriceEndDate = onSalePriceEndDate,
    quantity = quantity,
    shouldShowPrice = quantity > BigDecimal.ZERO,
    properties = itemTraits.map { it.asExternalModel() },
    lastUpdateTime = System.currentTimeMillis(),
    taxPercent = taxPercent,
    chargePercent = chargePercent,
    overallTaxAmount = overallTaxAmount,
)

internal fun GeneralTraitDto.asExternalModel(): GeneralTraitModel = GeneralTraitModel(
    name = traitName,
    value = traitValue,
)

internal fun ProductModel.asCartLineItem(
    quantity: BigDecimal = BigDecimal.ONE,
    isEditable: Boolean = true,
    source: CartItemSource = CartItemSource.LOCAL,
    orderItemId: Long? = null,
    workerId: Long,
    workerName: String,
    serverUpdatedAt: Long? = null,
    localUpdatedAt: Long? = null,
): CartLineItem = CartLineItem(
    itemId = itemId,
    barcode = barcode,
    itemName = itemName,
    imageUrl = images.firstOrNull(),
    consumerPrice = consumerPrice,
    permanentPrice = permanentPrice,
    onSalePrice = onSalePrice,
    onSalePriceEndDate = onSalePriceEndDate,
    shouldShowPrice = shouldShowPrice,
    quantity = quantity,
    isEditable = isEditable,
    source = source,
    orderItemId = orderItemId,
    serverUpdatedAt = serverUpdatedAt,
    localUpdatedAt = localUpdatedAt,
    workerId = workerId,
    rowVersion = null,
    workerName = workerName,
    taxPercent = taxPercent,
    chargePercent = chargePercent,
    overallTaxAmount = overallTaxAmount,
)
