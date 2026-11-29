package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 *
 * @param onClick اکشنی که با کلیک کاربر اجرا می‌شود.
 * @param modifier مودیفایر برای تنظیمات ظاهری.
 * @param enabled وضعیت فعال/غیرفعال بودن دکمه.
 * @param shape شکل لبه‌های دکمه.
 * @param contentPadding پدینگ داخلی دکمه.
 * @param content محتوای سفارشی درون دکمه.
 */
@Composable
fun KyanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KyanButtonDefaults.buttonShape,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val dimens = KyanTheme.dimens

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = dimens.minTouchTargetSize)
            .height(dimens.defaultButtonHeight),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.outline.copy(
                alpha = KyanButtonDefaults.DISABLED_BUTTON_CONTAINER_ALPHA,
            ),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(
                alpha = KyanButtonDefaults.DISABLED_BUTTON_CONTENT_ALPHA,
            ),
        ),
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * The main kiosk Filled button with ready-to-use slots for text and icon.
 *
 * @param loading وقتی true باشه، به‌جای [leadingIcon] یه progress indicator کوچیک نمایش داده
 * می‌شه، متن بدون تغییر باقی می‌مونه، و کلیک روی دکمه نادیده گرفته می‌شه (بدون تغییر رنگ دکمه).
 */

@Composable
fun KyanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = KyanButtonDefaults.buttonShape, // <--- ۱. این پارامتر رو اضافه کن
    contentPadding: PaddingValues = if (loading) {
        ButtonDefaults.ButtonWithIconContentPadding
    } else {
        ButtonDefaults.ContentPadding
    },
    text: @Composable () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    KyanButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier,
        enabled = enabled,
        shape = shape, // <--- ۲. این رو بفرست به دکمه پایینی
        contentPadding = if (leadingIcon != null || loading) {
            ButtonDefaults.ButtonWithIconContentPadding
        } else {
            ButtonDefaults.ContentPadding
        },
    ) {
        KyanButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            loading = loading,
        )
    }
}

/**
 * The kiosk Outlined button with a generic slot.
 */
@Composable
fun KyanOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KyanButtonDefaults.buttonShape,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val dimens = KyanTheme.dimens

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = dimens.minTouchTargetSize)
            .height(dimens.defaultButtonHeight),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(
                alpha = KyanButtonDefaults.DISABLED_BUTTON_CONTENT_ALPHA,
            ),
        ),
        border = BorderStroke(
            width = KyanButtonDefaults.OutlinedButtonBorderWidth,
            color = if (enabled) {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.onSurface.copy(
                    alpha = KyanButtonDefaults.DISABLED_OUTLINED_BUTTON_BORDER_ALPHA,
                )
            },
        ),
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * The kiosk Outlined button with text and icon slots.
 *
 * @param loading همون رفتار [KyanButton] — به‌جای [leadingIcon]، spinner نمایش داده می‌شه.
 */
@Composable
fun KyanOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = KyanButtonDefaults.buttonShape, // <--- ۱. اضافه کردن پارامتر shape
    text: @Composable () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    KyanOutlinedButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier,
        enabled = enabled,
        shape = shape, // <--- ۲. پاس دادن shape به تابع اصلی
        contentPadding = if (leadingIcon != null || loading) {
            ButtonDefaults.ButtonWithIconContentPadding
        } else {
            ButtonDefaults.ContentPadding
        },
    ) {
        KyanButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            loading = loading,
        )
    }
}

/**
 * The kiosk TextButton with optional custom colors, shape, and contentPadding.
 */
@Composable
fun KyanTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.primary,
    ),
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * The kiosk TextButton with ready-to-use icon, text, and optional colors/shape.
 */
@Composable
fun KyanTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.primary,
    ),
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    text: @Composable () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    KyanTextButton(
        onClick = { if (!loading) onClick() },
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors,
        contentPadding = contentPadding,
    ) {
        KyanButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            loading = loading,
        )
    }
}

/**
 * Internal button content layout for precise icon/spinner and text alignment.
 *
 * When [loading] is true, [leadingIcon] (if any) is temporarily replaced by a small
 * [KyanCircularProgressIndicator] in the same slot, so the text position doesn't shift.
 */
@Composable
private fun KyanButtonContent(
    text: @Composable () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
    loading: Boolean = false,
) {
    when {
        loading -> {
            Box(
                Modifier.sizeIn(
                    maxHeight = ButtonDefaults.IconSize,
                    maxWidth = ButtonDefaults.IconSize,
                ),
            ) {
                KyanCircularProgressIndicator(
                    size = KyanButtonDefaults.LoadingIndicatorSize,
                    strokeWidth = KyanButtonDefaults.LoadingIndicatorStrokeWidth,
                    color = LocalContentColor.current,
                    enablePulse = false,
                )
            }
        }

        leadingIcon != null -> {
            Box(Modifier.sizeIn(maxHeight = ButtonDefaults.IconSize)) {
                leadingIcon()
            }
        }
    }

    Box(
        Modifier.padding(
            start = if (leadingIcon != null || loading) {
                ButtonDefaults.IconSpacing
            } else {
                0.dp
            },
        ),
    ) {
        text()
    }
}

/**
 * Default values for kiosk buttons.
 */
object KyanButtonDefaults {
    val buttonShape = RoundedCornerShape(24.dp)
    val OutlinedButtonBorderWidth = 1.dp
    val LoadingIndicatorSize = 18.dp
    val LoadingIndicatorStrokeWidth = 2.dp
    const val DISABLED_OUTLINED_BUTTON_BORDER_ALPHA = 0.12f
    const val DISABLED_BUTTON_CONTAINER_ALPHA = 0.38f
    const val DISABLED_BUTTON_CONTENT_ALPHA = 0.38f
}

// -----------------------------------------------------------------------------
// PREVIEWS
// -----------------------------------------------------------------------------

@ThemePreviews
@Composable
private fun KyanButtonPreview() {
    KyanTheme {
        KyanButton(
            onClick = {},
            text = { Text("پرداخت نهایی") },
        )
    }
}

@ThemePreviews
@Composable
private fun KyanButtonWithIconPreview() {
    KyanTheme {
        KyanButton(
            onClick = {},
            text = { Text("افزودن به سبد") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                )
            },
        )
    }
}

@ThemePreviews
@Composable
private fun KyanButtonLoadingPreview() {
    KyanTheme {
        KyanButton(
            onClick = {},
            loading = true,
            text = { Text("در حال پرداخت...") },
        )
    }
}

@ThemePreviews
@Composable
private fun KyanButtonLoadingWithIconPreview() {
    KyanTheme {
        KyanButton(
            onClick = {},
            loading = true,
            text = { Text("افزودن به سبد") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
            },
        )
    }
}

@ThemePreviews
@Composable
private fun KyanOutlinedButtonPreview() {
    KyanTheme {
        KyanOutlinedButton(
            onClick = {},
            text = { Text("انصراف") },
        )
    }
}

@ThemePreviews
@Composable
private fun KyanDisabledButtonPreview() {
    KyanTheme {
        KyanButton(
            onClick = {},
            enabled = false,
            text = { Text("غیرفعال") },
        )
    }
}
