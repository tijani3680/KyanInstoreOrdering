package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.base.Action

sealed interface OrderCartAction : Action<OrderCartState> {
    data class Init(val customerInfo: CustomerInfo) : OrderCartAction
    data class AddScannedProductToCart(val productModel: ProductModel) : OrderCartAction
    data class SubmitBarcode(val barcode: String) : OrderCartAction
    data object DismissScannedProduct : OrderCartAction
    data object StopHardwareScannerJob : OrderCartAction
}
