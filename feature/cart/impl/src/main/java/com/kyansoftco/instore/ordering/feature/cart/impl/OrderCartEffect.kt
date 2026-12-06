package com.kyansoftco.instore.ordering.feature.cart.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface OrderCartEffect : Effect {
    data class ShowError(val message: String) : OrderCartEffect

    data class OnBarcodeScannedFromHardware(val barcode: String) : OrderCartEffect
}
