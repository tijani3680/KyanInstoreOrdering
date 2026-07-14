package com.tijani.architecture.core.ui.base

interface Mutation<S : State, E : Effect> {
    fun reduce(state: S): S = state

    fun reduce(): E? = null
}
