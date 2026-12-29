package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface OrderCartAction : Action<OrderCartState> {
    data class Init(val orderId: String?, val customerInfo: CustomerInfo) : OrderCartAction
    data class SubmitBarcode(val barcode: String) : OrderCartAction
    data class AddScannedProductToCart(val productModel: ProductModel) : OrderCartAction
    data class IncrementItemQuantity(val itemId: Long) : OrderCartAction
    data class DecrementItemQuantity(val itemId: Long) : OrderCartAction
    data class DeleteItem(val itemId: Long) : OrderCartAction
    data class RestoreItem(val itemId: Long) : OrderCartAction

    data object RetryServerSync : OrderCartAction
    data object BackClicked : OrderCartAction
    data object ResetLocalChanges : OrderCartAction
    data object DeleteAllShoppingCart : OrderCartAction
    data object CheckoutClicked : OrderCartAction
    data object DismissScannedProduct : OrderCartAction
    data object StopHardwareScannerJob : OrderCartAction
}
