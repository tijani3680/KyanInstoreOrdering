package com.tijani.architecture.core.database.di

import android.content.Context
import androidx.room.Room
import com.tijani.architecture.core.database.SampleDatabase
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
    ): SampleDatabase {
        // 1. Build the database instance
        val database = Room.databaseBuilder(
            context,
            SampleDatabase::class.java,
            SampleDatabase.DB_NAME,
        ).build()

        // 2. Attach Pluto watcher to the database instance (Only triggers in debug build natively)
        com.pluto.plugins.rooms.db.PlutoRoomsDBWatcher.watch(
            SampleDatabase.DB_NAME,
            SampleDatabase::class.java,
        )

        // 3. Return the watched instance
        return database
    }
}
