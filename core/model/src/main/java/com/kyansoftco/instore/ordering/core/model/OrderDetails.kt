package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal

/**
 * جزئیات یک سفارش ثبت‌شده، برای صفحه‌ی «جزئیات سفارش».
 *
 * جدا از سبد خرید است و فقط خواندنی است. [totalAmount] و [totalDiscount] مقدارهای خود سرور
 * برای کل سفارش هستند و اقلام خود اپراتور و فروشنده‌های دیگر را شامل می‌شوند؛
 * [ownLines] و [otherSellersLines] فقط برای گروه‌بندی نمایش‌اند.
 */
data class OrderDetails(
    val orderId: String,
    val externalCode: String?,
    val stepType: CustomOrderStepType,
    val customerId: Long?,
    val customerName: String,
    val description: String?,
    val registeredByName: String,
    /** Epoch millis; null when the server did not send a valid date. */
    val createdAt: Long?,
    /** Latest line update time; null when no line has a valid date. */
    val lastUpdatedAt: Long?,
    val rowVersion: String?,
    val lines: List<OrderDetailsLine>,
    val totalAmount: BigDecimal,
    val totalDiscount: BigDecimal,
) {

    /** اقلام خود اپراتور. */
    val ownLines: List<OrderDetailsLine>
        get() = lines.filter { it.isOwnLine }

    /** اقلام ثبت‌شده توسط فروشنده‌های دیگر (همیشه فقط نمایش). */
    val otherSellersLines: List<OrderDetailsLine>
        get() = lines.filter { !it.isOwnLine }

    /** فقط وقتی سفارش در مرحله‌ی «ثبت‌شده» است اقلام خود اپراتور قابل ویرایش‌اند. */
    val isEditable: Boolean
        get() = stepType == CustomOrderStepType.BOOKED
}
