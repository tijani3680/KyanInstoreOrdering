package com.kyansoftco.instore.ordering.core.data.util

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import java.math.BigDecimal

/** نتیجه‌ی ادغام: چه ردیف‌هایی نوشته و چه ردیف‌هایی حذف شوند. */
internal data class CartSyncPlan(
    val upserts: List<CartItemEntity>,
    val deletions: List<CartItemEntity>,
)

/**
 * ادغام ردیف‌های تازه‌ی سرور با سبد فعلی، بدون از بین بردن تغییرات لوکال.
 *
 * قواعد:
 *  - ردیف‌های لوکالِ جدید (کالایی که سرور نمی‌شناسد) دست‌نخورده می‌مانند.
 *  - ردیف‌های فقط‌نمایشیِ باجه‌های دیگر: سرور منبع حقیقت است (جایگزین می‌شوند).
 *  - ردیف خودیِ سروری: تعداد جدید سرور + «تغییر لوکال» اپراتور؛ زمان لوکال و جای ردیف حفظ می‌شود.
 *  - ردیف خودیِ حذف‌منطقی‌شده که هنوز در سرور هست: حذف‌شده می‌ماند (نیتِ کاربر)، با تعداد تازه‌ی سرور.
 *  - ردیف خودیِ لوکال که حالا سرور هم آن کالا را دارد: تعدادِ لوکال روی تعداد سرور اضافه می‌شود.
 *  - ردیف سروریِ قدیمی که دیگر در پاسخ سرور نیست: حذف می‌شود؛ مگر اینکه اپراتور رویش افزایش
 *    لوکال داشته باشد، که آن‌وقت به یک ردیف LOCAL تبدیل می‌شود تا اسکن‌هایش گم نشود.
 *  - چند ردیف خودیِ سرور برای یک کالا قبل از ادغام جمع می‌شوند.
 */
internal object CartSyncMerger {

    fun merge(
        existing: List<CartItemEntity>,
        incoming: List<CartItemEntity>,
    ): CartSyncPlan {
        val freshServerLines = incoming.aggregateServerLines()
        val existingById = existing.associateBy { it.id }
        val freshIds = freshServerLines.mapTo(HashSet()) { it.id }

        val upserts = freshServerLines.map { fresh ->
            val current = existingById[fresh.id]
            if (current != null && fresh.isEditable) fresh.rebasedOnto(current) else fresh
        }.toMutableList()
        val deletions = mutableListOf<CartItemEntity>()

        existing
            .filter { it.source == CartItemSource.SERVER && it.id !in freshIds }
            .forEach { stale ->
                val delta = stale.localDelta()
                if (stale.isEditable && !stale.isDeleted && delta.signum() > 0) {
                    upserts += stale.copy(
                        source = CartItemSource.LOCAL,
                        initialServerQuantity = null,
                        serverUpdatedAt = null,
                        quantity = delta,
                        addedAt = stale.localUpdatedAt ?: stale.addedAt,
                    )
                } else {
                    deletions += stale
                }
            }

        return CartSyncPlan(upserts = upserts, deletions = deletions)
    }

    /** ردیف‌های هم‌کلید را جمع می‌کند و همه را «سروریِ دست‌نخورده» نرمال می‌کند. */
    private fun List<CartItemEntity>.aggregateServerLines(): List<CartItemEntity> =
        groupBy { it.id }.map { (_, group) ->
            val latest = group.maxBy { it.serverUpdatedAt ?: 0L }
            val total = group.fold(BigDecimal.ZERO) { acc, line -> acc.add(line.quantity) }
            latest.copy(
                quantity = total,
                initialServerQuantity = total,
                source = CartItemSource.SERVER,
                serverUpdatedAt = group.maxOf { it.serverUpdatedAt ?: 0L }.takeIf { it > 0L },
                localUpdatedAt = null,
                addedAt = group.minOf { it.addedAt },
                isDeleted = false,
            )
        }

    /**
     * مقدار تازه‌ی سرور + تغییر لوکالِ [current]. جای ردیف در لیست حفظ می‌شود، مگر اینکه ردیف
     * قبلاً LOCAL بوده (ساعت دستگاه) و حالا سروری شده، که جایش را از زمان سرور می‌گیرد.
     */
    private fun CartItemEntity.rebasedOnto(current: CartItemEntity): CartItemEntity {
        val keptPosition = if (current.source == CartItemSource.SERVER) current.addedAt else addedAt

        if (current.isDeleted) {
            return copy(
                isDeleted = true,
                localUpdatedAt = current.localUpdatedAt,
                addedAt = keptPosition,
            )
        }

        val delta = current.localDelta()
        return if (delta.signum() == 0) {
            this
        } else {
            copy(
                quantity = quantity.add(delta).max(BigDecimal.ZERO),
                localUpdatedAt = current.localUpdatedAt,
                addedAt = keptPosition,
            )
        }
    }

    /** چقدر اپراتور نسبت به مقدار سرور کم یا زیاد کرده (منفی = کاهش). */
    private fun CartItemEntity.localDelta(): BigDecimal = when {
        source == CartItemSource.LOCAL -> quantity
        localUpdatedAt == null -> BigDecimal.ZERO
        else -> quantity.subtract(initialServerQuantity ?: quantity)
    }

    private data class LineId(
        val customerId: Long,
        val itemId: Long,
        val lineKey: String,
    )

    private val CartItemEntity.id: LineId
        get() = LineId(customerId, itemId, lineKey)
}
