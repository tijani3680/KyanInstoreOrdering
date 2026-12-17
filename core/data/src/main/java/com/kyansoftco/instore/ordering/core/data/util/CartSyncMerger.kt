package com.kyansoftco.instore.ordering.core.data.util

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import java.math.BigDecimal

/** نتیجه‌ی ادغام: ردیف‌هایی که باید نوشته شوند و ردیف‌هایی که باید پاک شوند. */
internal data class CartSyncPlan(
    val upserts: List<CartItemEntity>,
    val deletions: List<CartItemEntity>,
)

/**
 * ادغام پاسخ تازه‌ی سرور با سبد فعلی، بدون از بین بردن تغییرات لوکال.
 * هر ردیف با `customerId + itemId + lineKey` شناخته می‌شود.
 */
internal object CartSyncMerger {

    fun merge(
        existing: List<CartItemEntity>,
        incoming: List<CartItemEntity>,
    ): CartSyncPlan {
        val serverLines = incoming.mergeSameLine()
        val currentById = existing.associateBy { it.lineId }

        val upserts = ArrayList<CartItemEntity>(serverLines.size)
        for (fresh in serverLines) {
            val current = currentById[fresh.lineId]
            upserts += if (current != null && fresh.isEditable) {
                fresh.withLocalChangesOf(current)
            } else {
                fresh
            }
        }

        val serverIds = serverLines.mapTo(HashSet(serverLines.size)) { it.lineId }
        val deletions = ArrayList<CartItemEntity>()

        for (old in existing) {
            if (old.source != CartItemSource.SERVER || old.lineId in serverIds) continue

            val localIncrease = if (old.isEditable && !old.isDeleted) old.localDelta() else BigDecimal.ZERO
            if (localIncrease.signum() > 0) {
                upserts += old.asLocalLine(localQuantity = localIncrease)
            } else {
                deletions += old
            }
        }

        return CartSyncPlan(upserts = upserts, deletions = deletions)
    }

    /** ردیف‌های هم‌کلید را جمع می‌کند و همه را «سروریِ دست‌نخورده» نرمال می‌کند. */
    private fun List<CartItemEntity>.mergeSameLine(): List<CartItemEntity> =
        groupBy { it.lineId }.values.map { lines ->
            val latest = lines.maxBy { it.serverUpdatedAt ?: 0L }
            val total = lines.fold(BigDecimal.ZERO) { sum, line -> sum.add(line.quantity) }
            val maxServerUpdatedAt = lines.maxOf { it.serverUpdatedAt ?: 0L }.takeIf { it > 0L }

            latest.copy(
                quantity = total,
                initialServerQuantity = total,
                source = CartItemSource.SERVER,
                serverUpdatedAt = maxServerUpdatedAt,
                localUpdatedAt = null,
                addedAt = lines.minOf { it.addedAt },
                isDeleted = false,
            )
        }

    /**
     * ردیف تازه‌ی سرور + تغییرات اپراتور روی [current].
     * اگر جمع جدید صفر یا کمتر شود، مقدار روی [BigDecimal.ZERO] clamp می‌شود (مشابه نسخه اولیه).
     */
    private fun CartItemEntity.withLocalChangesOf(current: CartItemEntity): CartItemEntity {
        val position = if (current.source == CartItemSource.SERVER) current.addedAt else addedAt

        if (current.isDeleted) {
            return copy(
                isDeleted = true,
                localUpdatedAt = current.localUpdatedAt,
                addedAt = position,
            )
        }

        val delta = current.localDelta()
        if (delta.signum() == 0) return this

        return copy(
            quantity = quantity.add(delta).max(BigDecimal.ZERO),
            localUpdatedAt = current.localUpdatedAt,
            addedAt = position,
        )
    }

    /** ردیف سروریِ کهنه را به ردیف لوکال با تعداد [localQuantity] تبدیل می‌کند. */
    private fun CartItemEntity.asLocalLine(localQuantity: BigDecimal): CartItemEntity = copy(
        source = CartItemSource.LOCAL,
        quantity = localQuantity,
        initialServerQuantity = null,
        serverUpdatedAt = null,
        orderItemId = null,
        addedAt = localUpdatedAt ?: addedAt,
    )

    /** اپراتور نسبت به مقدار سرور چقدر کم یا زیاد کرده (منفی = کاهش). */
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

    private val CartItemEntity.lineId: LineId
        get() = LineId(customerId, itemId, lineKey)
}
