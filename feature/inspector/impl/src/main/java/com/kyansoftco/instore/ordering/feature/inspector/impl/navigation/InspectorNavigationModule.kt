package com.kyansoftco.instore.ordering.feature.inspector.impl.navigation

import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object InspectorNavigationModule {

    @Provides
    @IntoSet
    fun provideInspectorEntryInstaller(): EntryInstaller = EntryInstaller { scope, navigator ->
        scope.inspectorEntry(navigator)
    }
}
