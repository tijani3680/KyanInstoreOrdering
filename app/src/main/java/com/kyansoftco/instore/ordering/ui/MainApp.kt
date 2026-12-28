package com.kyansoftco.instore.ordering.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.kyansoftco.instore.ordering.MainActivityEvent
import com.kyansoftco.instore.ordering.MainActivityViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KioskMessageHost
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanGradientBackground
import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.core.navigation.toEntries
import com.kyansoftco.instore.ordering.core.ui.KyanFooterHost
import com.kyansoftco.instore.ordering.core.ui.util.rememberDebouncedOnClick
import com.kyansoftco.instore.ordering.feature.cart.api.OrderCartNavKey
import com.kyansoftco.instore.ordering.feature.inspector.api.navigateToInspectorScreen
import com.kyansoftco.instore.ordering.feature.login.api.LoginNavKey

/** فاصله‌ی مجاز بین دو back-press/dismiss متوالی، برای جلوگیری از پاپ چندباره‌ی navigation state. */
private const val BACK_DEBOUNCE_INTERVAL_MS = 300L
private const val NAV_TRANSITION_DURATION_MS = 250

@Composable
fun MainApp(
    appState: MainAppState,
    entryInstallers: Set<EntryInstaller>,
    modifier: Modifier = Modifier,
    viewModel: MainActivityViewModel,
) {
    KyanGradientBackground(
        modifier = modifier.semantics { testTagsAsResourceId = true },
    ) {
        KioskMessageHost {
            MainContent(
                appState = appState,
                entryInstallers = entryInstallers,
                viewModel = viewModel,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun MainContent(
    appState: MainAppState,
    entryInstallers: Set<EntryInstaller>,
    modifier: Modifier = Modifier,
    viewModel: MainActivityViewModel,
) {
    val navigator = remember(appState.navigationState) { Navigator(appState.navigationState) }
    val dialogSceneStrategy = remember { DialogSceneStrategy<NavKey>() }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    val sceneStrategies = listOf(dialogSceneStrategy, listDetailStrategy)
    val debouncedGoBack = rememberDebouncedOnClick(debounceIntervalMs = BACK_DEBOUNCE_INTERVAL_MS) {
        navigator.goBack()
    }

    val userSession = viewModel.userSession.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                MainActivityEvent.NavigateToLogin -> {
                    navigator.resetTo(LoginNavKey)
                }
            }
        }
    }

    val entryProvider = remember(navigator, entryInstallers) {
        entryProvider<NavKey> {
            entryInstallers.forEach { it.install(this, navigator) }
        }
    }
    KyanFooterHost(
        userSession = userSession,
        modifier = modifier.fillMaxSize(),
        onInspectorTriggered = {
            navigator.navigateToInspectorScreen()
        },
    ) {
        val isOrderCartOnTop = appState.navigationState.currentKey is OrderCartNavKey
        NavDisplay(
            entries = appState.navigationState.toEntries(entryProvider),
            sceneStrategies = sceneStrategies,
            onBack = {
                debouncedGoBack()
                if (isOrderCartOnTop) viewModel.clearCart()
            },
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(NAV_TRANSITION_DURATION_MS)) +

                        slideInHorizontally(
                            animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                            initialOffsetX = { fullWidth -> fullWidth / 10 },
                        )
                    ) togetherWith
                    (
                        fadeOut(animationSpec = tween(NAV_TRANSITION_DURATION_MS)) +
                            slideOutHorizontally(
                                animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                                targetOffsetX = { fullWidth -> -fullWidth / 10 },
                            )
                        )
            },
            popTransitionSpec = {
                (
                    fadeIn(animationSpec = tween(NAV_TRANSITION_DURATION_MS)) +
                        slideInHorizontally(
                            animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                            initialOffsetX = { fullWidth -> -fullWidth / 10 },
                        )
                    ) togetherWith
                    (
                        fadeOut(animationSpec = tween(NAV_TRANSITION_DURATION_MS)) +
                            slideOutHorizontally(
                                animationSpec = tween(NAV_TRANSITION_DURATION_MS),
                                targetOffsetX = { fullWidth -> fullWidth / 10 },
                            )
                        )
            },
        )
    }
}
