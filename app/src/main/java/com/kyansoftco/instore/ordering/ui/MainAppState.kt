package com.kyansoftco.instore.ordering.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.NavigationState
import com.kyansoftco.instore.ordering.core.navigation.rememberNavigationState

@Composable
fun rememberMainAppState(
    rootStartKey: NavKey,
): MainAppState {
    val navigationState = rememberNavigationState(
        rootStartKey = rootStartKey,
        tabStartKey = rootStartKey,
        tabKeys = setOf(rootStartKey),
    )

    return remember(navigationState) {
        MainAppState(
            navigationState = navigationState,
        )
    }
}

@Stable
class MainAppState(val navigationState: NavigationState)
