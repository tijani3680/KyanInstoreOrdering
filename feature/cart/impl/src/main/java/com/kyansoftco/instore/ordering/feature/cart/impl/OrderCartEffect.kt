package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface OrderCartEffect : Effect {
    data class ShowError(val message: String) : OrderCartEffect
    data class OnBarcodeScannedFromHardware(val barcode: String) : OrderCartEffect
    data object OnProductFound : OrderCartEffect
    data object OnBackButtonClicked : OrderCartEffect
    data class OnOrderSubmitted(val receipt: OrderReceiptArgs) : OrderCartEffect

    data class ShowOrderConflictDialog(val hasExistingBookedOrderForCustomer: Boolean) : OrderCartEffect
}
