package com.kyansoftco.instore.ordering.core.database.di

import android.content.Context
import androidx.room.Room
import com.kyansoftco.instore.ordering.core.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesSampleDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        // 1. Build the database instance
        val database = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DB_NAME,
        ).build()

        // 2. Attach Pluto watcher to the database instance (Only triggers in debug build natively)
        com.pluto.plugins.rooms.db.PlutoRoomsDBWatcher.watch(
            AppDatabase.DB_NAME,
            AppDatabase::class.java,
        )

        // 3. Return the watched instance
        return database
    }
}
