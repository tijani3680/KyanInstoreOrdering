package com.tijani.architecture.core.database.di

import com.tijani.architecture.core.database.util.DatabaseTransactionRunner
import com.tijani.architecture.core.database.util.DatabaseTransactionRunnerImpl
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
