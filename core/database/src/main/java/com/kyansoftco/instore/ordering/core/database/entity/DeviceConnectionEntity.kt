package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kyansoftco.instore.ordering.core.database.model.HardwareLocationType
import com.kyansoftco.instore.ordering.core.database.model.HardwareType
import com.kyansoftco.instore.ordering.core.database.model.PosNetworkConfigEmbedded

@Entity(
    tableName = "device_connections",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["deviceId"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deviceId")],
)
data class DeviceConnectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val deviceId: String,
    val sequence: Int,
    val hardwareType: HardwareType,
    val hardwareLocationType: HardwareLocationType,
    val connectionName: String?,
    val tenderId: Long?,
    val tenderName: String?,
    val virtualWalletId: String?,
    val rawConnectionString: String?,
    @Embedded(prefix = "pos_")
    val posConfig: PosNetworkConfigEmbedded,
)
