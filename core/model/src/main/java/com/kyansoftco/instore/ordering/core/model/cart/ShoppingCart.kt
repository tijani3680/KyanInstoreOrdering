package com.kyansoftco.instore.ordering.core.model.cart

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import java.math.BigDecimal

data class ShoppingCart(
    val customer: CustomerInfo? = null,
    val lineItems: List<CartLineItem> = emptyList(),
) {
    val isEmpty: Boolean
        get() = lineItems.isEmpty()

    val editableItems: List<CartLineItem>
        get() = lineItems.filter { it.isEditable }

    val readOnlyOtherVendorItems: List<CartLineItem>
        get() = lineItems.filter { !it.isEditable }

    val totalItemCount: BigDecimal
        get() = lineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.quantity) }

    val totalPriceWithoutDiscount: BigDecimal
        get() = lineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.grossTotal) }

    val totalDiscountPrice: BigDecimal
        get() = lineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.discountAmount) }

    val totalPriceAfterDiscount: BigDecimal
        get() = lineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.totalPrice) }

    val finalPrice: BigDecimal
        get() = totalPriceAfterDiscount

    /** آیا تغییر لوکالی وجود دارد که باید ریست یا ثبت نهایی شود؟ */
    val hasLocalChanges: Boolean
        get() = lineItems.any { it.source == CartItemSource.LOCAL || it.localUpdatedAt != null }

    /** آیا مشتری سفارش قبلی ثبت‌شده روی سرور دارد؟ */
    val hasExistingServerOrder: Boolean
        get() = lineItems.any { it.source == CartItemSource.SERVER }
}
