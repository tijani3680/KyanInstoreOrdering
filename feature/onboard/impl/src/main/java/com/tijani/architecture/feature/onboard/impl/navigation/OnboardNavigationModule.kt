package com.tijani.architecture.feature.onboard.impl.navigation

import com.tijani.architecture.core.navigation.EntryInstaller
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
