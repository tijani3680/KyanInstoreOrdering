package com.kyansoftco.instore.ordering.core.network

import kotlinx.coroutines.flow.Flow

/**
 * Contract for providing network-related credentials and server configurations.
 */
interface NetworkCredentialsProvider {
    val serverBaseUrl: Flow<String?>
    val accessToken: Flow<String?>
}
