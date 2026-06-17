package com.tijani.architecture.core.network.retrofit

import com.tijani.architecture.core.network.model.NetworkIpInfo
import retrofit2.http.GET

internal interface RetrofitNetworkApi {
    @GET("json/")
    suspend fun getPublicIp(): NetworkIpInfo
}
