package com.kyansoftco.instore.ordering.core.ui.util

import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.GeneralTraitModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import java.math.BigDecimal
import kotlin.Long

object PreviewData {

    /** داده‌ی نمونه فقط برای Previewها. */
    val ProfilePreviewOrders: List<WorkerDailyOrder> = listOf(
        WorkerDailyOrder(
            orderId = "fake-1",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 10L,
                firstName = "علی",
                lastName = "رضایی",
                nationalId = "6440015915",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T13:25:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.BOOKED,
            extendedAmount = BigDecimal(360000000),
            taxAmount = BigDecimal(35000000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(395000000),
        ),
        WorkerDailyOrder(
            orderId = "fake-2",
            orderDate = "2026-12-01T18:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 20L,
                firstName = "مریم",
                lastName = "احمدی",
                nationalId = "6440015916",
                phoneNumber = "",
            ),
            workerId = 2L,
            lastWorkerChangeDateTime = "2026-12-01T18:22:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.PAYING,
            extendedAmount = BigDecimal(8000000),
            taxAmount = BigDecimal(500000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(8500000),
        ),
        WorkerDailyOrder(
            orderId = "fake-3",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 30L,
                firstName = "مینا",
                lastName = "عبدی",
                nationalId = "6440015917",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T14:10:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(86000000000),
            taxAmount = BigDecimal(9000000000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(95000000000),
        ),
        WorkerDailyOrder(
            orderId = "fake-4",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 40L,
                firstName = "پژمان",
                lastName = "بازغی",
                nationalId = "6440015918",
                phoneNumber = "",
            ),
            workerId = 3L,
            lastWorkerChangeDateTime = "2026-12-01T13:40:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(710000000),
            taxAmount = BigDecimal(78500000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(788500000),
        ),
        WorkerDailyOrder(
            orderId = "fake-5",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 50L,
                firstName = "زیبا",
                lastName = "افشار",
                nationalId = "6440015919",
                phoneNumber = "",
            ),
            workerId = 2L,
            lastWorkerChangeDateTime = "2026-12-01T15:00:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.FULFILLED,
            extendedAmount = BigDecimal(820000000),
            taxAmount = BigDecimal(80800000),
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(900800000),
        ),
        WorkerDailyOrder(
            orderId = "fake-6",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
                customerId = 60L,
                firstName = "نیما",
                lastName = "افشار",
                nationalId = "6440015923",
                phoneNumber = "",
            ),
            workerId = 1L,
            lastWorkerChangeDateTime = "2026-12-01T13:21:00.0000000+03:30",
            customOrderStepType = CustomOrderStepType.BOOKED,
            extendedAmount = BigDecimal(100000),
            taxAmount = BigDecimal.ZERO,
            chargeAmount = BigDecimal.ZERO,
            totalPrice = BigDecimal(100000),
        ),
    )

    val PreviewCustomerInfo: CustomerInfo = CustomerInfo(
        customerId = 70L,
        firstName = "علی",
        lastName = "رضایی",
        phoneNumber = "09121234567",
        nationalId = "0012345679",
    )

    val PreviewProductModel: ProductModel = ProductModel(
        itemId = 1L,
        barcode = "6260123456789",
        itemName = "ماشین لباسشویی ۸ کیلویی",
        images = emptyList(),
        description = "ماشین لباسشویی درب از جلو با ظرفیت ۸ کیلوگرم، موتور اینورتر و برنامه شست‌وشوی سریع.",
        consumerPrice = BigDecimal("216000000"),
        permanentPrice = BigDecimal("216000000"),
        onSalePrice = null,
        onSalePriceEndDate = null,
        quantity = BigDecimal("12"),
        shouldShowPrice = true,
        properties = listOf(
            GeneralTraitModel(name = "ظرفیت شستشو", value = "۸ کیلوگرم"),
            GeneralTraitModel(name = "رنگ", value = "سفید"),
        ),
        lastUpdateTime = 0L,
        taxPercent = BigDecimal.ZERO,
        chargePercent = BigDecimal.ZERO,
        overallTaxAmount = BigDecimal.ZERO,
    )

    val PreviewServerLine = CartLineItem(
        itemId = 102L,
        barcode = "6260123400102",
        itemName = "یخچال فریزر ساید ۳۲ فوت",
        imageUrl = null,
        consumerPrice = BigDecimal("660000000"),
        permanentPrice = BigDecimal("640000000"),
        onSalePrice = null,
        onSalePriceEndDate = null,
        shouldShowPrice = true,
        quantity = BigDecimal(2),
        isEditable = true,
        source = CartItemSource.SERVER,
        serverUpdatedAt = 1_764_500_000_000L,
        workerId = 1L,
        workerName = "باجه ۱",
        stepSequence = 1,
        initialServerQuantity = BigDecimal(2),
        taxPercent = BigDecimal.ZERO,
        chargePercent = BigDecimal.ZERO,
        overallTaxAmount = BigDecimal.ZERO,
    )

    private fun previewLine(
        itemId: Long,
        name: String,
        quantity: Int,
        source: CartItemSource,
        permanentPrice: String,
        onSalePrice: String? = null,
        localUpdatedAt: Long? = null,
    ) = CartLineItem(
        itemId = itemId,
        barcode = "62601234$itemId",
        itemName = name,
        imageUrl = null,
        consumerPrice = BigDecimal(permanentPrice),
        permanentPrice = BigDecimal(permanentPrice),
        onSalePrice = onSalePrice?.let(::BigDecimal),
        onSalePriceEndDate = onSalePrice?.let { "2026-12-31T00:00:00" },
        shouldShowPrice = true,
        quantity = BigDecimal(quantity),
        isEditable = true,
        source = source,
        stepSequence = 1,
        serverUpdatedAt = if (source == CartItemSource.SERVER) 1_764_500_000_000L else null,
        localUpdatedAt = localUpdatedAt,
        workerId = 1L,
        workerName = "باجه ۱",
        initialServerQuantity = if (source == CartItemSource.SERVER) BigDecimal(quantity) else null,
        taxPercent = BigDecimal.ZERO,
        chargePercent = BigDecimal.ZERO,
        overallTaxAmount = BigDecimal.ZERO,
    )

    val PreviewLines = listOf(
        previewLine(
            2,
            "آب معدنی دماوند",
            2,
            CartItemSource.LOCAL,
            "500000",
            "475000",
            localUpdatedAt = 1_764_580_000_000L,
        ),
        previewLine(
            1,
            "کفش ورزشی پیاده‌روی مدل آرتا",
            2,
            CartItemSource.SERVER,
            "135000000",
            "115000000",
        ),
        previewLine(
            3,
            "یخچال فریزر ساید ۳۲ فوت",
            1,
            CartItemSource.SERVER,
            "640000000",
            localUpdatedAt = 1_764_590_000_000L,
        )
            .copy(isDeleted = true),
    )

    val PreviewVendorLines = listOf(
        previewLine(11, "ماشین ظرفشویی ۱۴ نفره", 1, CartItemSource.SERVER, "280000000")
            .copy(workerId = 2L, workerName = "مهدی تقوی", isEditable = false),
        previewLine(12, "جاروبرقی صنعتی", 2, CartItemSource.SERVER, "45000000", "42000000")
            .copy(workerId = 3L, workerName = "باجه ۳", isEditable = false),
    )
}
