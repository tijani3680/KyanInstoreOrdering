package com.tijani.architecture.core.data.di

import com.tijani.architecture.core.data.provider.DataStoreCredentialsProvider
import com.tijani.architecture.core.data.provider.NetworkConnectivityObserver
import com.tijani.architecture.core.data.repository.DefaultAuthRepository
import com.tijani.architecture.core.data.repository.DefaultUserDataRepository
import com.tijani.architecture.core.data.util.AndroidAppLogger
import com.tijani.architecture.core.domain.api.AppLogger
import com.tijani.architecture.core.domain.api.AuthRepository
import com.tijani.architecture.core.domain.api.OnlineStatusProvider
import com.tijani.architecture.core.domain.api.UserDataRepository
import com.tijani.architecture.core.network.NetworkCredentialsProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindNetworkCredentialsProvider(impl: DataStoreCredentialsProvider): NetworkCredentialsProvider

    @Binds
    @Singleton
    abstract fun bindAppLogger(impl: AndroidAppLogger): AppLogger

    @Binds
    abstract fun bindAuthRepository(impl: DefaultAuthRepository): AuthRepository

    @Binds
    abstract fun bindUserDataRepository(impl: DefaultUserDataRepository): UserDataRepository

    @Binds
    abstract fun bindOnlineStatusProvider(impl: NetworkConnectivityObserver): OnlineStatusProvider
}
