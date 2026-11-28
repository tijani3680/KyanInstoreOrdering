package com.kyansoftco.instore.ordering.core.data.di

import com.kyansoftco.instore.ordering.core.data.provider.DataStoreCredentialsProvider
import com.kyansoftco.instore.ordering.core.data.provider.NetworkConnectivityObserver
import com.kyansoftco.instore.ordering.core.data.repository.DefaultAuthRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultUserDataRepository
import com.kyansoftco.instore.ordering.core.data.util.AndroidAppLogger
import com.kyansoftco.instore.ordering.core.domain.api.AppLogger
import com.kyansoftco.instore.ordering.core.domain.api.AuthRepository
import com.kyansoftco.instore.ordering.core.domain.api.OnlineStatusProvider
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.network.NetworkCredentialsProvider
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
