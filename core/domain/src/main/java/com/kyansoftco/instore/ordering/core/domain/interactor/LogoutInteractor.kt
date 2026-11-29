package com.kyansoftco.instore.ordering.core.domain.interactor

import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import javax.inject.Inject

class LogoutInteractor @Inject constructor(
    private val userDataRepository: UserDataRepository,
) {
    suspend operator fun invoke() {
        userDataRepository.clearAccessToken()
    }
}
