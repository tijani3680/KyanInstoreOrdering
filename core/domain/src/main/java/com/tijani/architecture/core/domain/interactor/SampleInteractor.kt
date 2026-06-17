package com.tijani.architecture.core.domain.interactor

import com.tijani.architecture.core.domain.api.IpInfoRepository
import com.tijani.architecture.core.model.IpInfo
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class SampleInteractor @Inject constructor(
    private val ipInfoRepository: IpInfoRepository,
) {

    suspend operator fun invoke(): IpInfo = coroutineScope {
        ipInfoRepository.getIpInfo()
    }
}
