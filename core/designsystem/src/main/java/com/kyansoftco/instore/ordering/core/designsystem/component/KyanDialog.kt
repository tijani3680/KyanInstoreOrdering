package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.theme.DetectionStrategy
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

// =============================================================================
// 1. BASE / GENERIC KIOSK DIALOG
// =============================================================================

/**
 * Base kiosk dialog with a generic content slot.
 *
 * The dialog is rendered in its own window, so the environment of the *calling screen* is
 * captured before the window is created and re-provided inside it:
 *  - **Colors**: the screen's color scheme is handed to the inner [KyanTheme], so the dialog
 *    always has exactly the colors of the screen that opened it (the inner theme would otherwise
 *    rebuild the scheme from its own default parameters).
 *  - **Layout direction**: the screen's direction is re-provided, so an RTL screen gets an RTL
 *    dialog. Call the dialog from inside the screen's RTL content, not outside it.
 *  - **Keyboard / system bars**: when [properties] has `decorFitsSystemWindows = false` (the
 *    default), the window is NOT resized by the system when the keyboard opens. Instead the card
 *    pads itself by the safe-drawing insets (keyboard + system bars) and re-centers smoothly in
 *    the remaining space. Letting the window resize while a scrollable form also scrolls the
 *    focused field into view makes text-field borders jitter on portrait phones.
 *    Pass `decorFitsSystemWindows = true` in [properties] to opt out of both behaviors.
 */
@Composable
fun KyanDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    detectionStrategy: DetectionStrategy = DetectionStrategy.STANDARD_DP,
    properties: DialogProperties = KyanDialogDefaults.properties,
    shape: Shape = KyanDialogDefaults.shape,
    content: @Composable () -> Unit,
) {
    // Captured OUTSIDE the dialog window (see KDoc above).
    val hostColorScheme = MaterialTheme.colorScheme
    val hostLayoutDirection = LocalLayoutDirection.current

    // The padding and the window flag always go together: pad only when the system does not.
    val handlesInsetsItself = !properties.decorFitsSystemWindows
    val cardModifier = if (handlesInsetsItself) {
        modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    } else {
        modifier
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        // دیالوگ در یک Window مجزا رندر می‌شود، بنابراین برای انتقال کامل تم (دنسیت، تایپوگرافی و ابعاد)
        // کل محتوای دیالوگ را مجدداً درون KyanTheme با استراتژی مشخص‌شده می‌پیچیم. رنگ‌ها و جهت
        // چیدمان از صفحه‌ی صدازننده گرفته می‌شوند تا دیالوگ با صفحه یکدست باشد.
        KyanTheme(
            detectionStrategy = detectionStrategy,
            colorSchemeOverride = hostColorScheme,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides hostLayoutDirection) {
                Box(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                    KioskDialogContent(
                        modifier = cardModifier,
                        shape = shape,
                        content = content,
                    )
                }
            }
        }
    }
}

/**
 * Dialog content container (independent of the Android Window)
 * for use in previews and the project.
 */
@Composable
fun KioskDialogContent(
    modifier: Modifier = Modifier,
    shape: Shape = KyanDialogDefaults.shape,
    content: @Composable () -> Unit,
) {
    val dimens = KyanTheme.dimens

    // Use a ripple-free card with responsive and dynamic sizes.
    KyanElevatedCard(
        modifier = modifier
            .widthIn(
                min = KyanDialogDefaults.minWidth,
                max = KyanDialogDefaults.maxWidth,
            )
            .padding(dimens.paddingMedium),
        shape = shape,
    ) {
        content()
    }
}

// =============================================================================
// 2. CONVENIENCE OVERLOAD (STANDARD ALERT / CONFIRM DIALOG)
// =============================================================================

/**
 * Standard kiosk dialog with a title, icon, message, and action buttons.
 */
@Composable
fun KyanDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    detectionStrategy: DetectionStrategy = DetectionStrategy.STANDARD_DP,
    text: String? = null,
    icon: @Composable (() -> Unit)? = null,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    showCloseIcon: Boolean = true,
    properties: DialogProperties = KyanDialogDefaults.properties,
) {
    KyanDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        detectionStrategy = detectionStrategy,
        properties = properties,
    ) {
        KyanDialogBody(
            title = title,
            text = text,
            icon = icon,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
            showCloseIcon = showCloseIcon,
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
private fun KyanDialogBody(
    title: String,
    text: String?,
    icon: @Composable (() -> Unit)?,
    confirmButton: @Composable (() -> Unit)?,
    dismissButton: @Composable (() -> Unit)?,
    showCloseIcon: Boolean,
    onDismissRequest: () -> Unit,
) {
    val dimens = KyanTheme.dimens

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimens.paddingLarge),
    ) {
        // Dialog header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .padding(end = dimens.paddingSmall)
                            .size(dimens.minTouchTargetSize / 1.5f),
                    ) {
                        icon()
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                )
            }

            if (showCloseIcon) {
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(dimens.minTouchTargetSize),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "بستن",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimens.iconSizeMedium),
                    )
                }
            }
        }

        // Description text
        if (text != null) {
            Spacer(modifier = Modifier.height(dimens.paddingMedium))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Action buttons
        if (confirmButton != null || dismissButton != null) {
            Spacer(modifier = Modifier.height(dimens.paddingLarge))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    dimens.paddingSmall,
                    Alignment.End,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton?.invoke()
            }
        }
    }
}

// =============================================================================
// 3. DEFAULTS & CONFIGURATIONS
// =============================================================================

object KyanDialogDefaults {

    /**
     * Default window properties: full-width window (the card sizes itself) that is not resized by
     * the keyboard; the card pads itself by the safe-drawing insets instead (see [KyanDialog]).
     */
    val properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
    )

    val shape: Shape
        @Composable
        get() = KioskCardDefaults.shape

    val minWidth: Dp
        @Composable
        get() = KyanTheme.dimens.maxContentWidth * 0.5f

    val maxWidth: Dp
        @Composable
        get() = KyanTheme.dimens.maxContentWidth
}

// =============================================================================
// 4. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanDialogPersianPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            KioskDialogContent {
                KyanDialogBody(
                    title = "انصراف از سفارش",
                    text = "آیا از لغو تمامی آیتم‌های موجود در سبد خرید خود اطمینان دارید؟ این عملیات قابل بازگشت نیست.",
                    icon = null,
                    confirmButton = {
                        KyanButton(
                            container = KyanButtonDefaults.navyGradient(),

                            onClick = {},
                        ) {
                            Text("بله، لغو شود")
                        }
                    },
                    dismissButton = {
                        KyanOutlinedButton(
                            onClick = {},
                        ) {
                            Text("انصراف")
                        }
                    },
                    showCloseIcon = true,
                    onDismissRequest = {},
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun KyanDialogEnglishPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            KioskDialogContent {
                KyanDialogBody(
                    title = "Clear Shopping Cart?",
                    text = "Are you sure you want to remove all items from your cart?",
                    icon = null,
                    confirmButton = {
                        KyanButton(
                            onClick = {},
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        KyanOutlinedButton(
                            onClick = {},
                        ) {
                            Text("Cancel")
                        }
                    },
                    showCloseIcon = true,
                    onDismissRequest = {},
                )
            }
        }
    }
}
