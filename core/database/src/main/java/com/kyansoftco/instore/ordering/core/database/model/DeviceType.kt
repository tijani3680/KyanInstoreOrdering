package com.kyansoftco.instore.ordering.core.database.model

enum class DeviceType(val value: Int) {
    ANDROID(1),
    KIOSK(2),
    ANDROID_SEP_V1(3),
    ANDROID_BEH_PARDAKHT_MELLAT_V1(4),
    ;

    companion object {
        fun fromValue(value: Int): DeviceType =
            entries.firstOrNull { it.value == value } ?: DeviceType.KIOSK
    }
}
