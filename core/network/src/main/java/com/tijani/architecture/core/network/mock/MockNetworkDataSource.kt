package com.tijani.architecture.core.network.mock

import android.content.Context
import com.tijani.architecture.core.network.MockMenuNetworkDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class MockNetworkDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
) : MockMenuNetworkDataSource
