package com.kyansoftco.instore.ordering.core.model

/** Customer gender. Exactly one is chosen when a customer is created. */
enum class Gender(val value: Int) {
    MALE(0),
    FEMALE(1),
}
