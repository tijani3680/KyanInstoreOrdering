package com.kyansoftco.instore.ordering.core.database.model

enum class HardwareLocationType(val value: Int) {
    UNKNOWN(0),
    EMBEDDED(1),
    EXTERNAL(2),
    ;

    companion object {
        fun fromValue(value: Int?): HardwareLocationType =
            entries.firstOrNull { it.value == value } ?: UNKNOWN
    }
}
