package com.kyansoftco.instore.ordering.core.data.provider

import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.hardware.scanner.ScannerHardwareApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class HardwareScannerProvider @Inject constructor(
    private val scannerHardwareApi: ScannerHardwareApi,
) : BarcodeScannerProvider {

    override fun scannedBarcodes(): Flow<String> = scannerHardwareApi.scannedBarcodes

    override fun hasCamera(): Boolean = scannerHardwareApi.hasCamera()

    override fun emitScannedBarcode(barcode: String) = scannerHardwareApi.emitBarcode(barcode)

    override fun bindCamera(lifecycleOwner: Any, previewView: Any, onScanned: () -> Unit) {
        // Fail fast: silently ignoring a wrong type would hide a wiring bug.
        require(lifecycleOwner is LifecycleOwner) {
            "lifecycleOwner must be a LifecycleOwner, was ${lifecycleOwner::class.java.name}"
        }
        require(previewView is PreviewView) {
            "previewView must be a PreviewView, was ${previewView::class.java.name}"
        }
        scannerHardwareApi.bindCameraPreview(lifecycleOwner, previewView, onScanned)
    }

    override fun unbindCamera() = scannerHardwareApi.unbindCameraPreview()
    override fun onAppResume() = scannerHardwareApi.onAppResume()
    override fun onAppPause() = scannerHardwareApi.onAppPause()
}
