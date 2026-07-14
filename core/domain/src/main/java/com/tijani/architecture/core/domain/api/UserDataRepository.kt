package com.tijani.architecture.core.domain.api

import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.UserData
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    fun getUserData(): Flow<UserData>
    suspend fun setIpInfo(ipInfo: IpInfo)
    suspend fun setBoolean(bool: Boolean)
}
