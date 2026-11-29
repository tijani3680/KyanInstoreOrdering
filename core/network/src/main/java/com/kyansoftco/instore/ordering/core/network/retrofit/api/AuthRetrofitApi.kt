package com.kyansoftco.instore.ordering.core.network.retrofit.api

import com.kyansoftco.instore.ordering.core.network.model.LoginRequestDto
import com.kyansoftco.instore.ordering.core.network.model.LoginResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

internal interface AuthRetrofitApi {
    @GET("/api/rmc/test-connection/execute")
    suspend fun healthCheck()

    @POST("/api/auth/authentication/device")
    suspend fun login(
        @Header("Accept-Language") acceptedLanguage: String = "fa-IR",
        @Body request: LoginRequestDto,
    ): LoginResponseDto
}
