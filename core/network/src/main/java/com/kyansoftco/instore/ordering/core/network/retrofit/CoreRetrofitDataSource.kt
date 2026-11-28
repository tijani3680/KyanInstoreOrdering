package com.kyansoftco.instore.ordering.core.network.retrofit

import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.retrofit.api.CoreRetrofitApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CoreRetrofitDataSource @Inject constructor(
    private val coreRetrofitApi: CoreRetrofitApi,
    private val json: Json,
) : CoreNetworkDataSource
