package com.kyansoftco.instore.ordering.core.model

enum class TaxCalculationMethod(val value: Int) {
    INCLUSIVE(0),
    EXCLUSIVE(1),
    ;

    companion object {
        fun fromValue(value: Int): TaxCalculationMethod? {
            return entries.firstOrNull { it.value == value }
        }
    }
}
