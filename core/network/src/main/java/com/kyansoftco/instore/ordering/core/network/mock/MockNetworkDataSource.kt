package com.kyansoftco.instore.ordering.core.network.mock

import android.content.Context
import com.kyansoftco.instore.ordering.core.network.MockMenuNetworkDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class MockNetworkDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
) : MockMenuNetworkDataSource
