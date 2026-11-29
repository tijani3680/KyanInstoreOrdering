package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "network_logs")
data class NetworkLogEntity(
    @PrimaryKey
    val routePath: String,
    val url: String,
    val method: String,
    val requestBody: String?,
    val responseBody: String,
    val statusCode: Int,
    val timestamp: Long,
)
