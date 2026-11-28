package com.kyansoftco.instore.ordering.core.designsystem.modifier

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun Modifier.detectSecretMultiClick(
    requiredClicks: Int = 5,
    timeWindowMillis: Long = 3000L,
    onSecretTriggered: () -> Unit,
): Modifier {
    var clickCount by remember { mutableIntStateOf(0) }
    var lastClickTime by remember { mutableLongStateOf(0L) }

    return this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null, // بدون Ripple برای مخفی ماندن
    ) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < timeWindowMillis) {
            clickCount++
        } else {
            clickCount = 1
        }
        lastClickTime = currentTime

        if (clickCount >= requiredClicks) {
            clickCount = 0
            onSecretTriggered()
        }
    }
}
