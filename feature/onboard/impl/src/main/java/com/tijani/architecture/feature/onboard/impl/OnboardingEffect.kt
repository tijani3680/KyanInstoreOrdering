package com.tijani.architecture.feature.onboard.impl

import com.tijani.architecture.core.ui.base.Effect

sealed interface OnboardingEffect : Effect {
    data class ShowToast(val message: String) : OnboardingEffect
}
