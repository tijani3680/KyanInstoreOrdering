package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import androidx.annotation.MainThread
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Detects keyboard-wedge scanners: they "type" the barcode very fast and finish with a terminator
 * key (Enter, Numpad Enter or Tab). Human typing is too slow (or too short) to be mistaken for a scan.
 *
 * - There is NO maximum barcode length. The buffer can't grow without bound anyway: it is cleared
 *   after every pause between keys, when the typing device changes, and on every terminator.
 * - Keys coming from a recognised scanner device (see [SCANNER_NAME_KEYWORDS]) are always consumed,
 *   so a barcode is never typed into whichever text field happens to have focus. That device is
 *   trusted more: it may be slower between keys, and its barcode may be any length.
 * - Anything else (virtual wedge services, unknown names) is judged by speed and length alone.
 *
 * Must be called from the main thread (from `Activity.dispatchKeyEvent`).
 */
@Singleton
class HardwareKeyScannerDecoder @Inject constructor() {

    /**
     * Logs timing and device info of every key (NEVER which key it was, so typed passwords can't
     * leak into logs). Off by default. Turn it on only to find a new scanner's device name, then
     * add a matching word to [SCANNER_NAME_KEYWORDS].
     */
    @Volatile
    var isDiagnosticsEnabled: Boolean = false

    private val buffer = StringBuilder()
    private var lastKeyTimeMs = 0L
    private var lastDeviceId = Int.MIN_VALUE

    // All the keys of a scan come from the same device, so the last answer is remembered. That
    // avoids looking the device up and lowercasing its name on every single key.
    private var classifiedDeviceId = Int.MIN_VALUE
    private var classifiedIsScanner = false

    /**
     * @return true if the event must not reach the focused view: either it completed a scan,
     * or it is a character / terminator key from a recognised scanner device.
     */
    @MainThread
    fun handleKeyEvent(event: KeyEvent, onBarcodeScanned: (String) -> Unit): Boolean {
        // Looked at once per event and reused below.
        val isTerminator = isTerminator(event.keyCode)
        val codePoint = printableCodePoint(event)
        val isPayloadKey = isTerminator || codePoint != NO_CODE_POINT
        val fromScanner = isPayloadKey && isScannerDevice(event)

        // UP و تکراری‌های اسکنر هم نباید به فیلد برسند؛ بقیه‌ی دستگاه‌ها مثل قبل نادیده گرفته می‌شوند.
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return fromScanner

        // زمان واقعی تولید رویداد: سنگین بودن main thread فاصله‌ی کاراکترهای یک اسکن را بزرگ نشان نمی‌دهد.
        // اگر سرویس اسکنر eventTime ننوشته باشد (۰)، به زمان پردازش برمی‌گردیم.
        val now = event.eventTime.takeIf { it > 0L } ?: SystemClock.uptimeMillis()
        val gap = now - lastKeyTimeMs
        val maxGap = if (fromScanner) SCANNER_MAX_INTER_KEY_DELAY_MS else DEFAULT_MAX_INTER_KEY_DELAY_MS

        if (isDiagnosticsEnabled) logKey(event, gap, maxGap, fromScanner, isTerminator)

        // A new scan starts after a pause, after a clock oddity, or when another device types.
        if (gap !in 0L..maxGap || event.deviceId != lastDeviceId) {
            buffer.setLength(0)
        }
        lastKeyTimeMs = now
        lastDeviceId = event.deviceId

        if (isTerminator) return flush(fromScanner, onBarcodeScanned) || fromScanner

        if (codePoint != NO_CODE_POINT) buffer.appendCodePoint(codePoint)
        return fromScanner
    }

    private fun flush(isFromScanner: Boolean, onBarcodeScanned: (String) -> Unit): Boolean {
        val barcode = buffer.toString().trim()
        buffer.setLength(0)

        // A recognised scanner is trusted with any length. For other devices, a very short run of
        // characters followed by the terminator is more likely a person typing than a scan.
        val minLength = if (isFromScanner) 1 else MIN_UNKNOWN_DEVICE_BARCODE_LENGTH
        if (barcode.length < minLength) {
            if (isDiagnosticsEnabled) Log.d(TAG, "flush rejected: length=${barcode.length} (min=$minLength)")
            return false
        }

        if (isDiagnosticsEnabled) Log.d(TAG, "flush emitted: length=${barcode.length}")
        onBarcodeScanned(barcode)
        return true
    }

    private fun isTerminator(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_ENTER ||
            keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
            keyCode == KeyEvent.KEYCODE_TAB

    /**
     * The key's character, or [NO_CODE_POINT] if it isn't printable. Negative values are combining
     * accents (which appendCodePoint() would reject); control characters are never part of a barcode.
     */
    private fun printableCodePoint(event: KeyEvent): Int {
        val codePoint = event.unicodeChar
        return if (codePoint > 0 && !Character.isISOControl(codePoint)) codePoint else NO_CODE_POINT
    }

    /** Is this a real (non-virtual) device whose name looks like a barcode scanner? Cached per device id. */
    private fun isScannerDevice(event: KeyEvent): Boolean {
        val deviceId = event.deviceId
        if (deviceId == classifiedDeviceId) return classifiedIsScanner

        // Not cached when missing: the device may show up a moment later.
        val device = event.device ?: return false

        val name = device.name?.lowercase(Locale.ROOT)
        val isScanner = !device.isVirtual && name != null && SCANNER_NAME_KEYWORDS.any { it in name }

        classifiedDeviceId = deviceId
        classifiedIsScanner = isScanner
        return isScanner
    }

    private fun logKey(
        event: KeyEvent,
        gap: Long,
        maxGap: Long,
        fromScanner: Boolean,
        isTerminator: Boolean,
    ) {
        val device = event.device
        Log.d(
            TAG,
            "gap=${gap}ms maxGap=${maxGap}ms deviceId=${event.deviceId} device=${device?.name} " +
                "virtual=${device?.isVirtual} source=${event.source} " +
                "buffer=${buffer.length} fromScanner=$fromScanner terminator=$isTerminator",
        )
    }

    private companion object {
        const val TAG = "KeyScanDiag"

        /** [printableCodePoint] result for keys that don't type a character. */
        const val NO_CODE_POINT = 0

        // فاصله‌ی مجاز بین دو کلید یک اسکن. اسکنر شناخته‌شده می‌تواند کندتر باشد (بلوتوث / USB کند)؛
        // بقیه‌ی دستگاه‌ها (مثل سرویس wedge مجازی) سخت‌گیرانه‌تر. اگر کیبورد فیزیکی هم وصل است،
        // DEFAULT را کمتر کن (مثلاً ۸۰) و با اسکنر واقعی تست کن که کاراکتر نمی‌افتد.
        const val SCANNER_MAX_INTER_KEY_DELAY_MS = 300L
        const val DEFAULT_MAX_INTER_KEY_DELAY_MS = 150L

        // حداقل طول فقط برای دستگاه ناشناس؛ اسکنر شناخته‌شده هر طولی (حتی ۱) قبول است.
        const val MIN_UNKNOWN_DEVICE_BARCODE_LENGTH = 4

        // بخشی از اسم دستگاه HID اسکنر (حروف کوچک). مثال واقعی: "2D BarCode Scanner 2D BarCode Scanner".
        // اگر کیوسکی اسکنر با اسم دیگری دارد، isDiagnosticsEnabled را روشن کن، اسم را از لاگ بخوان
        // و بخشی از آن را اینجا اضافه کن.
        val SCANNER_NAME_KEYWORDS = listOf(
            "scan", "barcode", "bar code", "qr",
            "symbol", "zebra", "honeywell", "datalogic", "newland",
            "opticon", "metrologic", "unitech", "cino", "point mobile",
        )
    }
}
