package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.data.util.getCurrentIsoDateTime
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.network.model.CancelOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CreateOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CustomerDetailsRequestDto
import com.kyansoftco.instore.ordering.core.network.model.EditOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.OrderItemRequestDto
import java.math.BigDecimal
import java.util.UUID

/** ردیف‌های خودیِ اپراتور که باید در سفارش بمانند (وضعیت نهایی، نه تغییرات). */
private val ShoppingCart.submittableLines: List<CartLineItem>
    get() = editableItems.filter { !it.isDeleted && it.quantity.signum() > 0 }

/**
 * بادی واحد برای ساخت و ویرایش سفارش: وضعیت نهایی ردیف‌های اپراتور.
 *
 * - برای ساخت سفارش، [externalCode] پیش‌فرض ساخته می‌شود؛ برای تلاش مجدد همان کد را پاس بده.
 * - برای ویرایش، [externalCode] سفارش قبلی را پاس بده.
 * - سبدِ بدون ردیف فعال به این تابع نمی‌رسد؛ آن حالت باید لغو سفارش باشد.
 */
internal fun ShoppingCart.asNetworkDto(
    externalCode: String = generateExternalCode(),
    orderDate: String = getCurrentIsoDateTime(),
    customerInfo: CustomerInfo? = customer,
): CreateOrderRequestDto {
    val resolvedCustomer = requireNotNull(customerInfo) { "Missing customer for order submission" }
    require(resolvedCustomer.customerId > 0L) { "Invalid customerId" }

    val lines = submittableLines
    require(lines.isNotEmpty()) { "Order has no active lines; cancel the order instead of submitting" }

    return CreateOrderRequestDto(
        customerId = resolvedCustomer.customerId,
        customerDetails = resolvedCustomer.toCustomerDetailsRequestDto(),
        externalCode = externalCode,
        description = "",
        orderDate = orderDate,
        taxCalculationMethod = taxCalculationMethod.value,
        items = lines.map(CartLineItem::asNetworkDto),
    )
}

/**
 * بادی ویرایش سفارش: فقط ردیف‌های جدید و ردیف‌هایی که تعدادشان تغییر کرده.
 * ردیف‌های حذف‌شده عمداً ارسال نمی‌شوند.
 *
 * مقدار هر ردیف، تعداد نهایی همان ردیف است (نه اختلاف تعداد).
 */
internal fun CartCheckoutPlan.UpdateOrder.asNetworkDto(orderId: String, rowVersion: String): EditOrderRequestDto = EditOrderRequestDto(
    orderId = orderId,
    rowVersion = rowVersion,
    items = (unchangedLines + changedLines + addedLines)
        .filter { !it.isDeleted && it.quantity.signum() > 0 }
        .map(CartLineItem::asNetworkDto),
)

internal fun CartCheckoutPlan.UpdateOrder.asNetworkDto(orderId: String, stepSequence: Int): CancelOrderRequestDto = CancelOrderRequestDto(
    orderId = orderId,
    stepSequence = stepSequence,
)

internal fun CustomerInfo.toCustomerDetailsRequestDto(): CustomerDetailsRequestDto = CustomerDetailsRequestDto(
    fullName = fullName.takeIf { it.isNotBlank() },
    phoneNumber = phoneNumber.takeIf { it.isNotBlank() },
    city = null,
    address = "Tehran",
    socialSecurityNumber = null,
)

/** discount در اینجا «به ازای هر واحد» است؛ با معنی discount پاسخ سرور هماهنگ شود. */
internal fun CartLineItem.asNetworkDto(): OrderItemRequestDto {
    val unitDiscount = onSalePrice
        ?.takeIf { it.signum() > 0 }
        ?.let { salePrice -> permanentPrice.subtract(salePrice).max(BigDecimal.ZERO) }
        ?: BigDecimal.ZERO

    return OrderItemRequestDto(
        itemId = itemId,
        unitAmount = permanentPrice,
        quantity = quantity,
        discount = unitDiscount,
        taxPercent = taxPercent,
        chargePercent = chargePercent,
    )
}

internal fun generateExternalCode(): String = "ORD-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
