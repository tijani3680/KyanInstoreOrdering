package com.kyansoftco.instore.ordering.core.data.util

import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CartSyncMergerTest {

    @Test
    fun `merges multiple editable server lines of same key and normalizes metadata`() {
        val incoming = listOf(
            entity(
                customerId = 10L,
                itemId = 100L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("2"),
                initialServerQuantity = BigDecimal("1"),
                serverUpdatedAt = 500L,
                localUpdatedAt = 999L,
                addedAt = 200L,
                isDeleted = true,
            ),
            entity(
                customerId = 10L,
                itemId = 100L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("3"),
                initialServerQuantity = BigDecimal("3"),
                serverUpdatedAt = 800L,
                localUpdatedAt = null,
                addedAt = 100L,
                isDeleted = false,
            ),
        )

        val plan = CartSyncMerger.merge(existing = emptyList(), incoming = incoming)

        assertTrue(plan.deletions.isEmpty())
        assertEquals(1, plan.upserts.size)

        val merged = plan.upserts.first()
        assertEquals(BigDecimal("5"), merged.quantity)
        assertEquals(BigDecimal("5"), merged.initialServerQuantity)
        assertEquals(CartItemSource.SERVER, merged.source)
        assertEquals(800L, merged.serverUpdatedAt)
        assertNull(merged.localUpdatedAt)
        assertEquals(100L, merged.addedAt)
        assertFalse(merged.isDeleted)
    }

    @Test
    fun `applies positive local delta onto fresh server quantity and keeps server addedAt`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("4"),
                initialServerQuantity = BigDecimal("2"),
                serverUpdatedAt = 100L,
                localUpdatedAt = 250L,
                addedAt = 77L,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("10"),
                initialServerQuantity = BigDecimal("10"),
                serverUpdatedAt = 300L,
                addedAt = 500L,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertTrue(plan.deletions.isEmpty())
        assertEquals(1, plan.upserts.size)

        val result = plan.upserts.first()
        assertEquals(BigDecimal("12"), result.quantity)
        assertEquals(BigDecimal("10"), result.initialServerQuantity)
        assertEquals(250L, result.localUpdatedAt)
        assertEquals(77L, result.addedAt)
        assertFalse(result.isDeleted)
    }

    @Test
    fun `clamps resulting quantity to zero without setting isDeleted when delta reduces below zero`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("1"),
                initialServerQuantity = BigDecimal("5"),
                serverUpdatedAt = 100L,
                localUpdatedAt = 200L,
                addedAt = 80L,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("3"),
                initialServerQuantity = BigDecimal("3"),
                serverUpdatedAt = 300L,
                addedAt = 400L,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertEquals(1, plan.upserts.size)
        val result = plan.upserts.first()
        assertEquals(0, result.quantity.compareTo(BigDecimal.ZERO))
        assertFalse(result.isDeleted)
        assertEquals(200L, result.localUpdatedAt)
        assertEquals(80L, result.addedAt)
    }

    @Test
    fun `preserves soft-deleted state when current line is marked deleted`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("2"),
                initialServerQuantity = BigDecimal("2"),
                serverUpdatedAt = 100L,
                localUpdatedAt = 210L,
                addedAt = 90L,
                isDeleted = true,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 1L,
                itemId = 50L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("5"),
                initialServerQuantity = BigDecimal("5"),
                serverUpdatedAt = 300L,
                addedAt = 500L,
                isDeleted = false,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertEquals(1, plan.upserts.size)
        val result = plan.upserts.first()
        assertTrue(result.isDeleted)
        assertEquals(210L, result.localUpdatedAt)
        assertEquals(90L, result.addedAt)
    }

    @Test
    fun `non-editable other seller lines always follow server and ignore local state`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 70L,
                lineKey = "other-seller",
                source = CartItemSource.SERVER,
                quantity = BigDecimal("9"),
                initialServerQuantity = BigDecimal("1"),
                localUpdatedAt = 150L,
                addedAt = 50L,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 1L,
                itemId = 70L,
                lineKey = "other-seller",
                source = CartItemSource.SERVER,
                quantity = BigDecimal("2"),
                initialServerQuantity = BigDecimal("2"),
                serverUpdatedAt = 400L,
                addedAt = 600L,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertEquals(1, plan.upserts.size)
        val result = plan.upserts.first()
        assertEquals(BigDecimal("2"), result.quantity)
        assertFalse(result.isEditable)
        assertEquals(600L, result.addedAt)
    }

    @Test
    fun `local line that now appears on server adds local quantity onto server quantity`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 88L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.LOCAL,
                quantity = BigDecimal("2"),
                initialServerQuantity = null,
                serverUpdatedAt = null,
                localUpdatedAt = 300L,
                addedAt = 123L,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 1L,
                itemId = 88L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("4"),
                initialServerQuantity = BigDecimal("4"),
                serverUpdatedAt = 500L,
                addedAt = 999L,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertEquals(1, plan.upserts.size)
        val result = plan.upserts.first()
        assertEquals(BigDecimal("6"), result.quantity)
        assertEquals(999L, result.addedAt)
        assertEquals(300L, result.localUpdatedAt)
    }

    @Test
    fun `stale server line with positive local delta converts to LOCAL line instead of deletion`() {
        val staleWithIncrease = entity(
            customerId = 1L,
            itemId = 11L,
            lineKey = CartLineItem.SELF_LINE_KEY,
            source = CartItemSource.SERVER,
            quantity = BigDecimal("5"),
            initialServerQuantity = BigDecimal("2"),
            serverUpdatedAt = 100L,
            localUpdatedAt = 450L,
            addedAt = 50L,
            orderItemId = 1001L,
            isDeleted = false,
        )
        val staleWithoutIncrease = entity(
            customerId = 1L,
            itemId = 12L,
            lineKey = CartLineItem.SELF_LINE_KEY,
            source = CartItemSource.SERVER,
            quantity = BigDecimal("2"),
            initialServerQuantity = BigDecimal("2"),
            serverUpdatedAt = 100L,
            localUpdatedAt = null,
            addedAt = 60L,
            orderItemId = 1002L,
            isDeleted = false,
        )
        val pureLocalLine = entity(
            customerId = 1L,
            itemId = 13L,
            lineKey = CartLineItem.SELF_LINE_KEY,
            source = CartItemSource.LOCAL,
            quantity = BigDecimal("1"),
            addedAt = 70L,
        )

        val plan = CartSyncMerger.merge(
            existing = listOf(staleWithIncrease, staleWithoutIncrease, pureLocalLine),
            incoming = emptyList(),
        )

        assertEquals(1, plan.deletions.size)
        assertEquals(12L, plan.deletions.first().itemId)

        assertEquals(1, plan.upserts.size)
        val converted = plan.upserts.first()
        assertEquals(11L, converted.itemId)
        assertEquals(CartItemSource.LOCAL, converted.source)
        assertEquals(BigDecimal("3"), converted.quantity)
        assertNull(converted.initialServerQuantity)
        assertNull(converted.serverUpdatedAt)
        assertNull(converted.orderItemId)
        assertEquals(450L, converted.addedAt)
    }

    @Test
    fun `does not mix lines with same itemId and lineKey across different customers`() {
        val existing = listOf(
            entity(
                customerId = 1L,
                itemId = 99L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("5"),
                initialServerQuantity = BigDecimal("2"),
                localUpdatedAt = 200L,
                addedAt = 10L,
            ),
        )
        val incoming = listOf(
            entity(
                customerId = 2L,
                itemId = 99L,
                lineKey = CartLineItem.SELF_LINE_KEY,
                source = CartItemSource.SERVER,
                quantity = BigDecimal("7"),
                initialServerQuantity = BigDecimal("7"),
                serverUpdatedAt = 300L,
                addedAt = 20L,
            ),
        )

        val plan = CartSyncMerger.merge(existing = existing, incoming = incoming)

        assertTrue(plan.deletions.isEmpty())
        assertEquals(2, plan.upserts.size)

        val customer1Converted = plan.upserts.first { it.customerId == 1L }
        assertEquals(CartItemSource.LOCAL, customer1Converted.source)
        assertEquals(BigDecimal("3"), customer1Converted.quantity)

        val customer2Line = plan.upserts.first { it.customerId == 2L }
        assertEquals(CartItemSource.SERVER, customer2Line.source)
        assertEquals(BigDecimal("7"), customer2Line.quantity)
    }

    private fun entity(
        customerId: Long,
        itemId: Long,
        lineKey: String,
        source: CartItemSource,
        quantity: BigDecimal,
        customerNationalId: String = "0011223344",
        customerFirstName: String = "مشتری",
        customerLastName: String = "تست",
        customerPhoneNumber: String = "09120000000",
        workerId: Long = 1L,
        workerName: String = "اپراتور",
        rowVersion: String? = null,
        orderItemId: Long? = null,
        barcode: String = "1234567890123",
        itemName: String = "کالای تستی",
        imageUrl: String? = null,
        consumerPrice: BigDecimal = BigDecimal("1000"),
        permanentPrice: BigDecimal = BigDecimal("1000"),
        onSalePrice: BigDecimal? = null,
        onSalePriceEndDate: String? = null,
        taxPercent: BigDecimal = BigDecimal.ZERO,
        chargePercent: BigDecimal = BigDecimal.ZERO,
        overallTaxAmount: BigDecimal = BigDecimal.ZERO,
        initialServerQuantity: BigDecimal? = null,
        serverUpdatedAt: Long? = null,
        localUpdatedAt: Long? = null,
        addedAt: Long = 0L,
        isDeleted: Boolean = false,
    ): CartItemEntity = CartItemEntity(
        customerId = customerId,
        customerNationalId = customerNationalId,
        itemId = itemId,
        lineKey = lineKey,
        customerFirstName = customerFirstName,
        customerLastName = customerLastName,
        customerPhoneNumber = customerPhoneNumber,
        workerId = workerId,
        workerName = workerName,
        rowVersion = rowVersion,
        orderItemId = orderItemId,
        barcode = barcode,
        itemName = itemName,
        imageUrl = imageUrl,
        consumerPrice = consumerPrice,
        permanentPrice = permanentPrice,
        onSalePrice = onSalePrice,
        onSalePriceEndDate = onSalePriceEndDate,
        taxPercent = taxPercent,
        chargePercent = chargePercent,
        overallTaxAmount = overallTaxAmount,
        initialServerQuantity = initialServerQuantity,
        quantity = quantity,
        source = source,
        serverUpdatedAt = serverUpdatedAt,
        localUpdatedAt = localUpdatedAt,
        addedAt = addedAt,
        isDeleted = isDeleted,
    )
}
