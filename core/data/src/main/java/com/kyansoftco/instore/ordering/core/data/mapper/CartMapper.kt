package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.model.util.MONEY_SCALE
import java.math.BigDecimal

/** ترتیب ردیف‌ها همان ترتیب دائو است (جای ثابت)؛ این‌جا دوباره مرتب نمی‌شود. */
internal fun List<CartItemEntity>.asShoppingCart(
    taxCalculationMethod: TaxCalculationMethod,
    localCurrencyDecimalDigits: Int = MONEY_SCALE,
): ShoppingCart? {
    val latestEntity = maxByOrNull { it.effectiveUpdatedAt } ?: return null
    return ShoppingCart(
        customer = latestEntity.asCustomerInfo(),
        lineItems = map(CartItemEntity::asExternalModel),
        taxCalculationMethod = taxCalculationMethod,
        localCurrencyDecimalDigits = localCurrencyDecimalDigits,
    )
}

internal fun CartItemEntity.asExternalModel(): CartLineItem = CartLineItem(
    itemId = itemId,
    barcode = barcode,
    itemName = itemName,
    imageUrl = imageUrl,
    consumerPrice = consumerPrice,
    permanentPrice = permanentPrice,
    onSalePrice = onSalePrice,
    onSalePriceEndDate = onSalePriceEndDate,
    taxPercent = taxPercent,
    chargePercent = chargePercent,
    overallTaxAmount = overallTaxAmount,
    shouldShowPrice = quantity > BigDecimal.ZERO,
    quantity = quantity,
    isEditable = isEditable,
    source = source,
    orderItemId = orderItemId,
    serverUpdatedAt = serverUpdatedAt,
    localUpdatedAt = localUpdatedAt,
    workerId = workerId,
    workerName = workerName,
    rowVersion = rowVersion,
    stepSequence = stepSequence,
    initialServerQuantity = initialServerQuantity,
    isDeleted = isDeleted,
)

internal fun CartItemEntity.asCustomerInfo(): CustomerInfo = CustomerInfo(
    customerId = customerId,
    firstName = customerFirstName,
    lastName = customerLastName,
    phoneNumber = customerPhoneNumber,
    nationalId = customerNationalId,
)

/**
 * فقط برای ردیفِ «جدید» استفاده شود: ردیف سروریِ تازه از API، یا ردیف لوکالِ تازه از اسکن.
 */
internal fun CartLineItem.asEntity(
    customer: CustomerInfo,
    initialServerQuantity: BigDecimal? = if (source == CartItemSource.SERVER) quantity else null,
    addedAt: Long = localUpdatedAt ?: serverUpdatedAt ?: 0L,
): CartItemEntity {
    require(isEditable || source == CartItemSource.SERVER) {
        "A read-only line must come from the server"
    }
    return CartItemEntity(
        customerId = customer.customerId,
        customerNationalId = customer.nationalId,
        itemId = itemId,
        lineKey = lineKey,
        customerFirstName = customer.firstName,
        customerLastName = customer.lastName,
        customerPhoneNumber = customer.phoneNumber,
        workerId = workerId,
        orderItemId = orderItemId,
        barcode = barcode,
        itemName = itemName,
        imageUrl = imageUrl,
        rowVersion = rowVersion,
        stepSequence = stepSequence,
        consumerPrice = consumerPrice,
        permanentPrice = permanentPrice,
        onSalePrice = onSalePrice,
        onSalePriceEndDate = onSalePriceEndDate,
        taxPercent = taxPercent,
        chargePercent = chargePercent,
        overallTaxAmount = overallTaxAmount,
        initialServerQuantity = initialServerQuantity,
        quantity = quantity,
        source = source,
        serverUpdatedAt = serverUpdatedAt,
        localUpdatedAt = localUpdatedAt,
        workerName = workerName,
        addedAt = addedAt,
        isDeleted = isDeleted,
    )
}
