package com.tijani.architecture.feature.onboard.impl

import com.tijani.architecture.core.ui.base.Mutation
import com.tijani.architecture.feature.onboard.impl.OnboardingState.Loading
import com.tijani.architecture.feature.onboard.impl.OnboardingState.Success

sealed interface OnboardingMutation : Mutation<OnboardingState, OnboardingEffect> {
    data class ShowData(val data: Boolean) : OnboardingMutation
    data class ShowToastEffect(val msg: String) : OnboardingMutation

    override fun reduce(state: OnboardingState): OnboardingState = when (this) {
        is ShowData -> when (state) {
            Loading -> Success(data)
            is Success -> state.copy(data = data)
        }

        is ShowToastEffect -> state
    }

    override fun reduce(): OnboardingEffect? = when (this) {
        is ShowData -> null
        is ShowToastEffect -> OnboardingEffect.ShowToast(msg)
    }
}
