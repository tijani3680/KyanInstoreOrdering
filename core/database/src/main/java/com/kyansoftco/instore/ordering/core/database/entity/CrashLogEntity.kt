package com.kyansoftco.instore.ordering.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crash_logs",
    indices = [Index(value = ["timestamp"])],
)
data class CrashLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val exceptionName: String,
    val exceptionMessage: String,
    val stackTrace: String,
    val timestamp: Long,
)
