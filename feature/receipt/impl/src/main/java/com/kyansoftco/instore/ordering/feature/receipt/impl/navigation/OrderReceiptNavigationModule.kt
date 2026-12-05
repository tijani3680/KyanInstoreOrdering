package com.kyansoftco.instore.ordering.feature.receipt.impl.navigation

import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object OrderReceiptNavigationModule {

    @Provides
    @IntoSet
    fun provideOrderReceiptEntryInstaller(): EntryInstaller = EntryInstaller { scope, navigator ->
        scope.orderReceiptEntry(navigator)
    }
}
