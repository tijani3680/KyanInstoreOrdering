package com.kyansoftco.instore.ordering.feature.customer.impl.navigation

import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object CustomerNavigationModule {

    @Provides
    @IntoSet
    fun provideCustomerEntryInstaller(): EntryInstaller = EntryInstaller { scope, navigator ->
        scope.customerEntry(navigator)
    }
}
