package com.tijani.architecture.core.navigationmodel

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val name: String,
    val age: Int,
)
