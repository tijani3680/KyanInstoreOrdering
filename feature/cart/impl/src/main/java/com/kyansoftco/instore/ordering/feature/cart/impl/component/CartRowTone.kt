package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// 0 = کاملاً سفید (رنگ ردیف تازه)، 1 = کاملاً surfaceContainerHigh.
private const val PREVIOUS_ROW_MUTE_FRACTION = 0.35f
private const val OTHER_VENDOR_ROW_MUTE_FRACTION = 0.8f

/** شفافیت محتوای ردیف‌های باجه‌های دیگر؛ هرچه کمتر، دیزیبل‌تر. */
internal const val OTHER_VENDOR_CONTENT_ALPHA = 0.72f

/** ردیفی که همین الان اضافه یا ویرایش شده: سفیدترین. */
internal fun ColorScheme.freshRowColor(): Color = surfaceContainerLowest

/** ردیف قبلیِ خودِ اپراتور (بدون تغییر): کمی خاکستری‌تر از ردیف تازه. */
internal fun ColorScheme.previousRowColor(): Color = lerp(surfaceContainerLowest, surfaceContainerHigh, PREVIOUS_ROW_MUTE_FRACTION)

/** ردیف باجه‌های دیگر: کدرترین. */
internal fun ColorScheme.otherVendorRowColor(): Color = lerp(surfaceContainerLowest, surfaceContainerHigh, OTHER_VENDOR_ROW_MUTE_FRACTION)
