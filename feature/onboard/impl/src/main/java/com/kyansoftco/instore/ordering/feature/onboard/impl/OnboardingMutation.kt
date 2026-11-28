package com.kyansoftco.instore.ordering.feature.onboard.impl

import com.kyansoftco.instore.ordering.core.ui.base.Mutation
import com.kyansoftco.instore.ordering.feature.onboard.impl.OnboardingState.Loading
import com.kyansoftco.instore.ordering.feature.onboard.impl.OnboardingState.Success

sealed interface OnboardingMutation : Mutation<OnboardingState> {
    data class ShowData(val data: Boolean) : OnboardingMutation

    override fun reduce(state: OnboardingState): OnboardingState = when (this) {
        is ShowData -> when (state) {
            Loading -> Success(data)
            is Success -> state.copy(data = data)
        }
    }
}
