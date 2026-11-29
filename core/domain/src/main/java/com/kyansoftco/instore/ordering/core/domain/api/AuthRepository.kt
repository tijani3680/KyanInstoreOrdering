package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.UserSession

interface AuthRepository {
    suspend fun login(credentials: LoginCredentials): Result<UserSession>
}
