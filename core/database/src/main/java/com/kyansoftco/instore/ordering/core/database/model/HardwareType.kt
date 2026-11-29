package com.kyansoftco.instore.ordering.core.database.model

enum class HardwareType(val value: Int) {
    UNKNOWN(0),
    PAYMENT(1),
    PRINTER(2),
    ;

    companion object {
        fun fromValue(value: Int): HardwareType =
            entries.firstOrNull { it.value == value } ?: UNKNOWN
    }
}
