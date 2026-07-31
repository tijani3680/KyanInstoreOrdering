package com.tijani.architecture.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

enum class AppScreenSize {
    COMPACT, // Very small screen - covers POS/PDA devices and any small phone
    MEDIUM, // Standard mobile phone
    EXPANDED, // Large screen - covers tablets and large storefront POS terminals
}

val LocalScreenSize = staticCompositionLocalOf { AppScreenSize.MEDIUM }

@Composable
fun ProvideDeviceConfiguration(
    content: @Composable () -> Unit,
) {
    val configuration = LocalConfiguration.current

    val screenSize = remember(configuration) {
        val swdp = configuration.smallestScreenWidthDp
        when {
            swdp < 360 -> AppScreenSize.COMPACT
            swdp < 600 -> AppScreenSize.MEDIUM
            else -> AppScreenSize.EXPANDED
        }
    }

    val dimens = remember(screenSize) {
        when (screenSize) {
            AppScreenSize.COMPACT -> CompactDimensions
            AppScreenSize.MEDIUM -> MediumDimensions
            AppScreenSize.EXPANDED -> ExpandedDimensions
        }
    }

    CompositionLocalProvider(
        LocalScreenSize provides screenSize,
        LocalAppDimensions provides dimens,
        content = content,
    )
}
