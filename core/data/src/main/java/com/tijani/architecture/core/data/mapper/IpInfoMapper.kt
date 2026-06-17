package com.tijani.architecture.core.data.mapper

import com.tijani.architecture.core.database.model.IpInfoEntity
import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.IpInfoRequest
import com.tijani.architecture.core.network.model.NetworkIpInfo
import com.tijani.architecture.core.network.model.NetworkIpInfoRequest

internal fun NetworkIpInfo.asExternalModel() = IpInfo(
    country = country,
    query = query,
)

internal fun IpInfoRequest.asNetworkModel() = NetworkIpInfoRequest(
    ip = ip,
)

internal fun IpInfo.asEntity() = IpInfoEntity(
    country = country,
    query = query,
)
