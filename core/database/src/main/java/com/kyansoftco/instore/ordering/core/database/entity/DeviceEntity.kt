package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kyansoftco.instore.ordering.core.database.model.DeviceType

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey
    val deviceId: String,
    val retailStoreId: Long,
    val deviceName: String?,
    val deviceType: DeviceType,
    val isActive: Boolean,
    val description: String?,
)
