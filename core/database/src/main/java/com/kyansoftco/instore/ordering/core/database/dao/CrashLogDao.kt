package com.kyansoftco.instore.ordering.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kyansoftco.instore.ordering.core.database.entity.CrashLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CrashLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrash(crash: CrashLogEntity)

    // درج سنکرون برای مواقعی که اپلیکیشن در حال کرش کردن و بسته شدن است
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCrashSync(crash: CrashLogEntity)

    @Query("SELECT * FROM crash_logs ORDER BY timestamp DESC")
    fun getAllCrashes(): Flow<List<CrashLogEntity>>

    @Query("DELETE FROM crash_logs WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteCrashesOlderThan(cutoffTimestamp: Long)

    @Query("DELETE FROM crash_logs")
    suspend fun clearAllCrashes()
}
