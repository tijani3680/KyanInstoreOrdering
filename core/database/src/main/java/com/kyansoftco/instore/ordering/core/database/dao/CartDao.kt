package com.kyansoftco.instore.ordering.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * ترتیب نمایش: اول ردیف‌های سروری (به ترتیب زمان ثبت)، بعد ردیف‌های لوکال (به ترتیب اولین اسکن/ثبت).
 * تغییر تعداد (+ و -) روی displayOrderTime اثر نمی‌گذارد تا جای آیتم‌ها در لیست جابه‌جا نشود.
 */
private const val ORDER_BY_STABLE_INSERTION =
    "(source = 'LOCAL') ASC, displayOrderTime ASC, itemId ASC, lineKey ASC"

/** ردیفی که اپراتور خودش اضافه یا ویرایش کرده است. */
private const val HAS_LOCAL_ACTIVITY = "(source = 'LOCAL' OR localUpdatedAt IS NOT NULL)"

/** ردیف خودیِ اپراتور (قابل ویرایش). */
private const val IS_SELF_LINE = "lineKey = '${CartLineItem.SELF_LINE_KEY}'"

@Dao
interface CartDao {

    /** مشاهده‌ی زنده‌ی آیتم‌های سبد خرید یک مشتری. */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerNationalId = :customerNationalId
        ORDER BY $ORDER_BY_STABLE_INSERTION
        """,
    )
    fun observeItems(customerNationalId: String): Flow<List<CartItemEntity>>

    /**
     * آیا سبدِ نیمه‌کاره‌ای (با تغییر لوکال) وجود دارد؟ برای نویگیشن ابتدای اجرای اپ.
     * سبدی که فقط از سرور آمده و اپراتور چیزی رویش تغییر نداده «فعال» حساب نمی‌شود.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM cart_items WHERE $HAS_LOCAL_ACTIVITY)")
    suspend fun hasActiveCart(): Boolean

    /**
     * سبدِ مشتریی که آخرین فعالیت لوکال را داشته (مثلاً بعد از خاموش و روشن شدن دستگاه).
     * فقط زمان لوکال ملاک است، نه زمان سرور.
     */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerNationalId = (
            SELECT customerNationalId FROM cart_items
            WHERE $HAS_LOCAL_ACTIVITY
            GROUP BY customerNationalId
            ORDER BY MAX(COALESCE(localUpdatedAt, 0)) DESC
            LIMIT 1
        )
        ORDER BY $ORDER_BY_STABLE_INSERTION
        """,
    )
    suspend fun getLatestActiveCartItems(): List<CartItemEntity>

    /** همه‌ی ردیف‌های سبد یک مشتری (برای ادغام با پاسخ سرور). */
    @Query("SELECT * FROM cart_items WHERE customerNationalId = :customerNationalId")
    suspend fun getItems(customerNationalId: String): List<CartItemEntity>

    /** ردیف خودیِ (قابل ویرایش) اپراتور برای این کالا، بر اساس کد ملی و itemId (نه بارکد). */
    @Query(
        """
        SELECT * FROM cart_items
        WHERE customerNationalId = :customerNationalId
          AND itemId = :itemId
          AND $IS_SELF_LINE
        LIMIT 1
        """,
    )
    suspend fun findEditableItem(
        customerNationalId: String,
        itemId: Long,
    ): CartItemEntity?

    /** آیا چیزی برای ریست/آندو یا ثبت نهایی وجود دارد؟ */
    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM cart_items
            WHERE customerNationalId = :customerNationalId
              AND $HAS_LOCAL_ACTIVITY
        )
        """,
    )
    fun observeHasLocalChanges(customerNationalId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CartItemEntity>)

    @Query(
        """
        DELETE FROM cart_items
        WHERE customerNationalId = :customerNationalId
          AND itemId = :itemId
          AND lineKey = :lineKey
        """,
    )
    suspend fun deleteItem(
        customerNationalId: String,
        itemId: Long,
        lineKey: String,
    )

    @Query(
        """
        DELETE FROM cart_items
        WHERE customerNationalId = :customerNationalId
          AND source = 'LOCAL'
        """,
    )
    suspend fun deleteLocalItems(customerNationalId: String)

    /** تعداد ردیف‌های خودیِ سروری را به مقدار ثبت‌شده در سرور برمی‌گرداند و زمان لوکال را پاک می‌کند. */
    @Query(
        """
        UPDATE cart_items
        SET quantity = initialServerQuantity,
            localUpdatedAt = NULL
        WHERE customerNationalId = :customerNationalId
          AND source = 'SERVER'
          AND $IS_SELF_LINE
          AND initialServerQuantity IS NOT NULL
          AND localUpdatedAt IS NOT NULL
        """,
    )
    suspend fun restoreEditableServerQuantities(customerNationalId: String)

    /** حذف کامل سبد خرید یک مشتری (پس از ثبت نهایی یا لغو سفارش). */
    @Query("DELETE FROM cart_items WHERE customerNationalId = :customerNationalId")
    suspend fun clearCustomerCart(customerNationalId: String)

    /**
     * اسکن کالا: اگر اپراتور برای این کالا ردیف خودی دارد (سروری یا لوکال) تعدادش به‌اندازه‌ی
     * `newItem.quantity` زیاد می‌شود و زمان لوکال ست می‌شود؛ وگرنه [newItem] به‌عنوان ردیف لوکالِ
     * جدید اضافه می‌شود. ردیف‌های باجه‌های دیگر هیچ‌وقت لمس نمی‌شوند.
     */
    @Transaction
    suspend fun addOrIncrementEditableItem(
        newItem: CartItemEntity,
        now: Long,
    ): CartItemEntity {
        require(newItem.isEditable) { "Only the operator's own line can be added or incremented" }
        require(newItem.quantity.signum() > 0) { "The quantity to add must be positive" }

        val existing = findEditableItem(newItem.customerNationalId, newItem.itemId)
        val result = existing?.copy(
            quantity = existing.quantity.add(newItem.quantity),
            localUpdatedAt = now,
        )
            ?: newItem.copy(
                source = CartItemSource.LOCAL,
                initialServerQuantity = null,
                serverUpdatedAt = null,
                localUpdatedAt = now,
                displayOrderTime = now,
            )
        upsert(result)
        return result
    }

    /**
     * تعیین تعداد ردیف خودی (دکمه‌های + و − یا ورود دستی).
     * - تعداد منفی به صفر می‌رسد.
     * - ردیف LOCAL که به صفر برسد حذف می‌شود.
     * - ردیف سروری که به صفر برسد می‌ماند (با تعداد صفر)، تا ریست بتواند برش گرداند و ثبت نهایی
     *   بداند باید آن را از سفارش سرور کم کند.
     * - ردیف سروری که دوباره به تعداد اولیه‌ی سرور برسد، دیگر «تغییر لوکال» حساب نمی‌شود و
     *   زمان لوکالش پاک می‌شود.
     */
    @Transaction
    suspend fun setEditableQuantity(
        customerNationalId: String,
        itemId: Long,
        quantity: BigDecimal,
        now: Long,
    ) {
        val existing = findEditableItem(customerNationalId, itemId) ?: return
        val target = quantity.max(BigDecimal.ZERO)

        when (existing.source) {
            CartItemSource.LOCAL if target.signum() == 0 ->
                deleteItem(existing.customerNationalId, existing.itemId, existing.lineKey)

            CartItemSource.SERVER if existing.initialServerQuantity?.compareTo(target) == 0 ->
                upsert(existing.copy(quantity = target, localUpdatedAt = null))

            else -> upsert(existing.copy(quantity = target, localUpdatedAt = now))
        }
    }

    /**
     * حذف یک ردیف خودی:
     * - اگر LOCAL باشد از دیتابیس حذف می‌شود.
     * - اگر SERVER باشد با quantity = 0 حذف منطقی می‌شود تا در UI نمایش داده شود و در ثبت نهایی به سرور ارسال شود.
     */
    @Transaction
    suspend fun deleteEditableItem(
        customerNationalId: String,
        itemId: Long,
        now: Long,
    ) {
        setEditableQuantity(
            customerNationalId = customerNationalId,
            itemId = itemId,
            quantity = BigDecimal.ZERO,
            now = now,
        )
    }

    /**
     * ریست: همه‌ی کالاهای لوکال حذف می‌شوند و کالاهای سروری با تعداد اولیه‌ی سرور می‌مانند.
     */
    @Transaction
    suspend fun resetLocalChanges(customerNationalId: String) {
        deleteLocalItems(customerNationalId)
        restoreEditableServerQuantities(customerNationalId)
    }
}
