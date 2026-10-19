package com.tijani.architecture.core.network.retrofit

import com.tijani.architecture.core.network.CoreNetworkDataSource
import com.tijani.architecture.core.network.retrofit.api.CoreRetrofitApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CoreRetrofitDataSource @Inject constructor(
    private val coreRetrofitApi: CoreRetrofitApi,
    private val json: Json,
) : CoreNetworkDataSource
