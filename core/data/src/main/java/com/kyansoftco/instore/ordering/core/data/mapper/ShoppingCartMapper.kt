package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.data.util.getCurrentIsoDateTime
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.model.cart.CartLineItem
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.network.model.CreateOrderRequestDto
import com.kyansoftco.instore.ordering.core.network.model.CustomerDetailsRequestDto
import com.kyansoftco.instore.ordering.core.network.model.OrderItemRequestDto
import java.math.BigDecimal
import java.util.UUID

internal fun ShoppingCart.asNetworkDto(
    plan: CartCheckoutPlan.CreateOrder,
    customerInfo: CustomerInfo? = customer,
): CreateOrderRequestDto {
    val resolvedCustomerId = customerInfo?.customerId
        ?.takeIf { it > 0L }
        ?: plan.lines.firstOrNull()?.itemId?.let { customer?.customerId }
        ?: customer?.customerId
        ?: 0L

    return CreateOrderRequestDto(
        customerId = resolvedCustomerId,
        customerDetails = customerInfo?.toCustomerDetailsRequestDto(),
        externalCode = generateExternalCode(),
        description = "",
        orderDate = getCurrentIsoDateTime(),
        taxCalculationMethod = taxCalculationMethod.value,
        items = plan.lines.map(CartLineItem::asNetworkDto),
    )
}

internal fun CustomerInfo.toCustomerDetailsRequestDto(): CustomerDetailsRequestDto =
    CustomerDetailsRequestDto(
        fullName = fullName.takeIf { it.isNotBlank() },
        phoneNumber = phoneNumber.takeIf { it.isNotBlank() },
        city = null,
        address = null,
        socialSecurityNumber = null,
    )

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

private fun generateExternalCode(): String =
    "ORD-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
