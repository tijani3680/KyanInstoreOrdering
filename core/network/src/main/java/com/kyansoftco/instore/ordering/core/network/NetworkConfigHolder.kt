package com.kyansoftco.instore.ordering.core.network

import com.kyansoftco.instore.ordering.core.common.network.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thread-safe, in-memory cache for the server base URL and authorization token.
 * Updated reactive-style from [NetworkCredentialsProvider].
 */

@Singleton
internal class NetworkConfigHolder @Inject constructor(
    credentialsProvider: NetworkCredentialsProvider,
    @ApplicationScope applicationScope: CoroutineScope,
) {

    @Volatile
    var baseUrl: String? = null
        private set

    @Volatile
    var accessToken: String? = null
        private set

    init {
        combine(
            credentialsProvider.serverBaseUrl,
            credentialsProvider.accessToken,
        ) { url, token ->
            baseUrl = url
            accessToken = token
        }.launchIn(applicationScope)
    }
}
