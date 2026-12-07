package com.kyansoftco.instore.ordering.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kyansoftco.instore.ordering.core.database.dao.CartDao
import com.kyansoftco.instore.ordering.core.database.dao.CrashLogDao
import com.kyansoftco.instore.ordering.core.database.dao.DeviceDao
import com.kyansoftco.instore.ordering.core.database.dao.NetworkLogDao
import com.kyansoftco.instore.ordering.core.database.dao.UserDao
import com.kyansoftco.instore.ordering.core.database.entity.CartItemEntity
import com.kyansoftco.instore.ordering.core.database.entity.CrashLogEntity
import com.kyansoftco.instore.ordering.core.database.entity.DeviceConnectionEntity
import com.kyansoftco.instore.ordering.core.database.entity.DeviceEntity
import com.kyansoftco.instore.ordering.core.database.entity.NetworkLogEntity
import com.kyansoftco.instore.ordering.core.database.entity.UserProfileEntity
import com.kyansoftco.instore.ordering.core.database.util.RoomConverters

@Database(
    entities = [
        NetworkLogEntity::class,
        CrashLogEntity::class,
        UserProfileEntity::class,
        DeviceEntity::class,
        DeviceConnectionEntity::class,
        CartItemEntity::class,
    ],
    version = 1,

    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
internal abstract class AppDatabase : RoomDatabase() {

    companion object {
        const val DB_NAME = "instore_ordering.db"
    }

    abstract fun networkLogDao(): NetworkLogDao
    abstract fun crashLogDao(): CrashLogDao
    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao

    abstract fun cartDao(): CartDao
}
