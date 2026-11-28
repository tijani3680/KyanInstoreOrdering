package com.kyansoftco.instore.ordering.feature.onboard.impl

import com.kyansoftco.instore.ordering.core.domain.api.UserDataRepository
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

@HiltViewModel
class OnboardViewModel @Inject constructor(private val userDataRepository: UserDataRepository) :
    BaseViewModel<OnboardingState, OnboardingAction, OnboardingEffect, OnboardingMutation>() {
    override fun initialState(): OnboardingState = OnboardingState.Loading
    override fun handleAction(
        action: OnboardingAction,
        currentState: OnboardingState,
    ): Flow<OnboardingMutation> = emptyFlow()
}
