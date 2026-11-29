package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.data.mapper.asNetworkDto
import com.kyansoftco.instore.ordering.core.domain.api.AuthRepository
import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.network.AuthNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class DefaultAuthRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val authNetworkDataSource: AuthNetworkDataSource,
) : AuthRepository {
    override suspend fun login(credentials: LoginCredentials): Result<UserSession> =
        withContext(ioDispatcher) {
            authNetworkDataSource.login(credentials.asNetworkDto())
                .map { it.asExternalModel() }
                .mapToAppException()
        }
}
