package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.model.cart.ShoppingCart
import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OrderCartState : State {
    data class ShowOrderCart(
        val isLoading: Boolean = false,
        val isCartSyncing: Boolean = false,
        /**
         * آیا سفارش‌های سرور برای این مشتری دست‌کم یک‌بار با موفقیت گرفته شده؟ تا آن موقع نمی‌دانیم
         * اپراتور سفارش قبلی دارد یا نه، پس ثبت نهایی و اسکن/افزودن کالا نباید فعال باشند.
         */
        val hasSyncedServerOrders: Boolean = false,
        val syncError: String? = null,
        val customerInfo: CustomerInfo? = null,
        val productModel: ProductModel? = null,
        val shoppingCart: ShoppingCart = ShoppingCart(),
    ) : OrderCartState {
        val canScanOrModifyCart: Boolean
            get() = hasSyncedServerOrders && !isCartSyncing && syncError == null
    }
}
