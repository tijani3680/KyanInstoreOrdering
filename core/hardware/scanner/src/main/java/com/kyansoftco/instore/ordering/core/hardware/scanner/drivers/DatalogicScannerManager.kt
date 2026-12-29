package com.kyansoftco.salesmate.core.hardware.scanner.drivers

import android.os.Build
import android.util.Log
import com.datalogic.decode.BarcodeManager
import com.datalogic.decode.DecodeResult
import com.datalogic.decode.ReadListener
import com.datalogic.decode.StartListener
import com.datalogic.decode.StopListener
import com.datalogic.decode.TimeoutListener
import com.datalogic.decode.configuration.KeyboardWedge
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Reads barcodes from Datalogic PDA devices via the Datalogic Decode SDK.
 *
 * The keyboard wedge is disabled while the app is resumed, so a barcode isn't also typed.
 * [onAppResume] and [onAppPause] must be called from the host Activity's lifecycle.
 */
@Singleton
internal class DatalogicScannerManager @Inject constructor() {

    private val isAppResumed = MutableStateFlow(false)
    private val isDatalogicDevice: Boolean by lazy { detectDatalogicDevice() }

    private var barcodeManager: BarcodeManager? = null

    fun onAppResume() {
        isAppResumed.value = true
        if (!isDatalogicDevice) return
        ensureManager()?.let(::disableKeyboardWedge)
    }

    fun onAppPause() {
        isAppResumed.value = false
        val manager = barcodeManager ?: return
        restoreKeyboardWedge(manager)
        stopDecode(manager)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun barcodes(): Flow<String> {
        if (!isDatalogicDevice) return emptyFlow()

        return isAppResumed.flatMapLatest { resumed ->
            if (resumed) decodeSession() else emptyFlow()
        }
    }

    /** Listens for decode results for as long as it is collected. */
    private fun decodeSession(): Flow<String> = callbackFlow {
        val manager = ensureManager()
        if (manager == null) {
            close()
            return@callbackFlow
        }

        disableKeyboardWedge(manager)

        val listeners = SessionListeners { barcode -> trySend(barcode) }
        try {
            listeners.addTo(manager)
            Log.d(TAG, "Datalogic listeners registered")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to register Datalogic listeners", t)
            // Remove whatever was added before the failure.
            listeners.removeFrom(manager)
            close(t)
            return@callbackFlow
        }

        awaitClose {
            stopDecode(manager)
            listeners.removeFrom(manager)
            restoreKeyboardWedge(manager)
            Log.d(TAG, "Datalogic session closed")
        }
    }

    /** The listeners of one decode session, added and removed together. */
    private class SessionListeners(onBarcode: (String) -> Unit) {

        private val read = ReadListener { result: DecodeResult? ->
            val raw = result?.text
            if (raw.isNullOrBlank()) {
                Log.w(TAG, "Datalogic read returned empty/null result")
            } else {
                val barcode = raw.sanitizeBarcode()
                if (barcode.isNotEmpty()) onBarcode(barcode)
            }
        }
        private val start = StartListener { Log.d(TAG, "onScanStarted") }
        private val stop = StopListener { Log.d(TAG, "onScanStopped") }
        private val timeout = TimeoutListener { Log.d(TAG, "onScanTimeout") }

        fun addTo(manager: BarcodeManager) {
            manager.addReadListener(read)
            manager.addStartListener(start)
            manager.addStopListener(stop)
            manager.addTimeoutListener(timeout)
        }

        fun removeFrom(manager: BarcodeManager) {
            runCatching { manager.removeReadListener(read) }.onFailure { }
            runCatching { manager.removeStartListener(start) }.onFailure { }
            runCatching { manager.removeStopListener(stop) }.onFailure { }
            runCatching { manager.removeTimeoutListener(timeout) }.onFailure { }
        }

        private fun String.sanitizeBarcode(): String = filterNot { it == '\r' || it == '\n' || it == '\t' || it == '\u0000' }.trim()
    }

    private fun ensureManager(): BarcodeManager? {
        barcodeManager?.let { return it }
        return try {
            BarcodeManager().also {
                barcodeManager = it
                Log.d(TAG, "Datalogic BarcodeManager initialized")
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize Datalogic BarcodeManager", t)
            null
        }
    }

    private fun stopDecode(manager: BarcodeManager) {
        runCatching { manager.stopDecode() }
            .onFailure { Log.w(TAG, "Datalogic stopDecode failed", it) }
    }

    private fun disableKeyboardWedge(manager: BarcodeManager) = setKeyboardWedge(manager, enabled = false, onlyOnFocus = false)

    private fun restoreKeyboardWedge(manager: BarcodeManager) = setKeyboardWedge(manager, enabled = true, onlyOnFocus = true)

    private fun setKeyboardWedge(manager: BarcodeManager, enabled: Boolean, onlyOnFocus: Boolean) {
        try {
            val wedge = KeyboardWedge(manager)
            wedge.onlyOnFocus.set(onlyOnFocus)
            wedge.enable.set(enabled)
            // The second argument makes the change persistent only when restoring the wedge.
            val result = wedge.store(manager, enabled)
            Log.d(TAG, "Datalogic KeyboardWedge enabled=$enabled result=$result")
        } catch (t: Throwable) {
            Log.w(TAG, "Datalogic KeyboardWedge update failed (enabled=$enabled)", t)
        }
    }

    private fun detectDatalogicDevice(): Boolean {
        val buildInfo = listOf(
            Build.MANUFACTURER,
            Build.BRAND,
            Build.MODEL,
            Build.DEVICE,
            Build.PRODUCT,
        ).joinToString(" | ").lowercase(Locale.ROOT)
        return DEVICE_KEYWORDS.any { it in buildInfo } && isSdkPresent()
    }

    private fun isSdkPresent(): Boolean = runCatching { Class.forName("com.datalogic.decode.BarcodeManager") }.isSuccess

    private companion object {
        const val TAG = "DatalogicScanner"
        val DEVICE_KEYWORDS = listOf("datalogic", "memor", "skorpio", "joya", "falcon")
    }
}
