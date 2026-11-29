package com.kyansoftco.instore.ordering.core.model

data class LoginCredentials(
    val username: String,
    val password: String,
    val deviceName: String,
    val deviceId: String,
    val deviceSession: String?,
    val localDateTime: String,
)
