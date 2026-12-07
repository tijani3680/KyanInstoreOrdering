package com.kyansoftco.instore.ordering.core.database.di

import com.kyansoftco.instore.ordering.core.database.AppDatabase
import com.kyansoftco.instore.ordering.core.database.dao.CartDao
import com.kyansoftco.instore.ordering.core.database.dao.CrashLogDao
import com.kyansoftco.instore.ordering.core.database.dao.DeviceDao
import com.kyansoftco.instore.ordering.core.database.dao.NetworkLogDao
import com.kyansoftco.instore.ordering.core.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule {
    @Provides
    fun providesNetworkLogDao(database: AppDatabase): NetworkLogDao = database.networkLogDao()

    @Provides
    fun providesCrashLogDao(database: AppDatabase): CrashLogDao = database.crashLogDao()

    @Provides
    fun providesUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    fun providesDeviceDao(database: AppDatabase): DeviceDao = database.deviceDao()

    @Provides
    fun providesCartDao(database: AppDatabase): CartDao = database.cartDao()
}
