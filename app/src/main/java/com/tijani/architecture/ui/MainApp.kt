package com.tijani.architecture.ui

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.tijani.architecture.core.designsystem.component.MyBackground
import com.tijani.architecture.core.designsystem.component.MyGradientBackground
import com.tijani.architecture.core.designsystem.theme.GradientColors
import com.tijani.architecture.core.navigation.Navigator
import com.tijani.architecture.core.navigation.toEntries
import com.tijani.architecture.feature.onboard.impl.navigation.onboardEntry

@Composable
fun MainApp(
    appState: MainAppState,
    modifier: Modifier = Modifier,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
) {
    MyBackground(modifier = modifier) {
        MyGradientBackground(gradientColors = GradientColors()) {
            val isOffline by appState.isOffline.collectAsStateWithLifecycle()

            LaunchedEffect(isOffline) {
                Log.d("MainAppLog", "isOffline = $isOffline")
            }

            MainApp(appState = appState)
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun MainApp(
    appState: MainAppState,
    modifier: Modifier = Modifier,
) {
    val navigator = remember { Navigator(appState.navigationState) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(5.dp)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal,
                ),
            ),
    ) {
        // Only show the top app bar on top level destinations.
        val shouldShowTopAppBar = false

        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(
                    if (shouldShowTopAppBar) {
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
                    } else {
                        WindowInsets(0, 0, 0, 0)
                    },
                ),
        ) {
            val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

            val entryProvider = entryProvider {
                onboardEntry(navigator)
            }

            NavDisplay(
                entries = appState.navigationState.toEntries(entryProvider),
                sceneStrategy = listDetailStrategy,
                onBack = { navigator.goBack() },
            )
        }
    }
}
