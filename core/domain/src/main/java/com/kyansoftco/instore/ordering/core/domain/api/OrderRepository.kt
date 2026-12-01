package com.kyansoftco.instore.ordering.core.domain.api

import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel

interface OrderRepository {
    suspend fun getProfileOrderHistory(): Result<List<OrderHistoryModel>>
}
