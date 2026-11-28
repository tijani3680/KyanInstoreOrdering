package com.kyansoftco.instore.ordering.core.navigation

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * واسطه‌ی ساده برای رد و بدل کردن نتیجه بین یک مقصد (مثلاً دیالوگ) و صفحه‌ی والدی
 * که آن را باز کرده. هر درخواست با یک requestKey یکتا شناسایی می‌شود تا اگر چند
 * صفحه هم‌زمان همین دیالوگ را باز کرده باشند با هم تداخل نکنند.
 */
class NavResultStore {
    private val results: SnapshotStateMap<String, Any?> = mutableStateMapOf()

    fun <T> setResult(requestKey: String, result: T) {
        results[requestKey] = result
    }

    // فقط می‌خواند، پاک نمی‌کند؛ پاک کردن را جدا و آگاهانه انجام می‌دهیم
    // تا داخل composition side-effect نداشته باشیم.
    @Suppress("UNCHECKED_CAST")
    fun <T> peekResult(requestKey: String): T? = results[requestKey] as T?

    fun clearResult(requestKey: String) {
        results.remove(requestKey)
    }
}

val LocalNavResultStore = staticCompositionLocalOf<NavResultStore> {
    error("NavResultStore provided نشده است")
}
