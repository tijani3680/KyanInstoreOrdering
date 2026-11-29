package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Barcodes broadcast by PDA scanner services (Point Mobile / Urovo style decode intents,
 * Zebra DataWedge, Honeywell).
 *
 * The receiver is registered only while the returned [Flow] is being collected and is
 * always unregistered when collection ends, so there is no manual start/stop state.
 */
@Singleton
internal class GenericPdaBroadcastReceiver @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    fun barcodes(): Flow<String> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent == null || intent.action !in SUPPORTED_ACTIONS) return
                extractBarcode(intent)?.let { trySend(it) }
            }
        }

        val isRegistered = try {
            // Vendor scanner services are separate apps, so the receiver must be exported.
            // The explicit flag is mandatory on Android 14+.
            ContextCompat.registerReceiver(
                context,
                receiver,
                INTENT_FILTER,
                ContextCompat.RECEIVER_EXPORTED,
            )
            true
        } catch (e: Exception) {
            // Never throw here: the flow just stays silent instead of crashing its collector.
            Log.e(TAG, "Failed to register PDA broadcast receiver", e)
            false
        }

        awaitClose {
            if (isRegistered) {
                try {
                    context.unregisterReceiver(receiver)
                } catch (e: IllegalArgumentException) {
                    Log.w(TAG, "Receiver was already unregistered", e)
                }
            }
        }
    }

    private fun extractBarcode(intent: Intent): String? =
        BARCODE_EXTRA_KEYS.firstNotNullOfOrNull { key ->
            intent.getStringExtra(key)?.trim()?.takeIf { it.isNotEmpty() }
        }

    private companion object {
        const val TAG = "GenericPdaReceiver"

        // Also used by PM85 / Urovo-style devices.
        const val ACTION_GENERIC_DECODE = "android.intent.ACTION_DECODE_DATA"
        const val ACTION_ZEBRA_DATAWEDGE = "com.symbol.datawedge.api.RESULT_ACTION"
        const val ACTION_HONEYWELL_DECODE = "com.honeywell.decode.intent.action.EDIT_DATA"

        val SUPPORTED_ACTIONS = setOf(
            ACTION_GENERIC_DECODE,
            ACTION_ZEBRA_DATAWEDGE,
            ACTION_HONEYWELL_DECODE,
        )

        val INTENT_FILTER = IntentFilter().apply {
            SUPPORTED_ACTIONS.forEach { addAction(it) }
        }

        // Checked in order; the first non-blank value wins.
        val BARCODE_EXTRA_KEYS = listOf(
            "barcode_string",
            "barocode", // legacy misspelled key used by some PM85 firmwares
            "data",
            "com.symbol.datawedge.data_string",
            "SCAN_BARCODE1",
        )
    }
}
