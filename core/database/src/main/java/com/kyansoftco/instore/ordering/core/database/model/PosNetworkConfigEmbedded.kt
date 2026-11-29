package com.kyansoftco.instore.ordering.core.database.model

data class PosNetworkConfigEmbedded(
    val posDeviceType: PosDeviceType,
    val posCommunicationProtocol: PosCommunicationProtocol,
    val isoStandard: String?,
    val ipAddress: String?,
    val port: Int?,
) {
    companion object {
        fun fromConnectionString(
            connectionString: String?,
            deviceType: DeviceType,
        ): PosNetworkConfigEmbedded {
            if (connectionString.isNullOrBlank()) {
                val posDeviceType = when (deviceType) {
                    DeviceType.ANDROID_SEP_V1 -> PosDeviceType.SAMAN_SMART_POS
                    DeviceType.ANDROID_BEH_PARDAKHT_MELLAT_V1 -> PosDeviceType.BEH_PARDAKHT_MELLAT_SMART_POS
                    else -> PosDeviceType.UNKNOWN
                }
                return PosNetworkConfigEmbedded(
                    posDeviceType = posDeviceType,
                    posCommunicationProtocol = PosCommunicationProtocol.UNKNOWN,
                    isoStandard = null,
                    ipAddress = null,
                    port = null,
                )
            }

            // پارس کردن رشته کلید-مقدار (Key-Value)
            val map = connectionString.split(";")
                .mapNotNull { pair ->
                    val parts = pair.split("=")
                    if (parts.size == 2) {
                        parts[0].trim().lowercase() to parts[1].trim()
                    } else {
                        null
                    }
                }
                .toMap()

            return PosNetworkConfigEmbedded(
                posDeviceType = PosDeviceType.fromString(map["device"]),
                posCommunicationProtocol = PosCommunicationProtocol.fromString(map["connection-type"]),
                isoStandard = map["standard"],
                ipAddress = map["ip"],
                port = map["port"]?.toIntOrNull(),
            )
        }
    }
}
