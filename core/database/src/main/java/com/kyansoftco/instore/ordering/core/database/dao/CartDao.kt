package com.kyansoftco.instore.ordering.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

/**
 * ترتیب پایدار نمایش:
 * 1) آیتم‌های جدید لوکال، 2) آیتم‌های سروریِ خودِ اپراتور، 3) آیتم‌های باجه‌های دیگر.
 * مرتب‌سازی ثانویه فقط بر اساس [CartItemEntity.addedAt] است تا ویرایش تعداد یا حذف/بازگردانی جای ردیف را تغییر ندهد.
 */
private const val ORDER_BY_STABLE_POSITION =
    "CASE WHEN source = 'LOCAL' THEN 0 WHEN lineKey = '${CartLineItem.SELF_LINE_KEY}' THEN 1 ELSE 2 END ASC, " +
        "addedAt ASC, itemId ASC, lineKey ASC"

/** ردیفی که اپراتور به‌صورت محلی اضافه، ویرایش یا حذف منطقی کرده است. */
private const val HAS_LOCAL_ACTIVITY = "(source = 'LOCAL' OR localUpdatedAt IS NOT NULL)"

/** ردیف متعلق به خودِ اپراتور (قابل ویرایش). */
private const val IS_SELF_LINE = "lineKey = '${CartLineItem.SELF_LINE_KEY}'"

@Dao
interface CartDao {

    /** جریان زنده آیتم‌های سبد یک مشتری (شامل ردیف‌های حذف منطقی‌شده). */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerId = :customerId
        ORDER BY $ORDER_BY_STABLE_POSITION
        """,
    )
    fun observeItems(customerId: Long): Flow<List<CartItemEntity>>

    /** آیا سبدی با تغییر محلی (نه صرفاً داده خام سرور) وجود دارد؟ */
    @Query("SELECT EXISTS(SELECT 1 FROM cart_items WHERE $HAS_LOCAL_ACTIVITY)")
    suspend fun hasActiveCart(): Boolean

    /** آیتم‌های سبدِ مشتریی که آخرین تغییر محلی را داشته است. */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerId = (
            SELECT customerId FROM cart_items
            WHERE $HAS_LOCAL_ACTIVITY
            GROUP BY customerId
            ORDER BY MAX(COALESCE(localUpdatedAt, 0)) DESC
            LIMIT 1
        )
        ORDER BY $ORDER_BY_STABLE_POSITION
        """,
    )
    suspend fun getLatestActiveCartItems(): List<CartItemEntity>

    /** تمام ردیف‌های سبد یک مشتری برای ادغام با پاسخ سرور. */
    @Query("SELECT * FROM cart_items WHERE customerId = :customerId")
    suspend fun getItems(customerId: Long): List<CartItemEntity>

    /** ردیف قابل ویرایش اپراتور برای یک کالا در سبد مشتری. */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerId = :customerId
          AND itemId = :itemId
          AND $IS_SELF_LINE
        LIMIT 1
        """,
    )
    suspend fun findEditableItem(customerId: Long, itemId: Long): CartItemEntity?

    /** وضعیت وجود تغییرات محلی برای مشتری. */
    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM cart_items
            WHERE customerId = :customerId
              AND $HAS_LOCAL_ACTIVITY
        )
        """,
    )
    fun observeHasLocalChanges(customerId: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CartItemEntity>)

    @Query(
        """
        DELETE FROM cart_items
        WHERE customerId = :customerId
          AND itemId = :itemId
          AND lineKey = :lineKey
        """,
    )
    suspend fun deleteItem(customerId: Long, itemId: Long, lineKey: String)

    @Query(
        """
        DELETE FROM cart_items
        WHERE customerId = :customerId
          AND source = 'LOCAL'
        """,
    )
    suspend fun deleteLocalItems(customerId: Long)

    /** حذف منطقی همه‌ی ردیف‌های سروریِ خودِ اپراتور که هنوز حذف نشده‌اند. */
    @Query(
        """
        UPDATE cart_items
        SET isDeleted = 1,
            localUpdatedAt = :now
        WHERE customerId = :customerId
          AND source = 'SERVER'
          AND $IS_SELF_LINE
          AND isDeleted = 0
        """,
    )
    suspend fun softDeleteEditableServerItems(customerId: Long, now: Long)

    /** بازگرداندن ردیف‌های سروریِ خودِ اپراتور به مقدار و وضعیت اولیه سرور. */
    @Query(
        """
        UPDATE cart_items
        SET quantity = initialServerQuantity,
            localUpdatedAt = NULL,
            isDeleted = 0
        WHERE customerId = :customerId
          AND source = 'SERVER'
          AND $IS_SELF_LINE
          AND initialServerQuantity IS NOT NULL
          AND (localUpdatedAt IS NOT NULL OR isDeleted = 1)
        """,
    )
    suspend fun restoreEditableServerQuantities(customerId: Long)

    /** حذف کامل سبد یک مشتری. */
    @Query("DELETE FROM cart_items WHERE customerId = :customerId")
    suspend fun clearCustomerCart(customerId: Long)

    /** حذف سبد خرید تمام مشتری‌ها به جز مشتری فعلی. */
    @Query("DELETE FROM cart_items WHERE customerId != :activeCustomerId")
    suspend fun clearOtherCustomersCarts(activeCustomerId: Long)

    /** حذف کامل سبد. */
    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    /**
     * افزودن ردیف جدید لوکال یا افزایش تعداد ردیف موجودِ خودِ اپراتور به‌صورت اتمیک.
     * قیمت‌های ردیف موجود هم با قیمت‌های [newItem] (آخرین اسکن) به‌روز می‌شوند.
     *
     * @param newItem ردیف خودی با مقدار مثبت برای افزودن.
     * @param now زمان فعلی به میلی‌ثانیه.
     */
    @Transaction
    suspend fun addOrIncrementEditableItem(newItem: CartItemEntity, now: Long): CartItemEntity {
        require(newItem.isEditable) { "Only the operator's own line can be added or incremented" }
        require(newItem.quantity.signum() > 0) { "The quantity to add must be positive" }

        clearOtherCustomersCarts(activeCustomerId = newItem.customerId)

        val existing = findEditableItem(newItem.customerId, newItem.itemId)
        val result = when {
            existing == null -> newItem.copy(
                source = CartItemSource.LOCAL,
                initialServerQuantity = null,
                serverUpdatedAt = null,
                localUpdatedAt = now,
                addedAt = now,
                isDeleted = false,
            )

            existing.isDeleted ->
                existing
                    .withPricesFrom(newItem)
                    .copy(isDeleted = false, quantity = newItem.quantity)
                    .trackChange(now)

            else ->
                existing
                    .withPricesFrom(newItem)
                    .copy(quantity = existing.quantity.add(newItem.quantity))
                    .trackChange(now)
        }
        upsert(result)
        return result
    }

    /** تغییر دلتایی تعداد ردیف خودی؛ مقدار صفر یا کمتر باعث حذف ردیف می‌شود. */
    @Transaction
    suspend fun adjustEditableQuantity(customerId: Long, itemId: Long, delta: BigDecimal, now: Long) {
        val existing = findEditableItem(customerId, itemId) ?: return
        if (existing.isDeleted) return
        applyQuantity(existing, existing.quantity.add(delta), now)
    }

    /** تنظیم مستقیم تعداد ردیف خودی؛ مقدار صفر یا کمتر باعث حذف ردیف می‌شود. */
    @Transaction
    suspend fun setEditableQuantity(customerId: Long, itemId: Long, quantity: BigDecimal, now: Long) {
        val existing = findEditableItem(customerId, itemId) ?: return
        if (existing.isDeleted) return
        applyQuantity(existing, quantity, now)
    }

    /** حذف ردیف خودی: ردیف لوکال پاک می‌شود و ردیف سروری به حالت حذف منطقی درمی‌آید. */
    @Transaction
    suspend fun deleteEditableItem(customerId: Long, itemId: Long, now: Long) {
        val existing = findEditableItem(customerId, itemId) ?: return
        if (existing.isDeleted) return
        removeLine(existing, now)
    }

    /**
     * حذف همه‌ی ردیف‌های خودیِ یک مشتری، با همان منطق [deleteEditableItem]:
     * ردیف‌های لوکال پاک می‌شوند و ردیف‌های سروری حذف منطقی می‌شوند.
     * ردیف‌های باجه‌های دیگر دست نمی‌خورند. با [restoreDeletedItem] یا [resetLocalChanges] برمی‌گردند.
     */
    @Transaction
    suspend fun deleteAllEditableItems(customerId: Long, now: Long) {
        deleteLocalItems(customerId)
        softDeleteEditableServerItems(customerId, now)
    }

    /** بازگرداندن ردیف سروریِ حذف منطقی‌شده به حالت فعال. */
    @Transaction
    suspend fun restoreDeletedItem(customerId: Long, itemId: Long, now: Long) {
        val existing = findEditableItem(customerId, itemId) ?: return
        if (!existing.isDeleted) return
        upsert(existing.copy(isDeleted = false).trackChange(now))
    }

    /** حذف تغییرات لوکال و بازگرداندن ردیف‌های سروری به وضعیت اولیه. */
    @Transaction
    suspend fun resetLocalChanges(customerId: Long) {
        deleteLocalItems(customerId)
        restoreEditableServerQuantities(customerId)
    }
}

/** قیمت‌ها، تخفیف و مالیات را از [latest] می‌گیرد؛ بقیه‌ی فیلدهای ردیف دست‌نخورده می‌مانند. */
private fun CartItemEntity.withPricesFrom(latest: CartItemEntity): CartItemEntity = copy(
    consumerPrice = latest.consumerPrice,
    permanentPrice = latest.permanentPrice,
    onSalePrice = latest.onSalePrice,
    onSalePriceEndDate = latest.onSalePriceEndDate,
    taxPercent = latest.taxPercent,
    chargePercent = latest.chargePercent,
    overallTaxAmount = latest.overallTaxAmount,
)

/** به‌روزرسانی [CartItemEntity.localUpdatedAt]؛ اگر ردیف سروری به حالت اولیه برگشته باشد، پاک می‌شود. */
private fun CartItemEntity.trackChange(now: Long): CartItemEntity {
    if (source != CartItemSource.SERVER) return copy(localUpdatedAt = now)
    val isBackToServerState = !isDeleted && initialServerQuantity?.compareTo(quantity) == 0
    return copy(localUpdatedAt = if (isBackToServerState) null else now)
}

private suspend fun CartDao.removeLine(line: CartItemEntity, now: Long) {
    if (line.source == CartItemSource.LOCAL) {
        deleteItem(line.customerId, line.itemId, line.lineKey)
    } else {
        upsert(line.copy(isDeleted = true).trackChange(now))
    }
}

private suspend fun CartDao.applyQuantity(line: CartItemEntity, quantity: BigDecimal, now: Long) {
    if (quantity.signum() <= 0) {
        removeLine(line, now)
    } else {
        upsert(line.copy(quantity = quantity).trackChange(now))
    }
}
