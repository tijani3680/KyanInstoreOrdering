package com.kyansoftco.instore.ordering.core.hardware.scanner.di

import com.kyansoftco.instore.ordering.core.hardware.scanner.ScannerHardwareApi
import com.kyansoftco.instore.ordering.core.hardware.scanner.ScannerHardwareApiImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ScannerBindsModule {

    @Binds
    @Singleton
    abstract fun bindScannerHardwareApi(impl: ScannerHardwareApiImpl): ScannerHardwareApi
}
