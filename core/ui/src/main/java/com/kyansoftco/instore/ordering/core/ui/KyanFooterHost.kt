package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Which footer items the current screen wants shown. All four default to true (full footer) —
 * screens that need a reduced or empty footer call [SetKyanFooter] with the relevant flags set
 * to false. When all four are false, [KyanFooterHost] renders no footer bar at all (not an
 * empty colored bar taking up space).
 */
private data class KioskFooterVisibility(
    val includeStore: Boolean = true,
    val includeUser: Boolean = true,
    val includeRmcVersion: Boolean = true,
    val includeKioskVersion: Boolean = true,
) {
    val isFullyHidden: Boolean
        get() = !includeStore && !includeUser && !includeRmcVersion && !includeKioskVersion
}

data class KioskFooterUserSession(
    val userDisplayName: String,
    val storeDisplayName: String,
    val rmcVersionName: String,
    val kioskVersionName: String,
)

private val LocalKioskFooterVisibilitySetter =
    compositionLocalOf<(KioskFooterVisibility) -> Unit> { {} }

/**
 * Wraps [content] (the app's NavDisplay) and renders a single, persistent [KyanFooterBar]
 * pinned to the bottom — or nothing at all, if the active screen requested a fully hidden footer
 * via [SetKyanFooter]. [userSession] should be MainActivityViewModel.userSession, collected as
 * state by the caller.
 */
@Composable
fun KyanFooterHost(
    userSession: State<KioskFooterUserSession?>,
    onInspectorTriggered: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visibility by remember { mutableStateOf(KioskFooterVisibility()) }

    CompositionLocalProvider(LocalKioskFooterVisibilitySetter provides { visibility = it }) {
        Column(modifier = modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                content()
            }

            if (!visibility.isFullyHidden) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val session = userSession.value
                    val footerItems = rememberKyanFooterItems(
                        storeName = session?.storeDisplayName,
                        userName = session?.userDisplayName,
                        rmcVersionText = session?.rmcVersionName,
                        kioskVersionText = session?.kioskVersionName,
                        includeStore = visibility.includeStore,
                        includeUser = visibility.includeUser,
                        includeRmcVersion = visibility.includeRmcVersion,
                        includeKioskVersion = visibility.includeKioskVersion,
                    )
                    KyanFooterBar(items = footerItems, onInspectorTriggered = onInspectorTriggered)
                }
            }
        }
    }
}

/**
 * Declares which footer items the current screen wants shown. Call this near the top of a
 * screen's content composable. Pass all flags false to hide the footer entirely for that screen.
 *
 * The actual store/user *values* come from [KyanFooterHost]'s userSession parameter, not from
 * the caller — only whether to show them is controlled here.
 */
@Composable
fun SetKyanFooter(
    includeStore: Boolean = true,
    includeUser: Boolean = true,
    includeRmcVersion: Boolean = true,
    includeKioskVersion: Boolean = true,
) {
    val setVisibility = LocalKioskFooterVisibilitySetter.current
    val visibility =
        KioskFooterVisibility(includeStore, includeUser, includeRmcVersion, includeKioskVersion)
    LaunchedEffect(visibility) {
        setVisibility(visibility)
    }
}
