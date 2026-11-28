package com.kyansoftco.instore.ordering.core.network.interceptor

import com.kyansoftco.instore.ordering.core.network.TokenExpiryNotifier
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response
import javax.inject.Inject

internal class TokenExpiryInterceptor @Inject constructor(
    private val tokenExpiryNotifier: TokenExpiryNotifier,
) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == HTTP_UNAUTHORIZED) {
            tokenExpiryNotifier.notifyExpired()
        }
        return response
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
    }
}
