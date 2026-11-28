package com.kyansoftco.instore.ordering.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.domain.api.OnlineStatusProvider
import com.kyansoftco.instore.ordering.core.navigation.NavigationState
import com.kyansoftco.instore.ordering.core.navigation.rememberNavigationState
import com.kyansoftco.instore.ordering.feature.onboard.api.navigation.OnboardNavKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Composable
fun rememberMainAppState(
    rootStartKey: NavKey,
    onlineStatusProvider: OnlineStatusProvider,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): MainAppState {
    val navigationState = rememberNavigationState(
        rootStartKey = rootStartKey,
        tabStartKey = rootStartKey,
        tabKeys = setOf(OnboardNavKey),
    )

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
