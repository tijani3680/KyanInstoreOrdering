package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/** جهت راست‌به‌چپ اجباری (همان CompositionLocalProvider قبلی که در دو جا تکرار شده بود). */
@Composable
fun RtlContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
}
