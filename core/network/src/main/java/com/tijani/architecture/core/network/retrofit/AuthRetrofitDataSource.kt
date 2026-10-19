package com.tijani.architecture.core.network.retrofit

import com.tijani.architecture.core.network.AuthNetworkDataSource
import com.tijani.architecture.core.network.retrofit.api.AuthRetrofitApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AuthRetrofitDataSource @Inject constructor(
    private val authRetrofitApi: AuthRetrofitApi,
    private val json: Json,
) : AuthNetworkDataSource
