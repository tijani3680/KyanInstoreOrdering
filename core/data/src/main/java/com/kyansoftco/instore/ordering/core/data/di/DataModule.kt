package com.kyansoftco.instore.ordering.core.data.di

import com.kyansoftco.instore.ordering.core.data.provider.DataStoreCredentialsProvider
import com.kyansoftco.instore.ordering.core.data.provider.DefaultAppCrashProvider
import com.kyansoftco.instore.ordering.core.data.provider.HardwareScannerProvider
import com.kyansoftco.instore.ordering.core.data.provider.LogCallbackProvider
import com.kyansoftco.instore.ordering.core.data.provider.NetworkConnectivityObserver
import com.kyansoftco.instore.ordering.core.data.repository.DefaultAuthRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultCustomerRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultInspectorRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultOrderCartRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultProductRepository
import com.kyansoftco.instore.ordering.core.data.repository.DefaultUserDataRepository
import com.kyansoftco.instore.ordering.core.data.repository.OfflineFirstDeviceConfigRepository
import com.kyansoftco.instore.ordering.core.data.util.AndroidAppLogger
import com.kyansoftco.instore.ordering.core.domain.api.AppCrashProvider
import com.kyansoftco.instore.ordering.core.domain.api.AppLogger
import com.kyansoftco.instore.ordering.core.domain.api.AuthRepository
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.domain.api.CustomerRepository
import com.kyansoftco.instore.ordering.core.domain.api.DeviceConfigRepository
import com.kyansoftco.instore.ordering.core.domain.api.InspectorRepository
import com.kyansoftco.instore.ordering.core.domain.api.OnlineStatusProvider
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.ProductRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.network.NetworkCredentialsProvider
import com.kyansoftco.instore.ordering.core.network.NetworkLogCallbackProvider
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
    abstract fun bindNetworkLogCallbackProvider(impl: LogCallbackProvider): NetworkLogCallbackProvider

    @Binds
    @Singleton
    abstract fun bindAppCrashProvider(impl: DefaultAppCrashProvider): AppCrashProvider

    @Binds
    abstract fun bindDeviceConfigRepository(impl: OfflineFirstDeviceConfigRepository): DeviceConfigRepository

    @Binds
    @Singleton
    abstract fun bindAppLogger(impl: AndroidAppLogger): AppLogger

    @Binds
    abstract fun bindInspectorRepository(impl: DefaultInspectorRepository): InspectorRepository

    @Binds
    abstract fun bindAuthRepository(impl: DefaultAuthRepository): AuthRepository

    @Binds
    abstract fun bindProductRepository(impl: DefaultProductRepository): ProductRepository

    @Binds
    abstract fun bindOrderRepository(impl: DefaultOrderCartRepository): OrderCartRepository

    @Binds
    abstract fun bindCustomerRepository(impl: DefaultCustomerRepository): CustomerRepository

    @Binds
    abstract fun bindUserDataRepository(impl: DefaultUserDataRepository): UserDataRepository

    @Binds
    abstract fun bindOnlineStatusProvider(impl: NetworkConnectivityObserver): OnlineStatusProvider

    @Binds
    abstract fun bindHardwareScannerProvider(impl: HardwareScannerProvider): BarcodeScannerProvider
}
