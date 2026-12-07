package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import java.math.BigDecimal

fun List<CartItemEntity>.asShoppingCart(): ShoppingCart? {
    val latestEntity = maxByOrNull { it.effectiveUpdatedAt } ?: return null
    return ShoppingCart(
        customer = latestEntity.asCustomerInfo(),
        lineItems = map(CartItemEntity::asExternalModel),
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
    shouldShowPrice = quantity > BigDecimal.ZERO,
    quantity = quantity,
    isEditable = isEditable,
    source = source,
    orderItemId = orderItemId,
    sellerName = sellerName,
    serverUpdatedAt = serverUpdatedAt,
    localUpdatedAt = localUpdatedAt,
)

internal fun CartItemEntity.asCustomerInfo(): CustomerInfo = CustomerInfo(
    firstName = customerFirstName,
    lastName = customerLastName,
    phoneNumber = customerPhoneNumber,
    nationalId = customerNationalId,
)

/**
 * فقط برای ردیفِ «جدید» استفاده شود: ردیف سروریِ تازه از API، یا ردیف لوکالِ تازه از اسکن.
 * برای ردیفی که الان در دیتابیس هست و ویرایش شده، از متدهای DAO استفاده کن؛ پیش‌فرض
 * [initialServerQuantity] برای ردیف سروری همان [CartLineItem.quantity] است و روی ردیفِ
 * ویرایش‌شده تعداد اولیه‌ی سرور را خراب می‌کند.
 */
internal fun CartLineItem.asEntity(
    customer: CustomerInfo,
    initialServerQuantity: BigDecimal? = if (source == CartItemSource.SERVER) quantity else null,
): CartItemEntity {
    require(isEditable || source == CartItemSource.SERVER) {
        "A read-only line must come from the server"
    }
    return CartItemEntity(
        customerNationalId = customer.nationalId,
        itemId = itemId,
        lineKey = lineKey,
        customerFirstName = customer.firstName,
        customerLastName = customer.lastName,
        customerPhoneNumber = customer.phoneNumber,
        orderItemId = orderItemId,
        barcode = barcode,
        itemName = itemName,
        imageUrl = imageUrl,
        consumerPrice = consumerPrice,
        permanentPrice = permanentPrice,
        onSalePrice = onSalePrice,
        onSalePriceEndDate = onSalePriceEndDate,
        initialServerQuantity = initialServerQuantity,
        quantity = quantity,
        source = source,
        serverUpdatedAt = serverUpdatedAt,
        localUpdatedAt = localUpdatedAt,
        sellerName = sellerName,
    )
}
