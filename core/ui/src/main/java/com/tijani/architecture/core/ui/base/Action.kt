package com.tijani.architecture.core.ui.base

interface Action<S : State> {
    fun isRegistered(state: S): Boolean = true

    fun isCancellable(): Boolean = false
}
