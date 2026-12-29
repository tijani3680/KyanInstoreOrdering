package com.kyansoftco.instore.ordering.core.hardware.scanner.drivers

import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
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
 * - Anything else (unknown names) is judged by speed and length alone.
 *
 * Must be called from the main thread (from `Activity.dispatchKeyEvent`).
 */
@Singleton
class HardwareKeyScannerDecoder @Inject constructor() {

    /**
     * Logs timing and device info of every character and terminator key (NEVER which key it was, so typed passwords can't
     * leak into logs). Off by default. Turn it on only to find a new scanner's device name, then
     * add a matching word to [SCANNER_NAME_KEYWORDS].
     */
    @Volatile
    var isDiagnosticsEnabled: Boolean = false

    private val buffer = StringBuilder()

    private var lastKeyTimeMs = 0L
    private var lastKeyHandledAtMs = 0L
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
        val isTerminator = isTerminator(event.keyCode)
        val codePoint = printableCodePoint(event)
        val isPayloadKey = isTerminator || codePoint != NO_CODE_POINT
        val fromScanner = isPayloadKey && isScannerDevice(event)

        // UP و تکراری‌های اسکنر هم نباید به فیلد برسند؛ بقیه‌ی دستگاه‌ها نادیده گرفته می‌شوند.
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return fromScanner

        // کلیدهای بدون کاراکتر (دکمه‌ی اسکن روی PDA، Shift و ...) روی بافر و زمان‌بندی اثری ندارند.
        if (!isPayloadKey) return false

        trackSequence(event, fromScanner, isTerminator)

        if (isTerminator) {
            val emitted = flush(fromScanner, onBarcodeScanned)
            return emitted || fromScanner
        }

        buffer.appendCodePoint(codePoint)
        return fromScanner
    }

    /** Clears the buffer if this key doesn't continue the previous sequence, then remembers it. */
    private fun trackSequence(event: KeyEvent, fromScanner: Boolean, isTerminator: Boolean) {
        val handledAt = SystemClock.uptimeMillis()
        // زمان واقعی تولید رویداد: سنگین بودن main thread فاصله‌ی کاراکترهای یک اسکن را بزرگ نشان نمی‌دهد.
        // اگر سرویس اسکنر eventTime ننوشته باشد (۰)، به زمان پردازش برمی‌گردیم.
        val eventTime = event.eventTime.takeIf { it > 0L } ?: handledAt

        // بعضی سرویس‌های wedge برای Enter زمانی قدیمی‌تر از کاراکترهای قبلی می‌گذارند (فاصله منفی).
        // در این حالت eventTime قابل اعتماد نیست و فاصله با زمان پردازش سنجیده می‌شود.
        val eventGap = eventTime - lastKeyTimeMs
        val gap = if (eventGap >= 0L) eventGap else handledAt - lastKeyHandledAtMs
        val maxGap = if (fromScanner) SCANNER_MAX_INTER_KEY_DELAY_MS else DEFAULT_MAX_INTER_KEY_DELAY_MS

        if (isDiagnosticsEnabled) logKey(event, gap, maxGap, fromScanner, isTerminator)

        // A new scan starts after a pause, or when another device types.
        if (gap > maxGap || event.deviceId != lastDeviceId) buffer.setLength(0)

        lastKeyTimeMs = eventTime
        lastKeyHandledAtMs = handledAt
        lastDeviceId = event.deviceId
    }

    /** Ends the current sequence. @return true if it was a barcode and has been emitted. */
    private fun flush(fromScanner: Boolean, onBarcodeScanned: (String) -> Unit): Boolean {
        val barcode = buffer.toString().trim()
        buffer.setLength(0)

        // A recognised scanner is trusted with any length. For other devices, a very short run of
        // characters followed by the terminator is more likely a person typing than a scan.
        val minLength = if (fromScanner) MIN_SCANNER_BARCODE_LENGTH else MIN_UNKNOWN_DEVICE_BARCODE_LENGTH
        val isBarcode = barcode.length >= minLength

        if (isDiagnosticsEnabled) {
            val result = if (isBarcode) "emitted" else "rejected"
            Log.d(TAG, "flush $result: length=${barcode.length} (min=$minLength)")
        }

        if (isBarcode) onBarcodeScanned(barcode)
        return isBarcode
    }

    private fun isTerminator(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_TAB,
        -> true

        else -> false
    }

    /**
     * The key's character, or [NO_CODE_POINT] if it isn't printable. Negative values are combining
     * accents (which appendCodePoint() would reject); control characters are never part of a barcode.
     */
    private fun printableCodePoint(event: KeyEvent): Int {
        val codePoint = event.unicodeChar
        return if (codePoint > 0 && !Character.isISOControl(codePoint)) codePoint else NO_CODE_POINT
    }

    /** Is this a hardware scanner or a virtual wedge? Cached per device id once the device is known. */
    private fun isScannerDevice(event: KeyEvent): Boolean {
        val deviceId = event.deviceId
        if (deviceId == classifiedDeviceId) return classifiedIsScanner

        val device = event.device
        val name = device?.name?.lowercase(Locale.ROOT)
        val isScanner = isHardwareScanner(device, name) || isVirtualWedge(event, device, name)

        if (device != null) {
            classifiedDeviceId = deviceId
            classifiedIsScanner = isScanner
        }
        return isScanner
    }

    /** A real (non-virtual) device whose name looks like a barcode scanner. */
    private fun isHardwareScanner(device: InputDevice?, name: String?): Boolean = device != null &&
        !device.isVirtual &&
        name != null &&
        SCANNER_NAME_KEYWORDS.any { it in name }

    // پشتیبانی کنترل‌شده از Keyboard Wedge مجازی در دستگاه‌هایی مثل Honeywell EDA51
    private fun isVirtualWedge(event: KeyEvent, device: InputDevice?, name: String?): Boolean = event.deviceId == VIRTUAL_DEVICE_ID &&
        Build.MANUFACTURER.contains("honeywell", ignoreCase = true) &&
        (device == null || device.isVirtual) &&
        (name == null || name == "virtual" || "honeywell" in name) &&
        (event.source and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD

    private fun logKey(event: KeyEvent, gap: Long, maxGap: Long, fromScanner: Boolean, isTerminator: Boolean) {
        val device = event.device
        Log.d(
            TAG,
            "gap=${gap}ms maxGap=${maxGap}ms deviceId=${event.deviceId} device=${device?.name} " +
                "virtual=${device?.isVirtual} source=${event.source} flags=${event.flags} " +
                "buffer=${buffer.length} fromScanner=$fromScanner terminator=$isTerminator",
        )
    }

    private companion object {
        const val TAG = "KeyScanDiag"

        /** [printableCodePoint] result for keys that don't type a character. */
        const val NO_CODE_POINT = 0

        /** Device id of events injected by a virtual wedge service. */
        const val VIRTUAL_DEVICE_ID = -1

        // فاصله‌ی مجاز بین دو کلید یک اسکن. اسکنر شناخته‌شده (و wedge مجازی) می‌تواند کندتر باشد؛
        // بقیه‌ی دستگاه‌ها سخت‌گیرانه‌تر. اگر کیبورد فیزیکی هم وصل است، DEFAULT را کمتر کن
        // (مثلاً ۸۰) و با اسکنر واقعی تست کن که کاراکتر نمی‌افتد.
        const val SCANNER_MAX_INTER_KEY_DELAY_MS = 300L
        const val DEFAULT_MAX_INTER_KEY_DELAY_MS = 150L

        // حداقل طول فقط برای دستگاه ناشناس سخت‌گیرانه است؛ اسکنر شناخته‌شده هر طولی (حتی ۱) قبول است.
        const val MIN_SCANNER_BARCODE_LENGTH = 1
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
