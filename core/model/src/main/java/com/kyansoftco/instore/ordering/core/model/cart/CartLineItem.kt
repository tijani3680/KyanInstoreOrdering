package com.kyansoftco.instore.ordering.core.model.cart

import java.math.BigDecimal
import java.math.RoundingMode

data class CartLineItem(
    val itemId: Long,
    val barcode: String,
    val itemName: String,
    val imageUrl: String?,
    val consumerPrice: BigDecimal,
    val permanentPrice: BigDecimal,
    val onSalePrice: BigDecimal?,
    val onSalePriceEndDate: String?,
    val shouldShowPrice: Boolean,
    val quantity: BigDecimal,
    val isEditable: Boolean,
    val source: CartItemSource,
    val orderItemId: Long? = null,
    val serverUpdatedAt: Long? = null,
    val localUpdatedAt: Long? = null,
    val workerId: Long,
    val workerName: String,
    val taxPercent: BigDecimal,
    val chargePercent: BigDecimal,
    val overallTaxAmount: BigDecimal,

    /** تعداد ثبت‌شده در سرور؛ فقط برای ردیف‌های سروری. */
    val initialServerQuantity: BigDecimal? = null,
    /** حذف منطقی: ردیف سروریِ حذف‌شده که تا ثبت نهایی (یا ریست/بازگردانی) در لیست می‌ماند. */
    val isDeleted: Boolean = false,
    val rowVersion: String? = null,
) {

    /** زمان مؤثر: در صورت وجود تغییر یا ثبت لوکال، زمان لوکال اولویت دارد. */
    val effectiveUpdatedAt: Long
        get() = localUpdatedAt ?: serverUpdatedAt ?: 0L

    /**
     * شناسه‌ی یکتای این ردیف در سبد یک مشتری، همراه با [itemId].
     *
     * - ردیف‌های خود اپراتور (قابل ویرایش، چه سروری و چه لوکال) همیشه [SELF_LINE_KEY] هستند،
     *   پس برای هر کالا حداکثر یک ردیف خودی وجود دارد و اسکن دوباره همان را زیاد می‌کند.
     * - ردیف‌های باجه‌های دیگر (فقط‌نمایشی) هر کدام کلید جدا دارند، تا اگر چند باجه یا چند
     *   سفارش یک کالا را ثبت کرده باشند، ردیف‌ها روی هم نیفتند.
     */
    val lineKey: String
        get() = if (isEditable) {
            SELF_LINE_KEY
        } else {
            "$OTHER_LINE_KEY_PREFIX${workerId ?: orderItemId ?: workerName}"
        }

    /** درصد تخفیف نسبت به قیمت فروشگاه؛ null اگر حراج ندارد یا قیمت فروشگاه صفر است. */
    val discountPercent: BigDecimal?
        get() {
            val clearance = onSalePrice ?: return null
            if (permanentPrice.signum() <= 0 || clearance.signum() <= 0) return null
            return permanentPrice.subtract(clearance)
                .multiply(BigDecimal(100))
                .divide(permanentPrice, 1, RoundingMode.DOWN)
        }

    /** قیمت واحد پس از اعمال تخفیف، فقط وقتی قیمت حراج معتبر و بزرگ‌تر از صفر باشد. */
    private val discountedUnitPrice: BigDecimal?
        get() = productSalePriceOrNull()

    private fun productSalePriceOrNull(): BigDecimal? =
        onSalePrice?.takeIf { it.signum() > 0 }

    /** جمع ناخالص این ردیف قبل از تخفیف (قیمت فروشگاه × تعداد). */
    val grossTotal: BigDecimal
        get() = permanentPrice.multiply(quantity)

    /** مبلغ کل تخفیف این ردیف. */
    val discountAmount: BigDecimal
        get() = discountedUnitPrice?.let { salePrice ->
            permanentPrice.subtract(salePrice).max(BigDecimal.ZERO).multiply(quantity)
        } ?: BigDecimal.ZERO

    /** مبلغ نهایی این ردیف پس از کسر تخفیف. */
    val totalPrice: BigDecimal
        get() = grossTotal.subtract(discountAmount).max(BigDecimal.ZERO)

    companion object {
        /** کلید ردیف‌های خود اپراتور (قابل ویرایش). */
        const val SELF_LINE_KEY = "self"

        private const val OTHER_LINE_KEY_PREFIX = "other:"
    }
}
