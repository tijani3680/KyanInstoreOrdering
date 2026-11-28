package com.kyansoftco.instore.ordering.core.network.interceptor

import com.kyansoftco.instore.ordering.core.network.NetworkConfigHolder
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

internal class DynamicBaseUrlInterceptor @Inject constructor(
    private val networkConfigHolder: NetworkConfigHolder,
) : Interceptor {

    override fun intercept(chain: Chain): Response {
        val originalRequest = chain.request()

        // اگر آدرس درخواست از قبل کامل و واقعی است (درخواست‌های Coil که localhost نیستند)
        // مستقیماً آن را بفرست و دستکاری نکن
        if (originalRequest.url.host != "localhost") {
            return chain.proceed(originalRequest)
        }

        val configuredBaseUrl = networkConfigHolder.baseUrl
            ?: throw ServerNotConfiguredException()

        val newBaseUrl = configuredBaseUrl.toHttpUrlOrNull()
            ?: throw ServerNotConfiguredException(
                "Configured server base URL is not a valid URL: $configuredBaseUrl",
            )

        val newUrl = originalRequest.url.newBuilder()
            .scheme(newBaseUrl.scheme)
            .host(newBaseUrl.host)
            .port(newBaseUrl.port)
            .build()

        return chain.proceed(originalRequest.newBuilder().url(newUrl).build())
    }
}

class ServerNotConfiguredException(
    message: String = "Server base URL has not been configured yet",
) : IOException(message)
