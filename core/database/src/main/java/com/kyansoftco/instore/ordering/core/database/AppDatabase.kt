package com.kyansoftco.instore.ordering.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kyansoftco.instore.ordering.core.database.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,

    ],
    version = 1,

    exportSchema = true,
)
// @TypeConverters(
//    RoomConverters::class,
// )
internal abstract class AppDatabase : RoomDatabase() {

    companion object {
        const val DB_NAME = "sample-database"
    }
}
