package com.kyansoftco.instore.ordering.core.hardware.scanner

import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import android.util.Log
import android.util.Size
import androidx.annotation.MainThread
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageAnalysis.Analyzer
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview.Builder
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.kyansoftco.instore.ordering.core.hardware.scanner.drivers.GenericPdaBroadcastReceiver
import com.kyansoftco.instore.ordering.core.hardware.scanner.drivers.Pm85ScannerManager
import com.kyansoftco.instore.ordering.core.hardware.scanner.drivers.ZcsScannerManager
import com.kyansoftco.salesmate.core.hardware.scanner.drivers.BluebirdScannerManager
import com.kyansoftco.salesmate.core.hardware.scanner.drivers.DatalogicScannerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn

private const val DEBUG_TAG = "SCANDBG"

@Singleton
internal class ScannerHardwareApiImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val pm85ScannerManager: Pm85ScannerManager,
    private val zcsScannerManager: ZcsScannerManager,
    private val bluebirdScannerManager: BluebirdScannerManager,
    private val datalogicScannerManager: DatalogicScannerManager,
    pdaBroadcastReceiver: GenericPdaBroadcastReceiver,
) : ScannerHardwareApi {

    // Lives as long as the process (this class is a singleton).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)
    private val analysisExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "barcode-analysis").apply { isDaemon = true }
    }

    /** Barcodes produced by app code: camera sessions, key-wedge decoder, manual entry. */
    private val appInputs = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = EMIT_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    /**
     * Single merged pipeline containing app inputs, general PDA broadcast, the PM85 hardware scanner
     * stream and the ZCS hardware scanner stream.
     */
    override val scannedBarcodes: Flow<String> = merge(
        appInputs,
        pdaBroadcastReceiver.barcodes(),
        pm85ScannerManager.barcodes(),
        zcsScannerManager.barcodes(),
        bluebirdScannerManager.barcodes(),
        datalogicScannerManager.barcodes(),
    )
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .onEach { Log.d(DEBUG_TAG, "pipeline IN: '$it'") } // TEMP-DEBUG
        .dropRapidDuplicates(DUPLICATE_WINDOW_MS)
        .onEach { Log.d(DEBUG_TAG, "pipeline OUT (after dedupe): '$it'") } // TEMP-DEBUG
        .onStart { Log.d(DEBUG_TAG, "pipeline upstream STARTED (first subscriber)") } // TEMP-DEBUG
        .onCompletion { cause ->
            Log.d(DEBUG_TAG, "pipeline upstream STOPPED (no subscribers) cause=$cause") // TEMP-DEBUG
        }
        .catch { error -> Log.e(TAG, "Scanner stream failed", error) }
        .shareIn(scope, SharingStarted.WhileSubscribed(), replay = 0)

    /** Only accessed from the main thread. */
    private var activeSession: ScanSession? = null
    private var latestBindRequestId = 0

    // Feature check only: ProcessCameraProvider.get() blocks the calling thread on first use,
    // and this is called from a ViewModel constructor on the main thread.
    private val hasCameraFeature: Boolean by lazy {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    override fun hasCamera(): Boolean = hasCameraFeature

    override fun emitBarcode(barcode: String) {
        val emitted = appInputs.tryEmit(barcode)
        Log.d(
            DEBUG_TAG,
            "emitBarcode('$barcode') tryEmit=$emitted appInputs.subscribers=${appInputs.subscriptionCount.value}",
        ) // TEMP-DEBUG
    }

    @MainThread
    override fun bindCameraPreview(lifecycleOwner: LifecycleOwner, previewView: PreviewView, onBarcodeScanned: () -> Unit) {
        val requestId = ++latestBindRequestId
        Log.d(
            DEBUG_TAG,
            "bind REQUESTED id=$requestId state=${lifecycleOwner.lifecycle.currentState} " +
                "thread=${Thread.currentThread().name}",
        ) // TEMP-DEBUG

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                // Unbind (or a newer bind) happened while the provider was still initializing.
                if (requestId != latestBindRequestId) {
                    Log.d(
                        DEBUG_TAG,
                        "bind SKIPPED id=$requestId (stale, latest=$latestBindRequestId)",
                    ) // TEMP-DEBUG
                    return@addListener
                }

                val cameraProvider = runCatching { providerFuture.get() }
                    .getOrElse { error ->
                        Log.e(TAG, "Failed to obtain ProcessCameraProvider", error)
                        Log.d(DEBUG_TAG, "bind FAILED id=$requestId (no ProcessCameraProvider)") // TEMP-DEBUG
                        return@addListener
                    }

                if (!lifecycleOwner.lifecycle.currentState.isAtLeast(State.CREATED)) {
                    Log.d(
                        DEBUG_TAG,
                        "bind SKIPPED id=$requestId (lifecycle too low: ${lifecycleOwner.lifecycle.currentState})",
                    ) // TEMP-DEBUG
                    return@addListener
                }

                Log.d(
                    DEBUG_TAG,
                    "bind PROCEEDING id=$requestId state=${lifecycleOwner.lifecycle.currentState} " +
                        "previousSession=${activeSession != null}",
                ) // TEMP-DEBUG

                activeSession?.release()
                activeSession = ScanSession(
                    cameraProvider = cameraProvider,
                    lifecycleOwner = lifecycleOwner,
                    previewView = previewView,
                    onBarcodeScanned = onBarcodeScanned,
                ).also { it.start() }
            },
            mainExecutor,
        )
    }

    @MainThread
    override fun unbindCameraPreview() {
        latestBindRequestId++ // invalidates any bind still waiting for the provider
        Log.d(
            DEBUG_TAG,
            "unbind REQUESTED newLatestId=$latestBindRequestId hasActiveSession=${activeSession != null}",
        ) // TEMP-DEBUG
        activeSession?.release()
    }

    override fun onAppResume() {
        Log.d(DEBUG_TAG, "onAppResume()") // TEMP-DEBUG
        pm85ScannerManager.onAppResume()
        zcsScannerManager.onAppResume()
        datalogicScannerManager.onAppResume()
        bluebirdScannerManager.onAppResume()
    }

    override fun onAppPause() {
        Log.d(DEBUG_TAG, "onAppPause()") // TEMP-DEBUG
        pm85ScannerManager.onAppPause()
        zcsScannerManager.onAppPause()
        datalogicScannerManager.onAppPause()
        bluebirdScannerManager.onAppPause()
    }

    /**
     * متد کمکی برای ساخت امن اسکنر بارکد جهت جلوگیری از کرش در صورت نبود Google Play Services
     */
    private fun createBarcodeScannerSafely(): BarcodeScanner? = try {
        BarcodeScanning.getClient(SCANNER_OPTIONS)
    } catch (e: Exception) {
        Log.e(
            TAG,
            "Failed to initialize ML Kit barcode scanner. Google Play Services might be missing.",
            e,
        )
        null
    }

    /**
     * Owns every resource of a single scanning session
     * (scanner, use cases, lifecycle observer) so that cleanup is deterministic and idempotent.
     */
    private inner class ScanSession(
        private val cameraProvider: ProcessCameraProvider,
        private val lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        private val onBarcodeScanned: () -> Unit,
    ) : DefaultLifecycleObserver {

        private val handled = AtomicBoolean(false)
        private val released = AtomicBoolean(false)

        // راه‌اندازی امن اسکنر برای جلوگیری از کرش
        private val scanner: BarcodeScanner? = createBarcodeScannerSafely()

        private val preview = Builder().build().apply {
            surfaceProvider = previewView.surfaceProvider
        }

        private val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            ANALYSIS_RESOLUTION,
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                        ),
                    )
                    .build(),
            )
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()

        @MainThread
        fun start() {
            Log.d(
                DEBUG_TAG,
                "session START scannerAvailable=${scanner != null} state=${lifecycleOwner.lifecycle.currentState}",
            ) // TEMP-DEBUG

            val activeScanner = scanner
            if (activeScanner == null) {
                Log.w(
                    TAG,
                    "BarcodeScanner is not available (Google Play Services might be missing). Camera scanning disabled.",
                )
                return
            }

            imageAnalysis.setAnalyzer(
                analysisExecutor,
                BarcodeAnalyzer(
                    scanner = activeScanner,
                    resultExecutor = mainExecutor,
                    onBarcode = ::onBarcodeDetected,
                ),
            )
            lifecycleOwner.lifecycle.addObserver(this)

            try {
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis,
                )
                Log.d(DEBUG_TAG, "session bindToLifecycle OK") // TEMP-DEBUG

                // TEMP-DEBUG: وضعیت و خطای دوربین (OPEN/CLOSED/...)
                camera.cameraInfo.cameraState.observe(lifecycleOwner) { cameraState ->
                    Log.d(
                        DEBUG_TAG,
                        "cameraState type=${cameraState.type} error=${cameraState.error?.code}",
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to bind camera use cases", e)
                Log.d(DEBUG_TAG, "session bindToLifecycle FAILED: $e") // TEMP-DEBUG
                release()
            }
        }

        @MainThread
        private fun onBarcodeDetected(value: String) {
            // Guarantees exactly one result even if several frames were already in flight.
            if (!handled.compareAndSet(false, true)) {
                Log.d(DEBUG_TAG, "barcode detected but IGNORED (already handled): '$value'") // TEMP-DEBUG
                return
            }
            imageAnalysis.clearAnalyzer() // stop burning CPU/battery on further frames
            val emitted = appInputs.tryEmit(value)
            Log.d(
                DEBUG_TAG,
                "barcode DETECTED '$value' tryEmit=$emitted appInputs.subscribers=${appInputs.subscriptionCount.value}",
            ) // TEMP-DEBUG
            onBarcodeScanned()
        }

        @MainThread
        fun release() {
            if (!released.compareAndSet(false, true)) return
            Log.d(DEBUG_TAG, "session RELEASE state=${lifecycleOwner.lifecycle.currentState}") // TEMP-DEBUG
            lifecycleOwner.lifecycle.removeObserver(this)
            imageAnalysis.clearAnalyzer()
            runCatching { cameraProvider.unbind(preview, imageAnalysis) }.onFailure { }
            scanner?.close()
            if (activeSession === this) activeSession = null
        }

        override fun onDestroy(owner: LifecycleOwner) = release()
    }

    private companion object {
        const val TAG = "ScannerHardwareApi"
        const val EMIT_BUFFER_CAPACITY = 64

        // The same barcode arriving from two sources (e.g. broadcast + key wedge) inside
        // this window is treated as one scan.
        const val DUPLICATE_WINDOW_MS = 300L

        val ANALYSIS_RESOLUTION = Size(1280, 720)

        // Restricting formats noticeably speeds up detection. Adjust to the formats you actually sell.
        val SCANNER_OPTIONS: BarcodeScannerOptions = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_QR_CODE,
            )
            .build()
    }
}

/** Drops a value equal to the previously emitted one if it arrives within [windowMs]. */
private fun Flow<String>.dropRapidDuplicates(windowMs: Long): Flow<String> = flow {
    var lastValue: String? = null
    var lastEmitAt = 0L
    collect { value ->
        val now = SystemClock.elapsedRealtime()
        if (value == lastValue && now - lastEmitAt < windowMs) {
            Log.d(DEBUG_TAG, "dedupe DROPPED '$value' (within ${now - lastEmitAt}ms)") // TEMP-DEBUG
            return@collect
        }
        lastValue = value
        lastEmitAt = now
        emit(value)
    }
}

/** Runs ML Kit on each frame and guarantees the [ImageProxy] is always closed. */
private class BarcodeAnalyzer(
    private val scanner: BarcodeScanner,
    private val resultExecutor: Executor,
    private val onBarcode: (String) -> Unit,
) : Analyzer {

    // TEMP-DEBUG: فقط از thread آنالیز (single-thread executor) خوانده/نوشته می‌شود.
    private var frameCount = 0

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        frameCount++
        if (frameCount == 1 || frameCount % FRAME_LOG_INTERVAL == 0) {
            Log.d(DEBUG_TAG, "frame #$frameCount analyzed") // TEMP-DEBUG
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            Log.d(DEBUG_TAG, "frame #$frameCount has NULL image") // TEMP-DEBUG
            imageProxy.close()
            return
        }

        try {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
                .addOnSuccessListener(resultExecutor) { barcodes ->
                    if (barcodes.isNotEmpty()) {
                        Log.d(DEBUG_TAG, "ML Kit found ${barcodes.size} barcode(s)") // TEMP-DEBUG
                    }
                    barcodes
                        .firstNotNullOfOrNull { it.rawValue?.takeIf(String::isNotBlank) }
                        ?.let(onBarcode)
                }
                .addOnFailureListener(DirectExecutor) { error ->
                    Log.w(TAG, "Barcode processing failed", error)
                    Log.d(DEBUG_TAG, "ML Kit process FAILED: $error") // TEMP-DEBUG
                }
                .addOnCompleteListener(DirectExecutor) { imageProxy.close() }
        } catch (e: Exception) {
            // e.g. scanner already closed while a frame was in flight
            Log.w(TAG, "Failed to analyze frame", e)
            Log.d(DEBUG_TAG, "frame #$frameCount analyze EXCEPTION: $e") // TEMP-DEBUG
            imageProxy.close()
        }
    }

    private companion object {
        const val TAG = "BarcodeAnalyzer"
        const val FRAME_LOG_INTERVAL = 30 // TEMP-DEBUG
        val DirectExecutor = Executor { it.run() }
    }
}
