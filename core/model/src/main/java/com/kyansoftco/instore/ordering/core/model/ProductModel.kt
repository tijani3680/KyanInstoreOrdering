package com.kyansoftco.instore.ordering.core.model

import java.math.BigDecimal
import java.math.RoundingMode

data class ProductModel(
    val itemId: Long,
    val barcode: String,
    val itemName: String,
    val images: List<String>,
    val description: String?,
    val consumerPrice: BigDecimal,
    val permanentPrice: BigDecimal,
    val onSalePrice: BigDecimal?,
    val onSalePriceEndDate: String?,
    val quantity: BigDecimal,
    val shouldShowPrice: Boolean,
    val properties: List<GeneralTraitModel>,
    val lastUpdateTime: Long,
    val taxPercent: BigDecimal,
    val chargePercent: BigDecimal,
    val overallTaxAmount: BigDecimal,
) {

    /** درصد تخفیف نسبت به قیمت فروشگاه؛ null اگر حراج ندارد یا قیمت فروشگاه صفر است. */
    val discountPercent: BigDecimal?
        get() {
            val clearance = onSalePrice ?: return null
            if (permanentPrice.signum() <= 0 || clearance.signum() <= 0) return null
            return permanentPrice.subtract(clearance)
                .multiply(BigDecimal(100))
                .divide(permanentPrice, 1, RoundingMode.DOWN)
        }
}

data class GeneralTraitModel(
    val name: String,
    val value: String,
)
