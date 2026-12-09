package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import java.math.BigDecimal

/**
 * یک ردیف از سبد خرید یک مشتری.
 *
 * کلید اصلی: کد ملی + itemId + [lineKey].
 *  - itemId به‌جای بارکد: سرور تضمین نمی‌کند همان بارکدی را که فرستادیم برگرداند.
 *  - [lineKey]: ردیف خودی همیشه [CartLineItem.SELF_LINE_KEY] است؛ ردیف هر باجه/سفارشِ دیگر
 *    کلید جدا دارد تا روی هم نیفتند.
 *
 * زمان‌ها: [serverUpdatedAt] و [localUpdatedAt] هر دو باید epoch میلی‌ثانیه باشند.
 * [localUpdatedAt] وقتی هست (تغییر/ثبت لوکال) بر [serverUpdatedAt] اولویت دارد.
 *
 * [initialServerQuantity] تعدادِ ثبت‌شده در سرور است و فقط برای ردیف‌های سروری مقدار دارد؛
 * ریست، تعداد را به همین مقدار برمی‌گرداند.
 */
@Entity(
    tableName = "cart_items",
    primaryKeys = ["customerNationalId", "itemId", "lineKey"],
)
data class CartItemEntity(
    val customerNationalId: String,
    val itemId: Long,
    val lineKey: String,
    val customerFirstName: String,
    val customerLastName: String,
    val customerPhoneNumber: String,
    val orderItemId: Long?,
    val barcode: String,
    val itemName: String,
    val imageUrl: String?,
    val consumerPrice: BigDecimal,
    val permanentPrice: BigDecimal,
    val onSalePrice: BigDecimal?,
    val onSalePriceEndDate: String?,
    val initialServerQuantity: BigDecimal?,
    val quantity: BigDecimal,
    val source: CartItemSource,
    val serverUpdatedAt: Long?,
    val localUpdatedAt: Long?,
    val displayOrderTime: Long = serverUpdatedAt ?: localUpdatedAt ?: 0L,
    val sellerName: String,
) {
    /** از [lineKey] مشتق می‌شود تا دو منبع حقیقت نداشته باشیم. */
    val isEditable: Boolean
        get() = lineKey == CartLineItem.SELF_LINE_KEY

    val effectiveUpdatedAt: Long
        get() = localUpdatedAt ?: serverUpdatedAt ?: 0L
}
