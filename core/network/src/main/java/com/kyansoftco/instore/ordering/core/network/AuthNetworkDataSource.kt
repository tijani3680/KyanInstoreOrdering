package com.kyansoftco.instore.ordering.core.network

import com.kyansoftco.instore.ordering.core.network.model.LoginRequestDto
import com.kyansoftco.instore.ordering.core.network.model.LoginResponseDto

/**
 * Data source contract for authentication-related network operations.
 */

interface AuthNetworkDataSource {

    suspend fun isServerReachable(): Boolean
    suspend fun login(loginRequestDto: LoginRequestDto): Result<LoginResponseDto>
}
