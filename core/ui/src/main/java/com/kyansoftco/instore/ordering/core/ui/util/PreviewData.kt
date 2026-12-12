package com.kyansoftco.instore.ordering.core.ui.util

import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.GeneralTraitModel
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import java.math.BigDecimal

object PreviewData {

    /** داده‌ی نمونه فقط برای Previewها. */
    val ProfilePreviewOrders: List<OrderHistoryModel> = listOf(
        OrderHistoryModel(
            orderId = "fake-1",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
        OrderHistoryModel(
            orderId = "fake-2",
            orderDate = "2026-12-01T18:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
        OrderHistoryModel(
            orderId = "fake-3",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
        OrderHistoryModel(
            orderId = "fake-4",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
        OrderHistoryModel(
            orderId = "fake-5",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
        OrderHistoryModel(
            orderId = "fake-6",
            orderDate = "2026-12-01T13:20:12.5611699+03:30",
            customerInfo = CustomerInfo(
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
    )
}
