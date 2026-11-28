package com.kyansoftco.instore.ordering.feature.onboard.impl

import com.kyansoftco.instore.ordering.core.ui.base.State

sealed interface OnboardingState : State {
    data object Loading : OnboardingState
    data class Success(val data: Boolean) : OnboardingState
}
