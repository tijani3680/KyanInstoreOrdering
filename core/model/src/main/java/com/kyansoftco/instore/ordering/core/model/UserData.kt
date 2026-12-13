package com.kyansoftco.instore.ordering.core.model

data class UserData(
    val serverBaseUrl: String?,
    val accessToken: String?,
    val deviceSession: String?,
    val taxCalculationMethod: TaxCalculationMethod,
)
