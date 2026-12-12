package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.cart.CartCheckoutPlan
import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface OrderCartEffect : Effect {
    data class ShowError(val message: String) : OrderCartEffect
    data class OnBarcodeScannedFromHardware(val barcode: String) : OrderCartEffect

    /** ثبت نهایی زده شد: [plan] می‌گوید ساخت سفارش (CreateOrder) یا ویرایش سفارش (UpdateOrder). */
    data class NavigateToCheckout(val plan: CartCheckoutPlan) : OrderCartEffect
}
