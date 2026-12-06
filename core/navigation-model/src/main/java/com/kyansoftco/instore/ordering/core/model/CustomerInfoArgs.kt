package com.kyansoftco.instore.ordering.core.model

import kotlinx.serialization.Serializable

@Serializable
data class CustomerInfoArgs(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val nationalId: String,
) {
    val fullName: String
        get() = firstName.plus(" $lastName")
}
