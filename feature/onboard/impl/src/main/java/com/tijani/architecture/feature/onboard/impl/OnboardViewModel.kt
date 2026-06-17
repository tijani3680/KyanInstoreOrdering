package com.tijani.architecture.feature.onboard.impl

import androidx.lifecycle.ViewModel
import com.tijani.architecture.core.domain.api.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardViewModel @Inject constructor(private val userDataRepository: UserDataRepository) :
    ViewModel()
