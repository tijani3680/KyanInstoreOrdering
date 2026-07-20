package com.tijani.architecture.core.network

import com.tijani.architecture.core.network.model.NetworkIpInfo
import com.tijani.architecture.core.network.model.NetworkIpInfoRequest

interface NetworkDataSource {
    suspend fun getIpInfo(): Result<NetworkIpInfo>
    suspend fun sendIpTest(networkIpInfoRequest: NetworkIpInfoRequest): Result<Unit>
}
