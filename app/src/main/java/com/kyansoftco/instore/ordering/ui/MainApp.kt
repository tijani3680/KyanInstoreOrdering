package com.kyansoftco.instore.ordering.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.SnackbarDuration.Indefinite
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.kyansoftco.instore.ordering.R
import com.kyansoftco.instore.ordering.core.designsystem.component.MyBackground
import com.kyansoftco.instore.ordering.core.designsystem.component.MyGradientBackground
import com.kyansoftco.instore.ordering.core.designsystem.theme.GradientColors
import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import com.kyansoftco.instore.ordering.core.navigation.LocalNavResultStore
import com.kyansoftco.instore.ordering.core.navigation.NavResultStore
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.core.navigation.toEntries
import com.kyansoftco.instore.ordering.core.ui.util.rememberDebouncedOnClick
import com.kyansoftco.instore.ordering.feature.onboard.impl.navigation.onboardEntry
import com.kyansoftco.instore.ordering.util.LocalSnackbarHostState

/** فاصله‌ی مجاز بین دو back-press/dismiss متوالی، برای جلوگیری از پاپ چندباره‌ی navigation state. */
private const val BACK_DEBOUNCE_INTERVAL_MS = 300L
private const val NAV_TRANSITION_DURATION_MS = 300

@Composable
fun MainApp(
    appState: MainAppState,
    entryInstallers: Set<EntryInstaller>,

    modifier: Modifier = Modifier,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
) {
    MyBackground(modifier = modifier) {
        MyGradientBackground(gradientColors = GradientColors()) {
            val snackbarHostState = remember { SnackbarHostState() }
            val navResultStore = remember { NavResultStore() }
            val isOffline by appState.isOffline.collectAsStateWithLifecycle()
            // If user is not connected to the internet show a snack bar to inform them.
            val notConnectedMessage = stringResource(R.string.not_connected)

            LaunchedEffect(isOffline) {
                if (isOffline) {
                    snackbarHostState.showSnackbar(
                        message = notConnectedMessage,
                        duration = Indefinite,
                    )
                }
            }

            CompositionLocalProvider(
                LocalSnackbarHostState provides snackbarHostState,
                LocalNavResultStore provides navResultStore,
            ) {
                MainContent(
                    appState = appState,
                    entryInstallers = entryInstallers,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun MainContent(
    appState: MainAppState,
    entryInstallers: Set<EntryInstaller>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val navigator = remember(appState.navigationState) { Navigator(appState.navigationState) }
    val dialogSceneStrategy = remember { DialogSceneStrategy<NavKey>() }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    val sceneStrategies = listOf(dialogSceneStrategy, listDetailStrategy)
    val debouncedGoBack = rememberDebouncedOnClick(debounceIntervalMs = BACK_DEBOUNCE_INTERVAL_MS) {
        navigator.goBack()
    }

    val entryProvider = remember(navigator, entryInstallers) {
        entryProvider<NavKey> {
            entryInstallers.forEach { it.install(this, navigator) }
        }
    }

    // دریافت وضعیت نمایش Bottom Bar از استیت هوشمند جدیدمان
    val showBottomBar = appState.navigationState.shouldShowBottomBar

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
            NavDisplay(
                entries = appState.navigationState.toEntries(entryProvider),
                sceneStrategies = sceneStrategies,
                onBack = { debouncedGoBack() },
                transitionSpec = {
                    slideInHorizontally(
                        animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                        initialOffsetX = { fullWidth -> fullWidth },
                    ) togetherWith slideOutHorizontally(
                        animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                        targetOffsetX = { fullWidth -> -fullWidth / 4 },
                    )
                },
                popTransitionSpec = {
                    slideInHorizontally(
                        animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                        initialOffsetX = { fullWidth -> -fullWidth / 4 },
                    ) togetherWith slideOutHorizontally(
                        animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                        targetOffsetX = { fullWidth -> fullWidth },
                    )
                },
                predictivePopTransitionSpec = {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 4 },
                    ) togetherWith slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth },
                    )
                },
            )
        }
    }
}
