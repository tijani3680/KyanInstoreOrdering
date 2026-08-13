package com.tijani.architecture.core.model

import kotlinx.serialization.Serializable

@Serializable
data class IpInfoArgs(
    val country: String? = null,
    val query: String? = null,
)
