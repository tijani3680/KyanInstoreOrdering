package com.kyansoftco.instore.ordering.core.domain.interactor

import com.kyansoftco.instore.ordering.core.domain.api.DeviceConfigRepository
import com.kyansoftco.instore.ordering.core.domain.api.OrderCartRepository
import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import javax.inject.Inject

class LogoutInteractor @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val orderCartRepository: OrderCartRepository,
    private val deviceConfigRepository: DeviceConfigRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        return deviceConfigRepository.endOperatorSession().onSuccess { userSession ->
            userDataRepository.clearAccessToken()
            orderCartRepository.clearCart()
        }
    }
}
