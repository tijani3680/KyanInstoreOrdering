package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

private const val PRESSED_SHADOW_SCALE = 1.5f

// =============================================================================
// 1. FILLED / DEFAULT KIOSK CARD
// =============================================================================

/**
 * Base kiosk Filled card - non-clickable and without ripple (simple container).
 */
@Composable
fun KyanCard(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.cardColors(),
    elevation: CardElevation = KioskCardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = if (enabled) {
            colors
        } else {
            CardDefaults.cardColors(
                containerColor = colors.disabledContainerColor,
                contentColor = colors.disabledContentColor,
            )
        },
        elevation = elevation,
        border = border,
        content = content,
    )
}

/**
 * Clickable kiosk Filled card (with ripple).
 */
@Composable
fun KyanCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.cardColors(),
    elevation: CardElevation = KioskCardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        content = content,
    )
}

// =============================================================================
// 2. OUTLINED KIOSK CARD
// =============================================================================

/**
 * Base kiosk Outlined card - non-clickable and without ripple.
 */
@Composable
fun KyanOutlinedCard(
    modifier: Modifier = Modifier,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.outlinedCardColors(),
    border: BorderStroke = KioskCardDefaults.outlinedCardBorder(true),
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedCard(
        modifier = modifier,
        shape = shape,
        colors = colors,
        border = border,
        content = content,
    )
}

/**
 * Clickable kiosk Outlined card (suitable for selecting items such as payment methods).
 */
@Composable
fun KyanOutlinedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.outlinedCardColors(),
    border: BorderStroke = KioskCardDefaults.outlinedCardBorder(enabled),
    content: @Composable ColumnScope.() -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors,
        border = border,
        content = content,
    )
}

// =============================================================================
// 3. ELEVATED KIOSK CARD
// =============================================================================

/**
 * Base kiosk Elevated card - non-clickable and without ripple
 * (suitable for dialogs or floating invoices).
 *
 * @param shadowColor اگر null باشد سایه‌ی پیش‌فرض Material3 استفاده می‌شود (رفتار قبلی).
 * در غیر این صورت سایه با این رنگ رسم می‌شود (رنگ سایه فقط روی API 28+ اعمال می‌شود)
 * و پارامتر [elevation] نادیده گرفته می‌شود.
 */
@Composable
fun KyanElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.elevatedCardColors(),
    elevation: CardElevation = KioskCardDefaults.elevatedCardElevation(),
    border: BorderStroke? = null,
    shadowColor: Color? = KyanTheme.extendedColors.shadowColor,
    content: @Composable ColumnScope.() -> Unit,
) {
    val baseElevation = KyanTheme.dimens.cardElevation

    ElevatedCard(
        modifier = modifier
            .coloredShadow(
                color = shadowColor,
                elevation = baseElevation,
                shape = shape,
            )
            .withBorder(border, shape),
        shape = shape,
        colors = colors,
        elevation = if (shadowColor != null) {
            KioskCardDefaults.flatElevatedCardElevation()
        } else {
            elevation
        },
        content = content,
    )
}

/**
 * Clickable kiosk Elevated card (with ripple).
 *
 * @param shadowColor اگر null باشد سایه‌ی پیش‌فرض Material3 استفاده می‌شود (رفتار قبلی).
 * در غیر این صورت سایه با این رنگ رسم می‌شود (رنگ سایه فقط روی API 28+ اعمال می‌شود)،
 * هنگام فشردن بزرگ‌تر می‌شود، در حالت غیرفعال صفر است و پارامتر [elevation] نادیده گرفته می‌شود.
 */
@Composable
fun KyanElevatedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = KioskCardDefaults.shape,
    colors: CardColors = KioskCardDefaults.elevatedCardColors(),
    elevation: CardElevation = KioskCardDefaults.elevatedCardElevation(),
    border: BorderStroke? = null,
    shadowColor: Color? = KyanTheme.extendedColors.shadowColor,
    content: @Composable ColumnScope.() -> Unit,
) {
    val baseElevation = KyanTheme.dimens.cardElevation
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val shadowElevation by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isPressed -> baseElevation * PRESSED_SHADOW_SCALE
            else -> baseElevation
        },
        label = "KyanElevatedCardShadow",
    )

    ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .coloredShadow(
                color = shadowColor,
                elevation = shadowElevation,
                shape = shape,
            )
            .withBorder(border, shape),
        enabled = enabled,
        shape = shape,
        colors = colors,
        elevation = if (shadowColor != null) {
            KioskCardDefaults.flatElevatedCardElevation()
        } else {
            elevation
        },
        interactionSource = interactionSource,
        content = content,
    )
}

/** سایه‌ی رنگی؛ اگر [color] برابر null باشد هیچ تغییری روی Modifier اعمال نمی‌شود. */
private fun Modifier.coloredShadow(
    color: Color?,
    elevation: Dp,
    shape: Shape,
): Modifier = if (color == null) {
    this
} else {
    shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = color,
        spotColor = color,
    )
}

private fun Modifier.withBorder(
    border: BorderStroke?,
    shape: Shape,
): Modifier = if (border != null) border(border, shape) else this

// =============================================================================
// 4. DEFAULTS & CONFIGURATIONS
// =============================================================================

object KioskCardDefaults {

    val shape: Shape
        @Composable
        get() = RoundedCornerShape(KyanTheme.dimens.paddingMedium)

    @Composable
    fun cardColors(): CardColors {
        return CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.38f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        )
    }

    @Composable
    fun cardElevation(): CardElevation {
        return CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp,
            focusedElevation = 2.dp,
            hoveredElevation = 1.dp,
            draggedElevation = 4.dp,
            disabledElevation = 0.dp,
        )
    }

    @Composable
    fun outlinedCardColors(): CardColors {
        return CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.38f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        )
    }

    @Composable
    fun outlinedCardBorder(enabled: Boolean = true): BorderStroke {
        return BorderStroke(
            width = 1.dp,
            color = if (enabled) {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
            },
        )
    }

    @Composable
    fun elevatedCardColors(): CardColors {
        return CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.38f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        )
    }

    @Composable
    fun elevatedCardElevation(): CardElevation {
        val baseElevation = KyanTheme.dimens.cardElevation
        return CardDefaults.elevatedCardElevation(
            defaultElevation = baseElevation,
            pressedElevation = baseElevation * 1.5f,
            focusedElevation = baseElevation * 1.2f,
            hoveredElevation = baseElevation * 1.2f,
            draggedElevation = baseElevation * 2f,
            disabledElevation = 0.dp,
        )
    }

    /** Elevation صفر برای زمانی که سایه‌ی رنگی جداگانه با Modifier.shadow رسم می‌شود. */
    @Composable
    fun flatElevatedCardElevation(): CardElevation {
        return CardDefaults.elevatedCardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            draggedElevation = 0.dp,
            disabledElevation = 0.dp,
        )
    }
}

// =============================================================================
// 5. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanCardPersianPreview() {
    val dimens = KyanTheme.dimens

    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                KyanCard(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                        Text(
                            text = "عنوان کارت پرشده (Filled)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
                        Text(
                            text = "این یک کارت ساده است که برای بسته‌بندی اطلاعات استفاده می‌شود.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.paddingSmall))

                KyanOutlinedCard(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                        Text(
                            text = "کارت کادردار (Outlined)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
                        Text(
                            text = "مناسب برای انتخاب گزینه‌ها مثل روش‌های پرداخت.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.paddingSmall))

                KyanElevatedCard(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                        Text(
                            text = "کارت برجسته (Elevated)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
                        Text(
                            text = "دارای سایه جهت تمایز بیشتر از پس‌زمینه اصلی.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(dimens.paddingSmall))

                KyanElevatedCard(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    shadowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                ) {
                    Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                        Text(
                            text = "کارت برجسته با سایه‌ی رنگی",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
                        Text(
                            text = "رنگ سایه با پارامتر shadowColor تعیین می‌شود.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
