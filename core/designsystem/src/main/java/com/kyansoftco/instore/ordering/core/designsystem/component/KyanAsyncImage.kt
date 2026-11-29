package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Unspecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalTintTheme

@Composable
fun KyanAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: Painter? = null,
    errorPainter: Painter? = null,
    contentScale: ContentScale = ContentScale.Crop,
    dotLoadingSize: Dp = KioskLoadingDefaults.dotSize(),
    applyTint: Boolean = false,
) {
    val iconTint = LocalTintTheme.current.iconTint
    val isLocalInspection = LocalInspectionMode.current

    var isLoading by remember(model) {
        mutableStateOf(true)
    }
    var isError by remember(model) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (isLocalInspection) {
            Image(
                painter = placeholder
                    ?: errorPainter
                    ?: return@Box,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )

            return@Box
        }

        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),

            onLoading = {
                isLoading = true
                isError = false
            },

            onSuccess = {
                isLoading = false
                isError = false
            },

            onError = {
                isLoading = false
                isError = true
            },
        )

        if (isLoading) {
            placeholder?.let {
                Image(
                    painter = it,
                    contentDescription = null,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            KyanDotsLoadingIndicator(
                modifier = Modifier.align(Alignment.Center),
                dotSize = dotLoadingSize,
            )
        }

        // Loading failed: fall back to the error painter, or the placeholder if none was given.
        if (isError) {
            (errorPainter ?: placeholder)?.let {
                Image(
                    painter = it,
                    contentDescription = null,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        if (applyTint && iconTint != Unspecified) {
            // Tint should ideally be applied to icons only.
            // Product images should keep their original colors.
        }
    }
}
