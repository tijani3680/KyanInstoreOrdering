package com.tijani.architecture.core.domain.interactor

import com.tijani.architecture.core.domain.api.IpInfoRepository
import com.tijani.architecture.core.model.IpInfo
import javax.inject.Inject

class SampleInteractor @Inject constructor(
    private val ipInfoRepository: IpInfoRepository,
) {

    suspend operator fun invoke(): Result<IpInfo> {
        return ipInfoRepository.getIpInfo().onSuccess { ipInfo ->
            ipInfoRepository.insertIpInfo(ipInfo)
        }
    }
}
