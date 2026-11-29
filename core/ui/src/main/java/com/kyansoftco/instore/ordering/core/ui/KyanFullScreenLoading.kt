package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanGradientBackground
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * Centered loading spinner that fills the available space. Used across screens
 * (Checkout, Receipt, ...) whenever a screen is waiting on initial data with
 * nothing else on screen yet -- promoted here instead of each feature keeping
 * its own private copy of the same `Box(fillMaxSize, center) { spinner }` pattern.
 */
@Composable
fun KyanFullScreenLoading(modifier: Modifier = Modifier) {
    KyanGradientBackground {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            KyanCircularProgressIndicator()
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanFullScreenLoadingPreview() {
    KyanTheme {
        KyanFullScreenLoading()
    }
}
