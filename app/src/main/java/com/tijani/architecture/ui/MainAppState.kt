/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.tijani.architecture.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.tijani.architecture.core.domain.api.OnlineStatusProvider
import com.tijani.architecture.core.navigation.NavigationState
import com.tijani.architecture.core.navigation.rememberNavigationState
import com.tijani.architecture.feature.onboard.api.navigation.OnboardNavKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Composable
fun rememberMainAppState(
    onlineStatusProvider: OnlineStatusProvider,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): MainAppState {
    val navigationState = rememberNavigationState(OnboardNavKey, setOf(OnboardNavKey))

    return remember(
        navigationState,
        coroutineScope,
        onlineStatusProvider,
    ) {
        MainAppState(
            navigationState = navigationState,
            coroutineScope = coroutineScope,
            onlineStatusProvider = onlineStatusProvider,
        )
    }
}

@Stable
class MainAppState(
    val navigationState: NavigationState,
    coroutineScope: CoroutineScope,
    onlineStatusProvider: OnlineStatusProvider,
) {
    val isOffline = onlineStatusProvider.isOnline
        .map(Boolean::not)
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )
}
