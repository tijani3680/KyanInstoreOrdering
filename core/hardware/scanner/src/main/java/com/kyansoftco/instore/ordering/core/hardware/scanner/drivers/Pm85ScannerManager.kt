package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import device.common.DecodeResult
import device.common.DecodeStateCallback
import device.common.ScanConst
import device.sdk.ScanManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Pm85ScannerManager"
private const val FAILED_BARCODE_MSG = "READ_FAIL"

/**
 * Reads barcodes from the built-in scanner of Point Mobile PM85 devices.
 *
 * Each collection of [barcodes] registers its own broadcast receiver and decode-state callback.
 * [onAppPause] and [onAppResume] must be called from the host Activity's onPause()/onResume().
 * This relies on the Activity actually pausing/resuming with the screen lock — MainActivity must
 * NOT set showWhenLocked/turnScreenOn, or the Activity stays resumed through screen-off and these
 * callbacks never fire, leaving the PM85's physical scan key disconnected from the native scan
 * service after the screen locks/unlocks.
 */
@Singleton
internal class Pm85ScannerManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    private companion object {
        const val BROADCAST_RESULT_TYPE = ScanConst.ResultType.DCD_RESULT_USERMSG
        const val KEYBOARD_RESULT_TYPE = ScanConst.ResultType.DCD_RESULT_KBDMSG
    }

    private var scanner: ScanManager? = null

    // ساخته و نگه داشته می‌شن توسط barcodes() تا طول عمر جریان؛ onAppPause/onAppResume
    // همین instance های receiver/callback رو دوباره register/unregister می‌کنن.
    private var activeReceiver: BroadcastReceiver? = null
    private var activeStateCallback: DecodeStateCallback? = null
    private var isScanReceiverRegistered = false
    private var isScanStateCallbackRegistered = false

    // معادل isOnPauseLifeCycleCalledOnce قدیمی: جلوی resume بی‌معنی رو می‌گیره وقتی
    // onResume بدون onPause قبلی صدا زده بشه (مثلاً همون اولین دفعه‌ی اجرای اپ).
    private var hasPausedAtLeastOnce = false

    init {
        scanner = createScanner()
    }

    /** باید از MainActivity.onPause() صدا زده بشه. */
    fun onAppPause() {
        hasPausedAtLeastOnce = true
        val activeScanner = scanner

        unregisterScanCallbacks(activeScanner)

        // مثل پیاده‌سازی قبلی: روی پاز، مود رو به کیبورد-وج سوییچ می‌کنیم.
        runCatching { activeScanner?.aDecodeSetResultType(KEYBOARD_RESULT_TYPE) }
            .onFailure { Log.w(TAG, "Error switching PM85 to keyboard mode on pause", it) }

        Log.d(TAG, "PM85 paused (app onPause)")
    }

    /** باید از MainActivity.onResume() صدا زده بشه. */
    fun onAppResume() {
        if (!hasPausedAtLeastOnce) {
            // اولین resume: barcodes() خودش موقع اولین collect همه‌چیز رو ثبت می‌کنه.
            Log.d(TAG, "PM85 onAppResume skipped — no prior pause")
            return
        }

        val receiver = activeReceiver
        val stateCallback = activeStateCallback
        if (receiver == null || stateCallback == null) {
            Log.d(TAG, "PM85 onAppResume skipped — no active barcodes() collector")
            return
        }

        // Instance تازه می‌سازیم: روی برخی فریمورها instance قدیمی بعد از suspend
        // طولانی دیگه معتبر نیست.
        val activeScanner = createScanner()
        if (activeScanner == null) {
            Log.e(TAG, "PM85 onAppResume: failed to create ScanManager")
            return
        }
        scanner = activeScanner

        try {
            registerScanCallbacks(activeScanner, receiver, stateCallback)
            Log.d(TAG, "PM85 resumed (app onResume), lastError=${activeScanner.aDecodeGetLastError()}")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to resume PM85 scanner", e)
        }
    }

    fun barcodes(): Flow<String> = callbackFlow {
        if (scanner == null) {
            Log.w(TAG, "PM85 ScanManager is null, barcode stream won't work")
            close()
            return@callbackFlow
        }

        // Reused between broadcasts. Only touched from the receiver, which runs on the main thread.
        val decodeResult = DecodeResult()

        val stateCallback = object : DecodeStateCallback(Handler(Looper.getMainLooper())) {
            override fun onChangedState(state: Int) {
                Log.d(TAG, "PM85 scanner state changed: $state")
            }
        }
        activeStateCallback = stateCallback

        // این receiver هر بار scanner فعلی (var سطح کلاس) رو می‌خونه، نه یک instance
        // ثابت — چون onAppResume ممکنه scanner رو با یک instance تازه عوض کرده باشه.
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receivedContext: Context?, intent: Intent?) {
                val currentScanner = scanner ?: return
                val barcode = intent?.let { readBarcode(currentScanner, decodeResult, it) } ?: return
                trySend(barcode)
            }
        }
        activeReceiver = receiver

        try {
            registerScanCallbacks(scanner, receiver, stateCallback)
            Log.d(TAG, "PM85 receiver registered successfully")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to register PM85 scanner callbacks/receiver", e)
        }

        awaitClose {
            unregisterScanCallbacks(scanner)
            activeReceiver = null
            activeStateCallback = null
            Log.d(TAG, "PM85 barcode stream closed")
        }
    }

    /** Registers the broadcast receiver + decode-state callback, and switches to broadcast result mode. */
    private fun registerScanCallbacks(
        activeScanner: ScanManager?,
        receiver: BroadcastReceiver,
        stateCallback: DecodeStateCallback,
    ) {
        if (!isScanReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(ScanConst.INTENT_USERMSG)
                addAction(ScanConst.INTENT_EVENT)
            }
            // Exported on purpose: the scan result is broadcast by the scanner service (another process).
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
            isScanReceiverRegistered = true
        }

        if (!isScanStateCallbackRegistered) {
            activeScanner?.aRegisterDecodeStateCallback(stateCallback)
            isScanStateCallbackRegistered = true
        }

        activeScanner?.aDecodeSetResultType(BROADCAST_RESULT_TYPE)
    }

    /** Unregisters the broadcast receiver + decode-state callback, if currently registered. */
    private fun unregisterScanCallbacks(activeScanner: ScanManager?) {
        val receiver = activeReceiver
        val stateCallback = activeStateCallback

        if (activeScanner != null && isScanStateCallbackRegistered && stateCallback != null) {
            runCatching { activeScanner.aUnregisterDecodeStateCallback(stateCallback) }
                .onFailure { Log.w(TAG, "Error unregistering PM85 state callback", it) }
            isScanStateCallbackRegistered = false
        }

        if (isScanReceiverRegistered && receiver != null) {
            runCatching { context.unregisterReceiver(receiver) }
                .onFailure { Log.w(TAG, "Error unregistering PM85 receiver", it) }
            isScanReceiverRegistered = false
        }
    }

    private fun createScanner(): ScanManager? = try {
        ScanManager().also { Log.d(TAG, "PM85 ScanManager initialized successfully") }
    } catch (e: Throwable) {
        Log.e(TAG, "Failed to initialize PM85 ScanManager", e)
        null
    }

    /**
     * Extracts a cleaned barcode from a scanner broadcast.
     * Returns null for failed reads, unrelated actions, empty results, or if reading throws.
     */
    private fun readBarcode(
        scanner: ScanManager,
        decodeResult: DecodeResult,
        intent: Intent,
    ): String? = try {
        val rawResult = when (intent.action) {
            ScanConst.INTENT_USERMSG -> {
                scanner.aDecodeGetResult(decodeResult.recycle())
                decodeResult.toString()
            }

            ScanConst.INTENT_EVENT -> {
                val length = intent.getIntExtra(ScanConst.EXTRA_EVENT_DECODE_LENGTH, 0)
                intent.getByteArrayExtra(ScanConst.EXTRA_EVENT_DECODE_VALUE)?.let { String(it, 0, length) }
            }

            else -> null
        }

        rawResult
            ?.takeUnless { it.isEmpty() || it == FAILED_BARCODE_MSG }
            ?.sanitizeBarcode()
            ?.takeIf { it.isNotEmpty() }
    } catch (e: Exception) {
        Log.e(TAG, "Error processing PM85 broadcast result", e)
        null
    }

    private fun String.sanitizeBarcode(): String =
        filterNot { it == '\r' || it == '\n' || it == '\t' }.trim()
}
