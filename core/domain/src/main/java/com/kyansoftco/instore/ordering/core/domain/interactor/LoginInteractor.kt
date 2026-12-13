package com.kyansoftco.instore.ordering.core.domain.interactor

import com.kyansoftco.instore.ordering.core.domain.api.AuthRepository
import com.kyansoftco.instore.ordering.core.domain.api.DeviceConfigRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.UserSession
import javax.inject.Inject

class LoginInteractor @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataRepository: UserDataRepository,
    private val deviceConfigRepository: DeviceConfigRepository,
) {
    suspend operator fun invoke(credentials: LoginCredentials): Result<UserSession> {
        return authRepository.login(credentials).onSuccess { userSession ->
            userDataRepository.clearUserProfile()

            userDataRepository.saveTokens(
                accessToken = userSession.accessToken,
                deviceSession = userSession.deviceSession,
            )
            userDataRepository.saveUserProfile(userSession)
            deviceConfigRepository.syncDeviceConfig()
                .getOrThrow()

            deviceConfigRepository.syncProfileConfig().getOrThrow()
        }
    }
}
