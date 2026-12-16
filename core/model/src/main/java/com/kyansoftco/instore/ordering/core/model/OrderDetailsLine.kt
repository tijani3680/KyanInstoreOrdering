package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal

/** یک ردیف از جزئیات سفارش؛ مبلغ‌ها همان‌هایی هستند که سرور فرستاده است. */
data class OrderDetailsLine(
    val itemId: Long,
    val barcode: String,
    val itemName: String,
    val quantity: BigDecimal,
    val unitPrice: BigDecimal,
    /** تخفیف این ردیف (از سرور). */
    val discount: BigDecimal,
    /** مبلغ این ردیف (از سرور). */
    val lineAmount: BigDecimal,
    val workerId: Long,
    val workerName: String,
    /** true اگر این ردیف را همین اپراتور ثبت کرده است. */
    val isOwnLine: Boolean,
    /** Epoch millis; null if the server did not send a valid date. */
    val lastUpdatedAt: Long?,
)
