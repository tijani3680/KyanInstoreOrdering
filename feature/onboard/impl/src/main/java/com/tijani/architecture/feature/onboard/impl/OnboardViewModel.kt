package com.tijani.architecture.feature.onboard.impl

import com.tijani.architecture.core.domain.api.UserDataRepository
import com.tijani.architecture.core.ui.base.BaseViewModel
import com.tijani.architecture.feature.onboard.impl.OnboardingAction.ChangeUserData
import com.tijani.architecture.feature.onboard.impl.OnboardingAction.GetData
import com.tijani.architecture.feature.onboard.impl.OnboardingMutation.ShowData
import com.tijani.architecture.feature.onboard.impl.OnboardingMutation.ShowToastEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class OnboardViewModel @Inject constructor(private val userDataRepository: UserDataRepository) :
    BaseViewModel<OnboardingState, OnboardingAction, OnboardingEffect, OnboardingMutation>() {
    override fun initialState(): OnboardingState = OnboardingState.Loading
    override fun handleAction(
        action: OnboardingAction,
        currentState: OnboardingState,
    ): Flow<OnboardingMutation> = flow {
        when (action) {
            GetData -> userDataRepository.getUserData().collect {
                emit(ShowData(it.booleanTest))
                emit(ShowToastEffect("Hi Tijani"))
            }

            ChangeUserData -> userDataRepository.setBoolean(false)
        }
    }
}
