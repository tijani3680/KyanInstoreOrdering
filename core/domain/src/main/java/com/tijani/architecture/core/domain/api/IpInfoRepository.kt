package com.tijani.architecture.core.domain.api

import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.IpInfoRequest

interface IpInfoRepository {
    suspend fun getIpInfo(): Result<IpInfo>
    suspend fun sendIpTest(ipInfoRequest: IpInfoRequest): Result<Unit>
    suspend fun insertIpInfo(ipInfo: IpInfo)
}
