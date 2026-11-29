package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.UserData
import com.kyansoftco.instore.ordering.core.model.UserSession
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    val isSessionExpired: Flow<Unit>
    fun getUserData(): Flow<UserData>

    suspend fun saveTokens(accessToken: String, deviceSession: String?)
    suspend fun clearAccessToken()
    suspend fun clearDeviceSession()

    suspend fun saveUserProfile(userSession: UserSession)
    suspend fun clearUserProfile()
    suspend fun saveServerBaseUrl(url: String)

    fun getUserProfile(): Flow<UserSession?>
}
