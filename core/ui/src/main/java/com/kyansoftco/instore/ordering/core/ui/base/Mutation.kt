package com.kyansoftco.instore.ordering.core.ui.base

interface Mutation<S : State> {
    fun reduce(state: S): S = state
}
