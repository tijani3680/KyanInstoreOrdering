package com.tijani.architecture.core.network.retrofit

import com.tijani.architecture.core.network.NetworkDataSource
import com.tijani.architecture.core.network.model.NetworkIpInfo
import com.tijani.architecture.core.network.model.NetworkIpInfoRequest
import com.tijani.architecture.core.network.util.runNetworkCatching
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RetrofitNetworkDataSource @Inject constructor(
    private val retrofitNetworkApi: RetrofitNetworkApi,
    private val json: Json,
) : NetworkDataSource {
    override suspend fun getIpInfo(): Result<NetworkIpInfo> = runNetworkCatching(json) {
        retrofitNetworkApi.getPublicIp()
    }

    override suspend fun sendIpTest(networkIpInfoRequest: NetworkIpInfoRequest): Result<Unit> =
        runNetworkCatching(json) {
            // /// Just for test mappers
        }
}
