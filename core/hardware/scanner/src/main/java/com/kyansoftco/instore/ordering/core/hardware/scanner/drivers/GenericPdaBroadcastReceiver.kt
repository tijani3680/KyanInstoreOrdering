package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.get
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Receives barcodes that PDA scanner services deliver as broadcasts.
 *
 * It never claims or configures the scanner: broadcast output must be set up on the device.
 * The receiver is exported, so any app can send a barcode: treat it as untrusted input.
 */
@Singleton
internal class GenericPdaBroadcastReceiver @Inject constructor(@param:ApplicationContext private val context: Context) {

    /** Each collector registers its own receiver, which is removed when collection stops. */
    fun barcodes(): Flow<String> = callbackFlow {
        val receiver = createReceiver { barcode -> trySend(barcode) }
        val isRegistered = register(receiver)

        awaitClose {
            if (isRegistered) unregister(receiver)
        }
    }

    private fun createReceiver(onBarcode: (String) -> Unit) = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // An explicit intent can reach an exported receiver without matching the filter.
            val extraKeys = EXTRA_KEYS_BY_ACTION[intent?.action] ?: return
            if (intent == null) return
            Log.d(TAG, "Received intent action=${intent.action} extras=${intent.extras?.keySet()}")
            extractBarcode(intent, extraKeys)?.let(onBarcode)
        }
    }

    private fun register(receiver: BroadcastReceiver): Boolean = try {
        val filter = IntentFilter().apply {
            EXTRA_KEYS_BY_ACTION.keys.forEach(::addAction)
            // Some scanner services add this category; intents without it still match.
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to register PDA broadcast receiver", e)
        false
    }

    private fun unregister(receiver: BroadcastReceiver) {
        try {
            context.unregisterReceiver(receiver)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Receiver was already unregistered", e)
        }
    }

    /** The first non-blank string extra, in the order of [extraKeys]. */
    private fun extractBarcode(intent: Intent, extraKeys: List<String>): String? {
        // Newland also broadcasts failed reads.
        if (intent.getStringExtra("SCAN_STATE") == "fail") return null
        return extraKeys.firstNotNullOfOrNull { key ->
            intent.getStringExtra(key)?.trim()?.takeIf { it.isNotEmpty() }
        }
    }

    private companion object {
        const val TAG = "GenericPdaReceiver"

        val COMMON_EXTRA_KEYS = listOf(
            "barcode_string",
            "barocode",
            "data",
            "decode_data",
            "barcode",
            "com.symbol.datawedge.data_string",
            "SCAN_BARCODE1",
        )

        // To support a new device, add its action and extra name here.
        val EXTRA_KEYS_BY_ACTION: Map<String, List<String>> = mapOf(
            // Set this action on configurable devices (Zebra DataWedge, Honeywell Data Intent).
            "kyan.SCAN" to COMMON_EXTRA_KEYS,
            "android.intent.ACTION_DECODE_DATA" to COMMON_EXTRA_KEYS, // Urovo
            "com.symbol.datawedge.api.RESULT_ACTION" to COMMON_EXTRA_KEYS,
            "com.honeywell.decode.intent.action.EDIT_DATA" to COMMON_EXTRA_KEYS,
            "com.honeywell.aidc.action.ACTION_BARCODE_DATA" to COMMON_EXTRA_KEYS,
            "nlscan.action.SCANNER_RESULT" to listOf("SCAN_BARCODE1"), // Newland
            "com.sunmi.scanner.ACTION_DATA_CODE_RECEIVED" to listOf("data"), // Sunmi
            "com.datalogic.decodewedge.decode_action" to
                listOf("com.datalogic.decode.intentwedge.barcode_string"), // Datalogic
            "com.android.server.scannerservice.broadcast" to
                listOf("m3scannerdata", "scannerdata"), // M3, Seuic
            "unitech.scanservice.data" to listOf("text"), // Unitech
            "com.scanner.broadcast" to listOf("data"), // Chainway
            "android.intent.action.SCANRESULT" to listOf("value"), // iData
        )
    }
}
