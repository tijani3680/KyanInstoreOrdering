package com.kyansoftco.instore.ordering.core.database.di

import com.kyansoftco.instore.ordering.core.database.util.DatabaseTransactionRunner
import com.kyansoftco.instore.ordering.core.database.util.DatabaseTransactionRunnerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DatabaseTransactionModule {
    @Binds
    abstract fun bindDatabaseTransactionRunner(
        impl: DatabaseTransactionRunnerImpl,
    ): DatabaseTransactionRunner
}
