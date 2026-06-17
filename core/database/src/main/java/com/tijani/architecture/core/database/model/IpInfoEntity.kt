package com.tijani.architecture.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ip_info")
data class IpInfoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long? = null,

    @ColumnInfo(name = "country")
    val country: String?,

    @ColumnInfo(name = "query")
    val query: String?,
)
