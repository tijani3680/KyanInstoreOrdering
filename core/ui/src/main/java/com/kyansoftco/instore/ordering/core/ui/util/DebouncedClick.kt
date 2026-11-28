package com.kyansoftco.instore.ordering.core.ui.util

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role

private const val DEFAULT_DEBOUNCE_INTERVAL_MS = 500L

@Composable
fun rememberDebouncedOnClick(
    debounceIntervalMs: Long = DEFAULT_DEBOUNCE_INTERVAL_MS,
    onClick: () -> Unit,
): () -> Unit {
    var lastClickTimeMs by remember { mutableLongStateOf(0L) }
    val currentOnClick by rememberUpdatedState(onClick)

    return remember(debounceIntervalMs) {
        {
            val now = SystemClock.elapsedRealtime()

            if (now - lastClickTimeMs >= debounceIntervalMs) {
                lastClickTimeMs = now
                currentOnClick()
            }
        }
    }
}

fun Modifier.debouncedClickable(
    enabled: Boolean = true,
    debounceIntervalMs: Long = DEFAULT_DEBOUNCE_INTERVAL_MS,
    role: Role? = null,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val debouncedOnClick = rememberDebouncedOnClick(
        debounceIntervalMs = debounceIntervalMs,
        onClick = onClick,
    )

    clickable(
        enabled = enabled,
        role = role,
        onClickLabel = onClickLabel,
        onClick = debouncedOnClick,
    )
}
