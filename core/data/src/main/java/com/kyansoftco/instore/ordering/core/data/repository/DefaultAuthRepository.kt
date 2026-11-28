package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.domain.api.AuthRepository
import com.kyansoftco.instore.ordering.core.network.AuthNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

internal class DefaultAuthRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val authNetworkDataSource: AuthNetworkDataSource,
) : AuthRepository {
//    override suspend fun login(credentials: LoginCredentials): Result<UserSession> =
//        withContext(ioDispatcher) {
//            authNetworkDataSource.login(credentials.asNetworkDto())
//                .map { it.asExternalModel() }
//                .mapToAppException()
//        }
}
