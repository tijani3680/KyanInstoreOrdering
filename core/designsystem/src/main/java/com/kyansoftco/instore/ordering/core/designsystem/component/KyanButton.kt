package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.BrandPrimaryLight
import com.kyansoftco.instore.ordering.core.designsystem.theme.BrandRoyalBlue
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * ظاهر پس‌زمینه‌ی دکمه‌ی پر: یا رنگ خالص (یک رنگ) یا گرادیانت (چند رنگ).
 * برای ساخت از [KyanButtonDefaults] استفاده کنید:
 * solid / gradient / navySolid / navyGradient / orangeSolid / orangeGradient
 *
 * @param colors یک رنگ = خالص، دو رنگ یا بیشتر = گرادیانت.
 * @param contentColor رنگ متن و آیکون روی این پس‌زمینه.
 */
@Immutable
class KyanButtonContainer(
    val colors: List<Color>,
    val contentColor: Color,
) {
    init {
        require(colors.isNotEmpty()) { "KyanButtonContainer needs at least one color" }
    }

    val isGradient: Boolean get() = colors.size > 1

    fun toBrush(): Brush = if (isGradient) {
        Brush.linearGradient(colors = colors)
    } else {
        SolidColor(colors.first())
    }
}

/**
 * گرادیانت اصلی برند (آبی سلطنتی ← سرمه‌ای primary). برای هدر صفحات (مثل لاگین) هم قابل استفاده است.
 */
@Composable
fun kyanPrimaryGradientBrush(): Brush = KyanButtonDefaults.navyGradient().toBrush()

/**
 *
 * @param onClick اکشنی که با کلیک کاربر اجرا می‌شود.
 * @param modifier مودیفایر برای تنظیمات ظاهری.
 * @param enabled وضعیت فعال/غیرفعال بودن دکمه.
 * @param shape شکل لبه‌های دکمه.
 * @param container رنگ/گرادیانت پس‌زمینه؛ پیش‌فرض رنگ خالص primary (رفتار قبلی).
 * @param contentPadding پدینگ داخلی دکمه.
 * @param content محتوای سفارشی درون دکمه.
 */
@Composable
fun KyanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KyanButtonDefaults.buttonShape,
    container: KyanButtonContainer = KyanButtonDefaults.navySolid(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val dimens = KyanTheme.dimens

    // پس‌زمینه‌ی گرادیانتی روی محتوای دکمه کشیده می‌شود (Button خودش به shape کلیپ می‌کند)
    val containerBrush: Brush = if (enabled) {
        container.toBrush()
    } else {
        SolidColor(
            MaterialTheme.colorScheme.outline.copy(
                alpha = KyanButtonDefaults.DISABLED_BUTTON_CONTAINER_ALPHA,
            ),
        )
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = dimens.minTouchTargetSize)
            .height(dimens.defaultButtonHeight),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = container.contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(
                alpha = KyanButtonDefaults.DISABLED_BUTTON_CONTENT_ALPHA,
            ),
        ),
        contentPadding = PaddingValues(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(containerBrush)
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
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
    container: KyanButtonContainer = KyanButtonDefaults.navySolid(),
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
        container = container,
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
    val buttonShape = RoundedCornerShape(16.dp)
    val OutlinedButtonBorderWidth = 1.dp
    val LoadingIndicatorSize = 18.dp
    val LoadingIndicatorStrokeWidth = 2.dp
    const val DISABLED_OUTLINED_BUTTON_BORDER_ALPHA = 0.12f
    const val DISABLED_BUTTON_CONTAINER_ALPHA = 0.38f
    const val DISABLED_BUTTON_CONTENT_ALPHA = 0.38f

    // ---------------- Container styles (solid / gradient) ----------------

    /** رنگ خالص دلخواه. */
    @Composable
    fun solid(
        color: Color = MaterialTheme.colorScheme.primary,
        contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    ): KyanButtonContainer = KyanButtonContainer(listOf(color), contentColor)

    /** گرادیانت دلخواه (از start به end). */
    @Composable
    fun gradient(
        start: Color,
        end: Color,
        contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    ): KyanButtonContainer = KyanButtonContainer(listOf(start, end), contentColor)

    /** سرمه‌ای خالص (رنگ اصلی اپ). */
    @Composable
    fun navySolid(): KyanButtonContainer = solid(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )

    /** گرادیانت آبی سلطنتی ← سرمه‌ای. */
    @Composable
    fun navyGradient(): KyanButtonContainer = gradient(
        start = BrandRoyalBlue,
        end = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )

    /** نارنجی خالص (secondary: همان نارنجی اول برند). */
    @Composable
    fun orangeSolid(): KyanButtonContainer = solid(
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
    )

    /** گرادیانت نارنجی روشن ← نارنجی. */
    @Composable
    fun orangeGradient(): KyanButtonContainer = gradient(
        start = BrandPrimaryLight,
        end = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
    )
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
private fun KyanButtonStylesPreview() {
    KyanTheme {
        androidx.compose.foundation.layout.Column(
            verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
        ) {
            KyanButton(onClick = {}, container = KyanButtonDefaults.navySolid(), text = { Text("سرمه‌ای خالص") })
            KyanButton(onClick = {}, container = KyanButtonDefaults.navyGradient(), text = { Text("سرمه‌ای گرادیانت") })
            KyanButton(onClick = {}, container = KyanButtonDefaults.orangeSolid(), text = { Text("نارنجی خالص") })
            KyanButton(onClick = {}, container = KyanButtonDefaults.orangeGradient(), text = { Text("نارنجی گرادیانت") })
        }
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
