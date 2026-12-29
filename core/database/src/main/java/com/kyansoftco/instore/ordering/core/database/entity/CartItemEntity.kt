package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import java.math.BigDecimal

@Entity(
    tableName = "cart_items",
    primaryKeys = ["customerId", "itemId", "lineKey"],
)
data class CartItemEntity(
    val customerId: Long,
    val customerNationalId: String,
    val itemId: Long,
    val lineKey: String,
    val customerFirstName: String,
    val customerLastName: String,
    val customerPhoneNumber: String,
    val workerId: Long,
    val workerName: String,
    val rowVersion: String?,
    val stepSequence: Int,
    val orderItemId: Long?,
    val barcode: String,
    val itemName: String,
    val imageUrl: String?,
    val consumerPrice: BigDecimal,
    val permanentPrice: BigDecimal,
    val onSalePrice: BigDecimal?,
    val onSalePriceEndDate: String?,
    val taxPercent: BigDecimal,
    val chargePercent: BigDecimal,
    val overallTaxAmount: BigDecimal,
    val initialServerQuantity: BigDecimal?,
    val quantity: BigDecimal,
    val source: CartItemSource,
    val serverUpdatedAt: Long?,
    val localUpdatedAt: Long?,
    val addedAt: Long = 0L,
    val isDeleted: Boolean = false,
) {
    /** از [lineKey] مشتق می‌شود تا دو منبع حقیقت نداشته باشیم. */
    val isEditable: Boolean
        get() = lineKey == CartLineItem.SELF_LINE_KEY

    val effectiveUpdatedAt: Long
        get() = localUpdatedAt ?: serverUpdatedAt ?: 0L
}
