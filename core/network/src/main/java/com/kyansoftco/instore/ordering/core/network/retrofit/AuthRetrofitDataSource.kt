package com.kyansoftco.instore.ordering.core.network.retrofit

import com.kyansoftco.instore.ordering.core.network.AuthNetworkDataSource
import com.kyansoftco.instore.ordering.core.network.exeption.runNetworkCatching
import com.kyansoftco.instore.ordering.core.network.model.LoginRequestDto
import com.kyansoftco.instore.ordering.core.network.model.LoginResponseDto
import com.kyansoftco.instore.ordering.core.network.retrofit.api.AuthRetrofitApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AuthRetrofitDataSource @Inject constructor(
    private val authRetrofitApi: AuthRetrofitApi,
    private val json: Json,
) : AuthNetworkDataSource {

    override suspend fun isServerReachable(): Boolean =
        runNetworkCatching(json) {
            authRetrofitApi.healthCheck()
        }.isSuccess

    override suspend fun login(
        loginRequestDto: LoginRequestDto,
    ): Result<LoginResponseDto> =
        runNetworkCatching(json) {
            authRetrofitApi.login(request = loginRequestDto)
        }
}
