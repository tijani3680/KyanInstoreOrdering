package com.tijani.architecture.core.network.di

import com.tijani.architecture.core.network.NetworkDataSource
import com.tijani.architecture.core.network.retrofit.RetrofitNetworkDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkDataSourceModule {

    @Binds
    abstract fun bindNetworkDataSource(
        retrofitNetworkDataSource: RetrofitNetworkDataSource,
    ): NetworkDataSource
}
