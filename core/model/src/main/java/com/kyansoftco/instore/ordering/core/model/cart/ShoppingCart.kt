package com.kyansoftco.instore.ordering.core.model.cart

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod
import com.kyansoftco.instore.ordering.core.model.util.MONEY_SCALE
import com.kyansoftco.kiosk.ordering.core.model.util.TaxCalculator
import java.math.BigDecimal

data class ShoppingCart(
    val customer: CustomerInfo? = null,
    val lineItems: List<CartLineItem> = emptyList(),
    val taxCalculationMethod: TaxCalculationMethod = TaxCalculationMethod.EXCLUSIVE,
    /** تعداد رقم اعشار ارز؛ در صورت وجود باید از پاسخ سرور (localCurrencyDecimalDigits) بیاید. */
    val localCurrencyDecimalDigits: Int = MONEY_SCALE,
) {
    val isEmpty: Boolean
        get() = lineItems.isEmpty()

    /** ردیف‌هایی که در تعداد و مبلغ حساب می‌شوند: همه‌چیز به‌جز ردیف‌های حذف‌شده. */
    val activeLineItems: List<CartLineItem>
        get() = lineItems.filter { !it.isDeleted }

    /** ردیف‌های خودیِ اپراتور، شامل ردیف‌های حذف‌منطقی‌شده (برای نمایش «حذف شده»). */
    val editableItems: List<CartLineItem>
        get() = lineItems.filter { it.isEditable }

    /** آیا بیش از یک ردیف فعالِ قابل حذف از خود اپراتور وجود دارد؟ (ردیف‌های حذف‌شده و باجه‌های دیگر حساب نمی‌شوند.) */
    val hasDeletableLines: Boolean
        get() = editableItems.count { !it.isDeleted } > 1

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

    /**
     * Tax + charge for the whole cart (active lines only).
     *
     * Lines are grouped by their (taxPercent, chargePercent) pair, the after-discount
     * amounts of each group are summed, and the tax is calculated once per group
     * using the server formula. This avoids accumulating one truncation error per line.
     * With a single rate it equals tax on the whole cart.
     */
    val totalTaxPrice: BigDecimal
        get() {
            val includedInSale = taxCalculationMethod == TaxCalculationMethod.INCLUSIVE
            return activeLineItems
                .groupBy { TaxRateKey.of(it.taxPercent, it.chargePercent) }
                .map { (rate, lines) ->
                    TaxCalculator.getOverallTaxAmount(
                        grossAmount = lines.fold(BigDecimal.ZERO) { acc, line -> acc.add(line.totalPrice) },
                        taxIncludedInSale = includedInSale,
                        localCurrencyDecimalDigits = localCurrencyDecimalDigits,
                        taxPercent = rate.taxPercent,
                        chargePercent = rate.chargePercent,
                    )
                }
                .fold(BigDecimal.ZERO) { acc, tax -> acc.add(tax) }
        }

    val finalPrice: BigDecimal
        get() = when (taxCalculationMethod) {
            TaxCalculationMethod.INCLUSIVE -> totalPriceAfterDiscount
            TaxCalculationMethod.EXCLUSIVE -> totalPriceAfterDiscount.add(totalTaxPrice)
        }
}

/** Grouping key; percents are normalized so that 9 and 9.0 are the same rate. */
private data class TaxRateKey(val taxPercent: BigDecimal, val chargePercent: BigDecimal) {
    companion object {
        fun of(taxPercent: BigDecimal, chargePercent: BigDecimal) = TaxRateKey(
            taxPercent = taxPercent.normalized(),
            chargePercent = chargePercent.normalized(),
        )

        private fun BigDecimal.normalized(): BigDecimal = if (signum() == 0) BigDecimal.ZERO else stripTrailingZeros()
    }
}
