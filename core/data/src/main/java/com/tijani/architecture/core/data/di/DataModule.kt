package com.tijani.architecture.core.data.di

import com.tijani.architecture.core.data.impl.AndroidOnlineStatusProviderImpl
import com.tijani.architecture.core.data.impl.IpInfoRepositoryImpl
import com.tijani.architecture.core.data.impl.UserDataRepositoryImpl
import com.tijani.architecture.core.domain.api.IpInfoRepository
import com.tijani.architecture.core.domain.api.OnlineStatusProvider
import com.tijani.architecture.core.domain.api.UserDataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    internal abstract fun bindsIpInfoRepository(ipInfoRepositoryImpl: IpInfoRepositoryImpl): IpInfoRepository

    @Binds
    internal abstract fun bindsUserDataRepository(userDataRepositoryImpl: UserDataRepositoryImpl): UserDataRepository

    @Binds
    internal abstract fun bindsOnlineStatusProvider(androidOnlineStatusProviderImpl: AndroidOnlineStatusProviderImpl): OnlineStatusProvider
}
