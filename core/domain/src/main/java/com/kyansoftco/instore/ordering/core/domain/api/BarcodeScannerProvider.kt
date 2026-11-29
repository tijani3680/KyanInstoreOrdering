package com.kyansoftco.instore.ordering.core.domain.api

import kotlinx.coroutines.flow.Flow

interface BarcodeScannerProvider {
    fun scannedBarcodes(): Flow<String>

    fun hasCamera(): Boolean

    fun emitScannedBarcode(barcode: String)

    fun bindCamera(lifecycleOwner: Any, previewView: Any, onScanned: () -> Unit)

    fun unbindCamera()

    fun onAppResume()
    fun onAppPause()
}
