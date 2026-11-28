package com.kyansoftco.instore.ordering.core.domain.api

import kotlinx.coroutines.flow.Flow

interface OnlineStatusProvider {
    val isOnline: Flow<Boolean>
}
