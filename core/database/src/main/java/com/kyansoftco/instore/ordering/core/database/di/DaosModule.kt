package com.kyansoftco.instore.ordering.core.database.di

import com.kyansoftco.instore.ordering.core.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule
