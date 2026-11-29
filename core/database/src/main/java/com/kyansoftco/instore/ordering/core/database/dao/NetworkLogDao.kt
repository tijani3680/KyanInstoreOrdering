package com.kyansoftco.instore.ordering.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kyansoftco.instore.ordering.core.database.entity.NetworkLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NetworkLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: NetworkLogEntity)

    @Query("SELECT * FROM network_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<NetworkLogEntity>>

    @Query("SELECT * FROM network_logs WHERE routePath = :path")
    suspend fun getLogByPath(path: String): NetworkLogEntity?

    @Query("DELETE FROM network_logs")
    suspend fun clearAllLogs()
}
