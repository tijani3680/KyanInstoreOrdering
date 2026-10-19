package com.tijani.architecture.core.network.di

import com.tijani.architecture.core.network.AuthNetworkDataSource
import com.tijani.architecture.core.network.CoreNetworkDataSource
import com.tijani.architecture.core.network.MockMenuNetworkDataSource
import com.tijani.architecture.core.network.mock.MockNetworkDataSource
import com.tijani.architecture.core.network.retrofit.AuthRetrofitDataSource
import com.tijani.architecture.core.network.retrofit.CoreRetrofitDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class FlavoredNetworkDataSourceModule {

    /**
     * Binds the authentication network data source implementation.
     */
    @Binds
    abstract fun bindAuthNetworkDataSource(
        impl: AuthRetrofitDataSource,
    ): AuthNetworkDataSource

    /**
     * Binds the main application network data source implementation.
     */
    @Binds
    abstract fun bindCoreNetworkDataSource(
        impl: CoreRetrofitDataSource,
    ): CoreNetworkDataSource

    /**
     * Binds the mock menu data source implementation for testing / demo purposes.
     */
    @Binds
    abstract fun bindMockMenuNetworkDataSource(
        impl: MockNetworkDataSource,
    ): MockMenuNetworkDataSource
}
