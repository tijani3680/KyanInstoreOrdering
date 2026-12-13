package com.kyansoftco.instore.ordering.core.model.cart

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod
import java.math.BigDecimal

data class ShoppingCart(
    val customer: CustomerInfo? = null,
    val lineItems: List<CartLineItem> = emptyList(),
    val taxCalculationMethod: TaxCalculationMethod = TaxCalculationMethod.EXCLUSIVE,
) {
    val isEmpty: Boolean
        get() = lineItems.isEmpty()

    /** ردیف‌هایی که در تعداد و مبلغ حساب می‌شوند: همه‌چیز به‌جز ردیف‌های حذف‌شده. */
    val activeLineItems: List<CartLineItem>
        get() = lineItems.filter { !it.isDeleted }

    /** ردیف‌های خودیِ اپراتور، شامل ردیف‌های حذف‌منطقی‌شده (برای نمایش «حذف شده»). */
    val editableItems: List<CartLineItem>
        get() = lineItems.filter { it.isEditable }

    val readOnlyOtherVendorItems: List<CartLineItem>
        get() = lineItems.filter { !it.isEditable }

    /** آیا اپراتور چیزی را اضافه، ویرایش یا حذف کرده که هنوز به سرور نرفته؟ */
    val hasLocalChanges: Boolean
        get() = lineItems.any { it.source == CartItemSource.LOCAL || it.localUpdatedAt != null }

    /**
     * آیا همین اپراتور قبلاً برای این مشتری سفارش ثبت کرده است؟ (ردیف خودیِ سروری وجود دارد.)
     * ثبت نهایی بر اساس این، API ساخت سفارش یا API ویرایش سفارش را صدا می‌زند.
     * فقط وقتی معتبر است که همگام‌سازی با سرور موفق بوده باشد.
     */
    val hasPreviousOrder: Boolean
        get() = lineItems.any { it.isEditable && it.source == CartItemSource.SERVER }

    val totalItemCount: BigDecimal
        get() = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.quantity) }

    val totalPriceWithoutDiscount: BigDecimal
        get() = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.grossTotal) }

    val totalDiscountPrice: BigDecimal
        get() = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.discountAmount) }

    /** جمع پس از کسر تخفیف و قبل از اعمال مالیات. */
    val totalPriceAfterDiscount: BigDecimal
        get() = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.totalPrice) }

    val totalTaxPrice: BigDecimal
        get() = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.overallTaxAmount) }

    val finalPrice: BigDecimal
        get() = when (taxCalculationMethod) {
            TaxCalculationMethod.INCLUSIVE -> totalPriceAfterDiscount
            TaxCalculationMethod.EXCLUSIVE -> totalPriceAfterDiscount.add(totalTaxPrice)
        }
}
