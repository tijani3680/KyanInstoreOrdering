package com.tijani.architecture.core.data.impl

import com.tijani.architecture.core.common.network.IoDispatcher
import com.tijani.architecture.core.datastore.PreferencesDataSource
import com.tijani.architecture.core.domain.api.UserDataRepository
import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.UserData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class UserDataRepositoryImpl @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val preferencesDataSource: PreferencesDataSource,
) : UserDataRepository {

    override fun getUserData(): Flow<UserData> = preferencesDataSource.userData.flowOn(ioDispatcher)

    override suspend fun setIpInfo(ipInfo: IpInfo) = withContext(ioDispatcher) {
        preferencesDataSource.saveIpInfo(ipInfo)
    }

    override suspend fun setBoolean(bool: Boolean) = withContext(ioDispatcher) {
        preferencesDataSource.saveBooleanTest(bool)
    }
}
