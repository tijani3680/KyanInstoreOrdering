package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.content.Context
import android.content.pm.PackageManager.NameNotFoundException
import android.os.Build
import android.util.Log
import com.zcs.sdk.DriverManager
import com.zcs.sdk.HQrsanner
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * Reads barcodes from the built-in hardware scanner of ZCS devices (Z100 price checker kiosk, ...)
 * through the vendor SDK (SmartPos_*.jar -> com.zcs.sdk.HQrsanner).
 *
 * The scanner is powered ON only while the app is resumed and powered OFF when it is paused:
 * [onAppResume] / [onAppPause] must be called from the host Activity's onResume()/onPause().
 * While resumed, every collection of [barcodes] runs exactly one scan session
 * (open scanner -> read loop -> close scanner in `finally`).
 *
 * All SDK calls run on ONE dedicated thread, so open/close of consecutive sessions can never overlap.
 *
 * On devices that are not recognised as ZCS, [barcodes] is an empty flow and the vendor SDK
 * is never touched (its native code is meant for ZCS hardware only).
 *
 * ## Every HQrsanner method and where it is used
 *  - QRScanerPowerCtrl(ON/OFF)        open / close: powers the scan engine
 *  - QRscanConnect()                  open: opens the serial link to the engine (the SDK retries internally)
 *  - QRScanerCtrl(ON/OFF)             open / close: enables the scan engine
 *  - QRscanTimeOutSet(ms)             open: the ENGINE's own scan-session timeout (serial command)
 *  - QRscanGetStatus(status)          open: asks the engine if it answers (status[0] = 1 yes, -1 no); logged
 *  - QRstartDecoding()                open + after each read: "start scan" command (light on)
 *  - QRreciveData(buf, len, timeout)  read loop (default mode): polls every 50ms until data or timeout
 *  - QRstartDecdingAndReciveData(...) read loop ([ScanMode.TRIGGER_EACH_CYCLE], opt-in): sends "start scan"
 *                                     and then reads, in one call
 *  - QRstopDecoding()                 close: "stop scan" command
 *  - QRscanDisconect()                close: closes the serial link
 *
 * ## Facts from the SDK source
 *  - Read result: code 0 + len > 0 = data; code 0 + len == 0 = timeout; negative code = error
 *    (returned immediately, so the loop backs off instead of spinning).
 *
 * ## Still assumed (no docs)
 *  - Control byte 1 = ON and 0 = OFF for QRScanerPowerCtrl / QRScanerCtrl.
 *  - The scan engine stops itself after a good read, so it is re-armed with QRstartDecoding().
 *
 * Verify with `adb logcat -s ZcsScanner`.
 */
@Singleton
internal class ZcsScannerManager @Inject constructor(@param:ApplicationContext private val context: Context) {

    /** How the read loop asks the scanner for barcodes. */
    private enum class ScanMode {
        /** Original behavior: QRstartDecoding() once, then QRreciveData() polls; re-armed after a read. */
        ARM_THEN_READ,

        /**
         * Vendor's all-in-one call: every cycle sends "start scan" and then reads
         * (QRstartDecdingAndReciveData). This re-triggers the engine every [READ_TIMEOUT_MS], which may keep
         * the light on without gaps. NOT verified on the Z100 yet; try it only to fix the light switching off.
         */
        TRIGGER_EACH_CYCLE,
    }

    private companion object {
        const val TAG = "ZcsScanner"

        /** Keep ARM_THEN_READ: it is the behavior that is known to work on the device. */
        val SCAN_MODE = ScanMode.ARM_THEN_READ

        // Words looked for (lowercase) in Build.MANUFACTURER/BRAND/MODEL/DEVICE/PRODUCT.
        val DEVICE_KEYWORDS = listOf("zcs", "z100")

        // System package of ZCS firmware (the SDK binds to its service). Needs a <queries> entry on Android 11+.
        const val ZCS_SYSTEM_PACKAGE = "com.zcs.customized"

        const val SDK_OK = 0

        // --- Assumed protocol constants: change here if logcat shows otherwise ---
        const val CTRL_ON: Byte = 1
        const val CTRL_OFF: Byte = 0

        // One QRreciveData call blocks at most this long, so a pause is noticed within ~1 second.
        const val READ_TIMEOUT_MS = 1000

        // The scan ENGINE's own session timeout (QRscanTimeOutSet). Same value as before (known to work).
        const val SCAN_ENGINE_TIMEOUT_MS = 1000

        // The SDK reads up to 1024 bytes per call.
        const val BUFFER_SIZE = 2048

        // Pause after each read before re-arming, so a barcode that stays in front of the scanner
        // isn't read again and again.
        const val REARM_DELAY_MS = 500L

        const val MAX_OPEN_ATTEMPTS = 3
        const val OPEN_RETRY_DELAY_MS = 1000L

        // Negative read codes return immediately: wait a bit so the loop can't spin the CPU.
        const val READ_ERROR_BACKOFF_MS = 100L
        const val READ_ERROR_LOG_EVERY = 50
    }

    private val dispatcher = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "zcs-scanner").apply { isDaemon = true }
    }.asCoroutineDispatcher()

    // Runs the immediate "stop scan" on pause: off the main thread and off the scanner thread,
    // which may be blocked inside the SDK.
    private val abortExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "zcs-scanner-abort").apply { isDaemon = true }
    }

    // The scanner of the running session (null when closed or not opened yet).
    @Volatile
    private var activeScanner: HQrsanner? = null

    private val isAppResumed = MutableStateFlow(false)

    // Only touched from [dispatcher]'s thread.
    private var isSdkReady = false

    private val isZcsDevice: Boolean by lazy { detectZcsDevice() }

    /** باید از MainActivity.onResume() صدا زده بشه. */
    fun onAppResume() {
        Log.d(TAG, "onAppResume()")
        isAppResumed.value = true
    }

    /** باید از MainActivity.onPause() صدا زده بشه. */
    fun onAppPause() {
        Log.d(TAG, "onAppPause()")
        isAppResumed.value = false
        stopScanningNow()
    }

    /**
     * The read loop is blocked inside the SDK (up to [READ_TIMEOUT_MS], maybe longer), so the normal
     * cleanup in [scanSession] can lag behind a pause, and a process killed in that window never
     * runs it. QRstopDecoding() is meant to be called from another thread: it sends the "stop scan"
     * command (light off) and clears the SDK's internal run flag so the blocked read returns within
     * ~50ms. The regular cleanup afterwards still closes and powers off everything.
     */
    private fun stopScanningNow() {
        val scanner = activeScanner ?: return
        abortExecutor.execute {
            try {
                Log.d(TAG, "pause: QRstopDecoding -> ${scanner.QRstopDecoding()}")
            } catch (t: Throwable) {
                Log.e(TAG, "pause: QRstopDecoding failed", t)
            }
        }
    }

    /**
     * Barcodes read by the hardware scanner. Hot enough to be merged into the app pipeline:
     * a session starts when the app is resumed and is cancelled (scanner powered off) when it pauses
     * or when the collector goes away.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun barcodes(): Flow<String> {
        if (!isZcsDevice) return emptyFlow()

        // flatMapLatest cancels AND waits for the previous session (its finally block) before
        // starting the next one, so pause -> quick resume can't leave the scanner half-closed.
        return isAppResumed.flatMapLatest { resumed ->
            if (resumed) scanSession() else emptyFlow()
        }
    }

    // region session

    private fun scanSession(): Flow<String> = flow {
        val scanner = openScanner() ?: return@flow
        activeScanner = scanner
        try {
            readLoop(scanner)
        } finally {
            activeScanner = null
            // Cleanup must run even though the collector was cancelled.
            withContext(NonCancellable) { closeScanner(scanner) }
        }
    }
        .catch { error -> Log.e(TAG, "ZCS scanner session failed", error) }
        .flowOn(dispatcher)

    private suspend fun FlowCollector<String>.readLoop(scanner: HQrsanner) {
        val buffer = ByteArray(BUFFER_SIZE)
        val length = IntArray(1)
        var consecutiveErrors = 0

        while (currentCoroutineContext().isActive) {
            length[0] = 0
            val code = when (SCAN_MODE) {
                ScanMode.ARM_THEN_READ ->
                    scanner.QRreciveData(buffer, length, READ_TIMEOUT_MS)

                ScanMode.TRIGGER_EACH_CYCLE ->
                    scanner.QRstartDecdingAndReciveData(READ_TIMEOUT_MS, buffer, length)
            }
            val len = length[0]

            when {
                // Data.
                code == SDK_OK && len > 0 -> {
                    consecutiveErrors = 0
                    val barcode = decode(buffer, len)
                    if (barcode.isNotEmpty()) {
                        Log.d(TAG, "scan: length=${barcode.length}")
                        emit(barcode)
                    }
                    delay(REARM_DELAY_MS.milliseconds)
                    if (SCAN_MODE == ScanMode.ARM_THEN_READ) {
                        log("QRstartDecoding(re-arm)", scanner.QRstartDecoding())
                    }
                }

                // Error: back off instead of spinning (the SDK returns errors immediately).
                code < 0 -> {
                    consecutiveErrors++
                    if (consecutiveErrors == 1 || consecutiveErrors % READ_ERROR_LOG_EVERY == 0) {
                        Log.w(TAG, "read error code=$code (in a row: $consecutiveErrors)")
                    }
                    delay(READ_ERROR_BACKOFF_MS.milliseconds)
                }

                // code == 0 && len == 0: timed out, nothing scanned. Normal.
                else -> consecutiveErrors = 0
            }
        }
    }

    // endregion

    // region open / close

    private suspend fun openScanner(): HQrsanner? {
        for (attempt in 1..MAX_OPEN_ATTEMPTS) {
            tryOpenScanner()?.let { return it }
            if (attempt < MAX_OPEN_ATTEMPTS) delay(OPEN_RETRY_DELAY_MS.milliseconds)
        }
        Log.e(
            TAG,
            "Could not open the ZCS scanner after $MAX_OPEN_ATTEMPTS attempts. Is another app (e.g. the vendor scan app) holding it?",
        )
        return null
    }

    private fun tryOpenScanner(): HQrsanner? {
        try {
            val driverManager = DriverManager.getInstance()

            if (!isSdkReady) {
                val initResult = driverManager.baseSysDevice.sdkInit()
                log("sdkInit", initResult)
                if (initResult != SDK_OK) return null
                isSdkReady = true
            }

            val scanner = driverManager.hQrsannerDriver
            log("QRScanerPowerCtrl(ON)", scanner.QRScanerPowerCtrl(CTRL_ON))
            log("QRscanConnect", scanner.QRscanConnect())
            log("QRScanerCtrl(ON)", scanner.QRScanerCtrl(CTRL_ON))
            log("QRscanTimeOutSet", scanner.QRscanTimeOutSet(SCAN_ENGINE_TIMEOUT_MS))

            val status = ByteArray(16)
            log("QRscanGetStatus", scanner.QRscanGetStatus(status))
            Log.d(
                TAG,
                "engine status: ${if (status[0] == 1.toByte()) "answered" else "NO answer"} " +
                    "(bytes = ${status.joinToString(" ") { "%02X".format(it) }})",
            )

            // In TRIGGER_EACH_CYCLE mode the read loop sends "start scan" itself.
            if (SCAN_MODE == ScanMode.ARM_THEN_READ) {
                log("QRstartDecoding", scanner.QRstartDecoding())
            }

            // Return codes of the control calls are only logged (assumptions may be wrong);
            // a wrong guess is visible in logcat instead of silently blocking the scanner.
            return scanner
        } catch (t: Throwable) {
            // Includes UnsatisfiedLinkError when libSmartPosJni.so is missing / wrong ABI.
            Log.e(TAG, "Failed to open the ZCS scanner", t)
            return null
        }
    }

    /** Every step runs even if an earlier one throws, so the power is always switched off. */
    private fun closeScanner(scanner: HQrsanner) {
        val startedAt = System.currentTimeMillis()
        step("QRstopDecoding") { scanner.QRstopDecoding() }
        step("QRscanDisconect") {
            scanner.QRscanDisconect()
            SDK_OK
        }
        step("QRScanerCtrl(OFF)") { scanner.QRScanerCtrl(CTRL_OFF) }
        step("QRScanerPowerCtrl(OFF)") { scanner.QRScanerPowerCtrl(CTRL_OFF) }
        Log.d(TAG, "scanner closed (close took ${System.currentTimeMillis() - startedAt}ms)")
    }

    /** Runs one SDK call, logs its result and never lets an exception escape. */
    private inline fun step(name: String, block: () -> Int) {
        try {
            log(name, block())
        } catch (t: Throwable) {
            Log.e(TAG, "$name failed", t)
        }
    }

    // endregion

    private fun decode(buffer: ByteArray, length: Int): String = String(buffer, 0, length.coerceIn(0, buffer.size), Charsets.UTF_8)
        .filterNot { it == '\r' || it == '\n' || it == '\t' || it == '\u0000' }
        .trim()

    // region device detection

    private fun detectZcsDevice(): Boolean {
        val buildInfo = listOf(
            Build.MANUFACTURER,
            Build.BRAND,
            Build.MODEL,
            Build.DEVICE,
            Build.PRODUCT,
        ).joinToString(" | ")
        val lowered = buildInfo.lowercase(Locale.ROOT)

        val matchesBuild = DEVICE_KEYWORDS.any { it in lowered }
        val hasZcsPackage = isPackageInstalled(ZCS_SYSTEM_PACKAGE)
        val result = matchesBuild || hasZcsPackage

        // Info level on purpose: this is the line to read to adjust DEVICE_KEYWORDS.
        Log.i(
            TAG,
            "ZCS device check: build='$buildInfo' keywordMatch=$matchesBuild " +
                "zcsPackage=$hasZcsPackage -> supported=$result",
        )
        return result
    }

    @Suppress("DEPRECATION")
    private fun isPackageInstalled(packageName: String): Boolean = try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (e: NameNotFoundException) {
        false
    } catch (e: Exception) {
        Log.w(TAG, "Package lookup failed for $packageName", e)
        false
    }

    // endregion

    private fun log(what: String, code: Int) {
        Log.d(TAG, "$what -> $code")
    }
}
