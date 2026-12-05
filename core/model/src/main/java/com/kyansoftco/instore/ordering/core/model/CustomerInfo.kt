package com.kyansoftco.instore.ordering.core.model

data class CustomerInfo(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val nationalId: String,
) {
    val fullName: String
        get() = firstName.plus(" $lastName")
}
