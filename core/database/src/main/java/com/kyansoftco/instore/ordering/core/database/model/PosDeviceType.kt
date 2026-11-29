package com.kyansoftco.instore.ordering.core.database.model

enum class PosDeviceType(val value: Int) {
    UNKNOWN(0),
    SAMAN_LINUX(1), // دستگاه پز لینوکسی سامان
    SAMAN_SMART_POS(2), // دستگاه پز اندرویدی سامان
    BEH_PARDAKHT_MELLAT_SMART_POS(3), // دستگاه پز اندرویدی به پرداخت ملت
    ;

    companion object {
        fun fromValue(value: Int?): PosDeviceType =
            entries.firstOrNull { it.value == value } ?: UNKNOWN

        fun fromString(value: String?): PosDeviceType {
            if (value.isNullOrBlank()) return UNKNOWN

            // ۱. بررسی اگر عدد باشد (مانند "1")
            val numericValue = value.toIntOrNull()
            if (numericValue != null) {
                return fromValue(numericValue)
            }

            // ۲. بررسی حالت متنی (مانند "sep-linux")
            return when (value.trim().lowercase()) {
                "sep-linux" -> SAMAN_LINUX
                else -> UNKNOWN
            }
        }
    }
}
