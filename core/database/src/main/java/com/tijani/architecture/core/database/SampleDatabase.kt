package com.tijani.architecture.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tijani.architecture.core.database.dao.IpInfoDao
import com.tijani.architecture.core.database.model.IpInfoEntity

@Database(
    entities = [
        IpInfoEntity::class,
    ],
    version = 1,

    exportSchema = true,
)
// @TypeConverters(
//    RoomConverters::class,
// )
internal abstract class SampleDatabase : RoomDatabase() {

    companion object {
        const val DB_NAME = "sample-database"
    }

    abstract fun ipInfoDao(): IpInfoDao
}
