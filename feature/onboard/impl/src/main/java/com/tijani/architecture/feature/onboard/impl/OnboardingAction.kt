package com.tijani.architecture.feature.onboard.impl

import com.tijani.architecture.core.ui.base.Action

sealed interface OnboardingAction : Action<OnboardingState> {
    data object GetData : OnboardingAction
    data object ChangeUserData : OnboardingAction
}
