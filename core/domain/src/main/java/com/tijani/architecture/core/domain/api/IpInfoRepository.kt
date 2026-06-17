package com.tijani.architecture.core.domain.api

import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.IpInfoRequest

interface IpInfoRepository {
    suspend fun getIpInfo(): IpInfo
    suspend fun sendIpTest(ipInfoRequest: IpInfoRequest)
    suspend fun insertIpInfo(ipInfo: IpInfo)
}
