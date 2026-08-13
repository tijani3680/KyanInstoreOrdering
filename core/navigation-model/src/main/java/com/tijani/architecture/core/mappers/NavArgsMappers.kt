package com.tijani.architecture.core.mappers

import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.IpInfoArgs

fun IpInfo.asNavArgs(): IpInfoArgs = IpInfoArgs(
    country = country,
    query = query,
)
