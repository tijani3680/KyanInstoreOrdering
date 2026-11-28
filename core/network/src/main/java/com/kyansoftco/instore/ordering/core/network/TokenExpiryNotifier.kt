package com.kyansoftco.instore.ordering.core.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Broadcasts a signal whenever a request comes back 401, so any
 * top-level UI (e.g. the app's Navigator) can react by prompting
 * re-login. Deliberately app-agnostic — this module doesn't decide
 * *what* happens on expiry, only *that* it happened.
 */
@Singleton
class TokenExpiryNotifier @Inject constructor() {

    private val _tokenExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val tokenExpired: SharedFlow<Unit> = _tokenExpired.asSharedFlow()

    fun notifyExpired() {
        _tokenExpired.tryEmit(Unit)
    }
}
