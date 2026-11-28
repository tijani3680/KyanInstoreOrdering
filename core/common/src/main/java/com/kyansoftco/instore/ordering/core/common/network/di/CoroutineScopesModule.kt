
package com.kyansoftco.instore.ordering.core.common.network.di

import com.kyansoftco.instore.ordering.core.common.network.ApplicationScope
import com.kyansoftco.instore.ordering.core.common.network.DefaultDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object CoroutineScopesModule {

    /**
     * Provides an application-wide [CoroutineScope] that outlives any specific
     * Lifecycle or ViewModel.
     *
     * **Use Case:**
     * Use this scope for long-running, asynchronous background tasks that must
     * continue executing as long as the application is alive (e.g., triggering
     * critical syncs, logging events, or managing global state transitions).
     *
     * **Why not ViewModelScope?**
     * Unlike `viewModelScope`, which gets cancelled as soon as the user leaves
     * the screen, this scope is tied directly to the application's lifecycle.
     */
    @Provides
    @Singleton
    @ApplicationScope
    fun providesCoroutineScope(
        @DefaultDispatcher dispatcher: CoroutineDispatcher,
    ): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
}
