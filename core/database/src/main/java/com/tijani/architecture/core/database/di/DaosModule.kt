package com.tijani.architecture.core.database.di

import com.tijani.architecture.core.database.SampleDatabase
import com.tijani.architecture.core.database.dao.IpInfoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule {
    @Provides
    fun providesIpInfoDao(database: SampleDatabase): IpInfoDao = database.ipInfoDao()
}
