package com.kyansoftco.instore.ordering.core.hardware.scanner

import androidx.annotation.MainThread
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.Flow

interface ScannerHardwareApi {

    /** Hot stream of scanned barcode values. Never completes, never replays. */
    val scannedBarcodes: Flow<String>

    fun hasCamera(): Boolean

    /** Pushes a barcode from an external source (e.g. manual entry or a hardware scanner). */
    fun emitBarcode(barcode: String)

    /**
     * Binds the camera preview and barcode analysis to [lifecycleOwner].
     * Must be called from the main thread.
     *
     * Analysis stops after the first successful scan; call again to start a new scan session.
     * All resources are released automatically when [lifecycleOwner] is destroyed.
     *
     * @param onBarcodeScanned invoked on the main thread, once per session.
     */
    fun bindCameraPreview(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onBarcodeScanned: () -> Unit,
    )

    /** Releases the active scan session (if any). Safe to call multiple times. Main thread only. */
    @MainThread
    fun unbindCameraPreview()

    fun onAppResume()
    fun onAppPause()
}
