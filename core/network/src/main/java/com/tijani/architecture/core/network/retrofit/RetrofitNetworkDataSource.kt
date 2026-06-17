package com.tijani.architecture.core.network.retrofit

import com.tijani.architecture.core.network.NetworkDataSource
import com.tijani.architecture.core.network.mapper.asBaseException
import com.tijani.architecture.core.network.model.NetworkIpInfo
import com.tijani.architecture.core.network.model.NetworkIpInfoRequest
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RetrofitNetworkDataSource @Inject constructor(
    private val retrofitNetworkApi: RetrofitNetworkApi,
    private val json: Json,
) : NetworkDataSource {
    override suspend fun getIpInfo(): NetworkIpInfo {
        return try {
            retrofitNetworkApi.getPublicIp()
        } catch (throwable: Throwable) {
            throw throwable.asBaseException(json)
        }
    }

    override suspend fun sendIpTest(networkIpInfoRequest: NetworkIpInfoRequest) {
        // /// Just for test mappers
    }
}
