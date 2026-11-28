package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.UserData
import com.kyansoftco.instore.ordering.core.network.TokenExpiryNotifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DefaultUserDataRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    tokenExpiryNotifier: TokenExpiryNotifier,
    private val preferencesDataSource: PreferencesDataSource,
) : UserDataRepository {
    override val isSessionExpired: Flow<Unit> = tokenExpiryNotifier.tokenExpired

    override fun getUserData(): Flow<UserData> = preferencesDataSource.userData.flowOn(ioDispatcher)

    override suspend fun saveTokens(accessToken: String, deviceSession: String?) =
        withContext(ioDispatcher) {
            preferencesDataSource.saveTokens(
                accessToken = accessToken,
                deviceSession = deviceSession,
            )
        }

    override suspend fun clearAccessToken() = withContext(ioDispatcher) {
        preferencesDataSource.clearAccessToken()
    }

    override suspend fun clearDeviceSession() = withContext(ioDispatcher) {
        preferencesDataSource.clearDeviceSession()
    }

    override suspend fun saveServerBaseUrl(url: String) = withContext(ioDispatcher) {
        preferencesDataSource.saveServerBaseUrl(url)
    }
}
