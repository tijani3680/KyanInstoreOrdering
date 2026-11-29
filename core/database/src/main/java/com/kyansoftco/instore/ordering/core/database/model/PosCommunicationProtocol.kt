package com.kyansoftco.instore.ordering.core.database.model

enum class PosCommunicationProtocol(val value: Int) {
    UNKNOWN(0),
    TCP_IP(1), // ارتباط از طریق TCP/IP
    ;

    companion object {
        fun fromValue(value: Int?): PosCommunicationProtocol =
            entries.firstOrNull { it.value == value } ?: UNKNOWN

        fun fromString(value: String?): PosCommunicationProtocol {
            if (value.isNullOrBlank()) return UNKNOWN

            // ۱. بررسی اگر عدد باشد (مانند "1")
            val numericValue = value.toIntOrNull()
            if (numericValue != null) {
                return fromValue(numericValue)
            }

            // ۲. بررسی حالت متنی (مانند "lan-tcp")
            return when (value.trim().lowercase()) {
                "lan-tcp" -> TCP_IP
                else -> UNKNOWN
            }
        }
    }
}
