package com.kyansoftco.instore.ordering.feature.onboard.impl.navigation

import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object OnboardNavigationModule {

    @Provides
    @IntoSet
    fun provideOnboardEntryInstaller(): EntryInstaller = EntryInstaller { scope, navigator ->
        scope.onboardEntry(navigator)
    }
}
