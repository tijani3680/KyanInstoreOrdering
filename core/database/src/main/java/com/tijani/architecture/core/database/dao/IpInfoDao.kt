package com.tijani.architecture.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.tijani.architecture.core.database.model.IpInfoEntity

@Dao
interface IpInfoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIpInfo(ipInfoEntity: IpInfoEntity)
}
