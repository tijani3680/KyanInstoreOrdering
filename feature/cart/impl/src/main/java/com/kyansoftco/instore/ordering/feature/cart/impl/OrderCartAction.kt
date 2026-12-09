package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.base.Action
import java.math.BigDecimal

sealed interface OrderCartAction : Action<OrderCartState> {
    data class Init(val customerInfo: CustomerInfo) : OrderCartAction
    data class AddScannedProductToCart(val productModel: ProductModel) : OrderCartAction
    data class SubmitBarcode(val barcode: String) : OrderCartAction
    data class IncrementItemQuantity(val itemId: Long) : OrderCartAction
    data class DecrementItemQuantity(val itemId: Long) : OrderCartAction
    data class SetItemQuantity(val itemId: Long, val quantity: BigDecimal) : OrderCartAction
    data class DeleteItem(val itemId: Long) : OrderCartAction
    data object ResetLocalChanges : OrderCartAction
    data object SubmitOrder : OrderCartAction
    data object DismissScannedProduct : OrderCartAction
    data object StopHardwareScannerJob : OrderCartAction
}
