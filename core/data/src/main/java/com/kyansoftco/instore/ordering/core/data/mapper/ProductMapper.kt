package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.GeneralTraitModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.network.model.GeneralTraitDto
import com.kyansoftco.instore.ordering.core.network.model.ProductResponseDto
import java.math.BigDecimal

internal fun ProductResponseDto.asExternalModel(nowMillis: Long = System.currentTimeMillis()): ProductModel = ProductModel(
    itemId = itemId,
    barcode = barcode,
    itemName = name,
    images = images.orEmpty(),
    description = description,
    consumerPrice = consumerPrice.max(BigDecimal.ZERO),
    permanentPrice = permanentPrice.max(BigDecimal.ZERO),
    onSalePrice = onSalePrice?.takeIf { it.signum() > 0 },
    onSalePriceEndDate = onSalePriceEndDate,
    quantity = quantity,
    shouldShowPrice = quantity > BigDecimal.ZERO,
    properties = itemTraits.map { it.asExternalModel() },
    lastUpdateTime = nowMillis,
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
    stepSequence = 1,
    rowVersion = null,
    workerName = workerName,
    taxPercent = taxPercent,
    chargePercent = chargePercent,
    overallTaxAmount = overallTaxAmount,
)
