package com.kyansoftco.instore.ordering.core.model

enum class CustomOrderStepType(val value: Int) {
    NONE(0),
    CANCELED(1),
    BOOKED(2), // / ثبت شده
    CONFIRMED(3),
    ALLOCATED(4),
    PACKED(5),
    READY_TO_FULFILL(6),
    FULFILLED(7), // / تکمیل شده
    SHIPPED(8),
    PAYING(9), // / در حال پرداخت
    ;

    companion object {
        fun fromValue(value: Int?): CustomOrderStepType =
            entries.firstOrNull { it.value == value } ?: NONE
    }
}
