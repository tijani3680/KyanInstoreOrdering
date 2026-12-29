package com.kyansoftco.salesmate.core.hardware.scanner.drivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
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
 * Reads barcodes from Bluebird PDA devices via BBAPI broadcast intents.
 *
 * [onAppResume] and [onAppPause] must be called from the host Activity's lifecycle.
 */
@Singleton
internal class BluebirdScannerManager @Inject constructor(@param:ApplicationContext private val context: Context) {

    private val isAppResumed = MutableStateFlow(false)
    private val isBluebirdDevice: Boolean by lazy { detectBluebirdDevice() }

    fun onAppResume() {
        isAppResumed.value = true
        openScanner()
    }

    fun onAppPause() {
        isAppResumed.value = false
        closeScanner()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun barcodes(): Flow<String> {
        if (!isBluebirdDevice) return emptyFlow()

        return isAppResumed.flatMapLatest { resumed ->
            if (resumed) decodeSession() else emptyFlow()
        }
    }

    /** Keeps the scanner open and a receiver registered for as long as it is collected. */
    private fun decodeSession(): Flow<String> = callbackFlow {
        openScanner()

        val receiver = createReceiver { barcode -> trySend(barcode) }
        val isRegistered = register(receiver)

        awaitClose {
            if (isRegistered) unregister(receiver)
            closeScanner()
        }
    }

    private fun createReceiver(onBarcode: (String) -> Unit) = object : BroadcastReceiver() {
        override fun onReceive(receivedContext: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val seq = intent.getIntExtra(BC.EXTRA_INT_DATA3, 0)

            when (action) {
                BC.ACTION_DECODING_DATA -> extractBarcode(intent, seq)?.let(onBarcode)

                BC.ACTION_REQUEST_FAILED -> Log.w(TAG, "Bluebird decode request failed, seq=$seq")

                BC.ACTION_REQUEST_SUCCESS,
                BC.ACTION_PARAMETER,
                BC.ACTION_GET_STATUS,
                -> Log.d(TAG, "Bluebird event action=$action seq=$seq")
            }
        }
    }

    private fun register(receiver: BroadcastReceiver): Boolean = try {
        val filter = IntentFilter().apply { BC.CALLBACK_ACTIONS.forEach(::addAction) }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to register Bluebird receiver", e)
        false
    }

    private fun unregister(receiver: BroadcastReceiver) {
        runCatching { context.unregisterReceiver(receiver) }
            .onFailure { Log.w(TAG, "Error unregistering Bluebird receiver", it) }
    }

    private fun openScanner() = sendCommand(BC.ACTION_OPEN, BC.SEQ_OPEN)

    private fun closeScanner() = sendCommand(BC.ACTION_CLOSE, BC.SEQ_CLOSE)

    private fun sendCommand(action: String, seq: Int) {
        if (!isBluebirdDevice) return

        runCatching {
            val intent = Intent(action)
                .putExtra(BC.EXTRA_HANDLE, BC.DEFAULT_HANDLE)
                .putExtra(BC.EXTRA_INT_DATA3, seq)
            context.sendBroadcast(intent)
        }.onFailure { Log.w(TAG, "Failed to send Bluebird command $action", it) }
    }

    /** @return the sanitized barcode, or null if the intent carries none. */
    private fun extractBarcode(intent: Intent, seq: Int): String? {
        val bytes = intent.getByteArrayExtra(BC.EXTRA_DECODING_DATA) ?: return null
        return decode(bytes, seq).sanitizeBarcode().takeIf { it.isNotEmpty() }
    }

    /** Decodes with the default charset (UTF-8), falling back to Shift-JIS. */
    private fun decode(bytes: ByteArray, seq: Int): String {
        val decoded = String(bytes)
        if (REPLACEMENT_CHAR !in decoded) return decoded

        return try {
            String(bytes, charset("Shift-JIS")).also {
                Log.d(TAG, "Decoded Bluebird payload with Shift-JIS fallback, seq=$seq")
            }
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Shift-JIS fallback failed, seq=$seq", e)
            decoded
        }
    }

    private fun detectBluebirdDevice(): Boolean {
        val buildInfo = listOf(
            Build.MANUFACTURER,
            Build.BRAND,
            Build.MODEL,
            Build.DEVICE,
            Build.PRODUCT,
        ).joinToString(" | ").lowercase(Locale.ROOT)
        return DEVICE_KEYWORDS.any { it in buildInfo }
    }

    private fun String.sanitizeBarcode(): String = filterNot { it == '\r' || it == '\n' || it == '\t' || it == '\u0000' }.trim()

    private companion object {
        const val TAG = "BluebirdScanner"
        const val REPLACEMENT_CHAR = '\uFFFD'
        val DEVICE_KEYWORDS = listOf("bluebird", "bbpos")
    }

    private object BC {
        const val DEFAULT_HANDLE: Int = -1
        const val SEQ_OPEN: Int = 100
        const val SEQ_CLOSE: Int = 200

        const val ACTION_REQUEST_SUCCESS: String = "kr.co.bluebird.android.bbapi.action.BARCODE_CALLBACK_REQUEST_SUCCESS"
        const val ACTION_REQUEST_FAILED: String = "kr.co.bluebird.android.bbapi.action.BARCODE_CALLBACK_REQUEST_FAILED"
        const val ACTION_DECODING_DATA: String = "kr.co.bluebird.android.bbapi.action.BARCODE_CALLBACK_DECODING_DATA"
        const val ACTION_PARAMETER: String = "kr.co.bluebird.android.bbapi.action.BARCODE_CALLBACK_PARAMETER"
        const val ACTION_GET_STATUS: String = "kr.co.bluebird.android.action.BARCODE_CALLBACK_GET_STATUS"

        const val ACTION_OPEN: String = "kr.co.bluebird.android.bbapi.action.BARCODE_OPEN"
        const val ACTION_CLOSE: String = "kr.co.bluebird.android.bbapi.action.BARCODE_CLOSE"

        const val EXTRA_DECODING_DATA: String = "EXTRA_BARCODE_DECODING_DATA"
        const val EXTRA_HANDLE: String = "EXTRA_HANDLE"
        const val EXTRA_INT_DATA3: String = "EXTRA_INT_DATA3"

        val CALLBACK_ACTIONS = listOf(
            ACTION_DECODING_DATA,
            ACTION_REQUEST_SUCCESS,
            ACTION_REQUEST_FAILED,
            ACTION_PARAMETER,
            ACTION_GET_STATUS,
        )
    }
}
