package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kyansoftco.instore.ordering.core.database.model.DeviceType

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val operatorId: Int,
    val workerId: Long,
    val workerFullName: String,
    val username: String,
    val displayName: String,
    val deviceId: String,
    val deviceName: String,
    val deviceType: DeviceType,
    val retailStoreId: Int,
    val workstationId: Int,
    val targetRetailStoreId: Int,
    val targetRetailStoreName: String,
)
