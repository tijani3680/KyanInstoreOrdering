package com.tijani.architecture.feature.onboard.impl

import com.tijani.architecture.core.domain.api.UserDataRepository
import com.tijani.architecture.core.ui.base.BaseViewModel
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
