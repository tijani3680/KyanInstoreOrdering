package com.kyansoftco.instore.ordering.core.model

data class CustomerInfo(
    val customerId: Long? = null,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val nationalId: String,
    /** Set for customers created in the app; `null` for customers loaded from search or storage. */
    val gender: Gender? = null,
) {
    val fullName: String
        get() = firstName.plus(" $lastName")
}
