package com.tijani.architecture.core.domain.api

import kotlinx.coroutines.flow.Flow

interface OnlineStatusProvider {
    val isOnline: Flow<Boolean>
}
