package com.kyansoftco.instore.ordering.core.mappers

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.CustomerInfoArgs
import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import java.math.BigDecimal

fun CustomerInfo.asNavArgs(): CustomerInfoArgs = CustomerInfoArgs(
    customerId = customerId,
    gender = gender,
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phoneNumber,
    nationalId = nationalId,
)

fun CustomerInfoArgs.asExternalModel(): CustomerInfo = CustomerInfo(
    customerId = customerId,
    gender = gender,
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phoneNumber,
    nationalId = nationalId,
)

fun ShoppingCart.asNavArgs(
    orderNumber: String,
    statusText: String = "در انتظار پرداخت",
    customerInfo: CustomerInfo? = customer,
    registrarName: String = "",
): OrderReceiptArgs {
    val activeCustomer = customerInfo ?: customer
    val resolvedCustomerName = activeCustomer?.fullName
        ?.takeIf { it.isNotBlank() }
        ?: "مشتری"

    val resolvedRegistrarName = registrarName.takeIf { it.isNotBlank() }
        ?: activeLineItems.firstOrNull { it.isEditable }?.workerName
        ?: activeLineItems.firstOrNull()?.workerName
        ?: ""

    val distinctCount = activeLineItems.distinctBy { it.itemId }.size
    val totalQty = activeLineItems.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.quantity) }

    return OrderReceiptArgs(
        orderNumber = orderNumber,
        statusText = statusText,
        customerName = resolvedCustomerName,
        nationalCode = activeCustomer?.nationalId?.takeIf { it.isNotBlank() },
        registrarName = resolvedRegistrarName,
        distinctItemCount = distinctCount,
        totalQuantity = totalQty,
        totalPrice = totalPriceWithoutDiscount,
        discountAmount = totalDiscountPrice,
        taxAmount = totalTaxPrice,
        finalPrice = finalPrice,
    )
}
