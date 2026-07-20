package com.tijani.architecture.core.data.impl

import com.tijani.architecture.core.common.network.IoDispatcher
import com.tijani.architecture.core.data.mapper.asEntity
import com.tijani.architecture.core.data.mapper.asExternalModel
import com.tijani.architecture.core.data.mapper.asNetworkModel
import com.tijani.architecture.core.database.dao.IpInfoDao
import com.tijani.architecture.core.domain.api.IpInfoRepository
import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.IpInfoRequest
import com.tijani.architecture.core.network.NetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class IpInfoRepositoryImpl @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val networkDataSource: NetworkDataSource,
    private val ipInfoDao: IpInfoDao,
) : IpInfoRepository {
    override suspend fun getIpInfo(): Result<IpInfo> = withContext(ioDispatcher) {
        networkDataSource.getIpInfo().map { it.asExternalModel() }
    }

    override suspend fun sendIpTest(ipInfoRequest: IpInfoRequest) = withContext(ioDispatcher) {
        networkDataSource.sendIpTest(ipInfoRequest.asNetworkModel())
    }

    override suspend fun insertIpInfo(ipInfo: IpInfo) = withContext(ioDispatcher) {
        ipInfoDao.insertIpInfo(ipInfo.asEntity())
    }
}
