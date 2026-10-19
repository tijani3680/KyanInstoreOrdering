package com.tijani.architecture.core.domain.api

import com.tijani.architecture.core.model.UserData
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    val isSessionExpired: Flow<Unit>
    fun getUserData(): Flow<UserData>

    suspend fun saveTokens(accessToken: String, deviceSession: String?)
    suspend fun clearAccessToken()
    suspend fun clearDeviceSession()

    suspend fun saveServerBaseUrl(url: String)
}
