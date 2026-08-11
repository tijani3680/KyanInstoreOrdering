package com.tijani.architecture.core.ui.base

interface Mutation<S : State> {
    fun reduce(state: S): S = state
}
