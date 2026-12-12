package com.kyansoftco.instore.ordering.core.model

data class UserSession(
    val deviceId: String,
    val deviceType: UserDeviceType,
    val deviceSession: String?,
    val deviceName: String,
    val operatorId: Int,
    val workerId: Long,
    val workerFullName: String,
    val username: String,
    val accessToken: String,
    val displayName: String,
    val retailStoreId: Int,
    val workstationId: Int,
    val targetRetailStoreId: Int,
    val targetRetailStoreName: String,
) {
    enum class UserDeviceType(val value: Int) {
        ANDROID(1),
        KIOSK(2),
        ANDROID_SEP_V1(3),
        ANDROID_BEH_PARDAKHT_MELLAT_V1(4),
        ;

        companion object {
            fun fromDeviceTypeValue(value: Int): UserDeviceType =
                entries.firstOrNull { it.value == value } ?: UserDeviceType.KIOSK
        }
    }
}
