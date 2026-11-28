package com.kyansoftco.instore.ordering.core.network.interceptor

import com.kyansoftco.instore.ordering.core.network.NetworkConfigHolder
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response
import javax.inject.Inject

/** Adds the stored access token as a Bearer header to every request. */
internal class AuthInterceptor @Inject constructor(
    private val networkConfigHolder: NetworkConfigHolder,
) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val token = networkConfigHolder.accessToken
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Content-type", "application/json")
                .addHeader("Accept-Language", "fa-IR")
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}
