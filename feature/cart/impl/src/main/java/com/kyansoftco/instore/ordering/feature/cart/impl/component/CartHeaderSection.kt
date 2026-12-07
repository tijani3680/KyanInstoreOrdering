package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal
import java.text.NumberFormat

private const val MAX_BADGE_COUNT = 99
private const val BADGE_MAX_FRACTION_DIGITS = 3

// Card
private const val CARD_BORDER_ALPHA = 0.5f
private const val DECOR_ALPHA = 0.05f

// Icon tile glow
private const val TILE_GLOW_ALPHA = 0.4f
private val TileElevation = 10.dp

// Reset button
private const val RESET_CONTAINER_ALPHA = 0.45f
private const val RESET_BORDER_ALPHA = 0.22f

private const val COMPACT_HEADER_RATIO = 0.65f

private val MaxBadgeCount = BigDecimal(MAX_BADGE_COUNT)

/**
 * Header of the cart list: an elevated card with soft decorative rings, a glowing cart icon tile
 * with a bold count badge, the section title, and (when [canReset]) a soft red "clear cart"
 * button at the end.
 *
 * Layout direction is respected automatically. The title ellipsizes before the reset button is
 * ever squeezed. On narrow widths the reset button collapses to a round icon (the label becomes
 * its content description).
 *
 * @param itemCount value shown in the badge: integers as-is, fractions with up to
 * [BADGE_MAX_FRACTION_DIGITS] digits, "99+" above [MAX_BADGE_COUNT]. The badge is hidden for 0.
 * Digits follow the current locale (e.g. Persian).
 * @param canReset whether the reset button is shown (animated).
 * @param onResetClick the reset button was tapped. No confirmation is shown here.
 */
@Composable
fun CartHeaderSection(
    itemCount: BigDecimal,
    canReset: Boolean,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val badgeText = rememberBadgeText(itemCount)

    val cardShape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val cardBorder = remember(colorScheme.outlineVariant, dimens.borderWidth) {
        BorderStroke(dimens.borderWidth, colorScheme.outlineVariant.copy(alpha = CARD_BORDER_ALPHA))
    }
    val decorColor = colorScheme.primary.copy(alpha = DECOR_ALPHA)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompact = maxWidth < dimens.maxContentWidth * COMPACT_HEADER_RATIO

        KyanElevatedCard(
            shape = cardShape,
            border = cardBorder,
            colors = CardDefaults.elevatedCardColors(
                containerColor = colorScheme.surface,
                contentColor = colorScheme.onSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind { drawCornerDecoration(decorColor) }
                    .padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingSmall * 1.5f,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                CartTitleGroup(
                    badgeText = badgeText,
                    showBadge = itemCount.signum() > 0,
                    modifier = Modifier.weight(1f),
                )

                AnimatedVisibility(
                    visible = canReset,
                    enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                    exit = fadeOut() + scaleOut(),
                ) {
                    ResetCartButton(
                        isCompact = isCompact,
                        onClick = onResetClick,
                    )
                }
            }
        }
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

/** Two overlapping faint circles in the card's end corner (concentric-ring look). */
private fun DrawScope.drawCornerDecoration(color: Color) {
    val endX = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width
    val center = Offset(endX, size.height * 0.1f)
    drawCircle(color = color, radius = size.height * 1.1f, center = center)
    drawCircle(color = color, radius = size.height * 0.7f, center = center)
}

/** Icon tile + title. One accessibility node: "title, count". */
@Composable
private fun CartTitleGroup(
    badgeText: String,
    showBadge: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        CartIconTile(
            badgeText = badgeText,
            showBadge = showBadge,
        )

        Text(
            text = stringResource(R.string.feature_cart_api_cart_section_title),
            style = LocalAppTypography.current.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun CartIconTile(
    badgeText: String,
    showBadge: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val tileShape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }
    val navyContainer = KyanButtonDefaults.navyGradient()

    // اندازه‌ی تایل از touch target تم می‌آید (۴۸ تا ۷۰dp)، پس روی هر صفحه متناسب است.
    Box(
        modifier = modifier.size(dimens.minTouchTargetSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = TileElevation,
                    shape = tileShape,
                    ambientColor = colorScheme.primary.copy(alpha = TILE_GLOW_ALPHA),
                    spotColor = colorScheme.primary.copy(alpha = TILE_GLOW_ALPHA),
                )
                .clip(tileShape)
                .background(navyContainer.toBrush()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.ShoppingCart,
                contentDescription = null,
                tint = navyContainer.contentColor,
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }

        AnimatedVisibility(
            visible = showBadge,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            // dp-based and RTL-aware: pushes the badge outward past the tile's top-end corner.
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = dimens.paddingExtraSmall * 2, y = -dimens.paddingExtraSmall * 2),
        ) {
            CountBadge(text = badgeText)
        }
    }
}

/** Orange count badge with a surface-colored ring; the number slides when it changes. */
@Composable
private fun CountBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    // Forced LTR so "99+" never flips to "+99" inside an RTL screen.
    val badgeTextStyle = LocalAppTypography.current.labelLarge.copy(textDirection = TextDirection.Ltr)

    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = dimens.iconSizeSmall,
                minHeight = dimens.iconSizeSmall,
            )
            .clip(CircleShape)
            .background(colorScheme.secondary)
            .border(
                width = dimens.borderWidth * 2,
                color = colorScheme.surface,
                shape = CircleShape,
            )
            .padding(horizontal = dimens.paddingSmall),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = {
                (slideInVertically { fullHeight -> fullHeight } + fadeIn()) togetherWith
                    (slideOutVertically { fullHeight -> -fullHeight } + fadeOut())
            },
            label = "CartBadgeCount",
        ) { currentText ->
            Text(
                text = currentText,
                style = badgeTextStyle,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

/**
 * "Clear cart" action: a rounded rectangle with a soft red container, a solid red circle holding
 * the trash icon, and the label. Compact widths show only the round icon.
 */
@Composable
private fun ResetCartButton(
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val label = stringResource(R.string.feature_cart_api_reset_cart)
    val shape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }

    Surface(
        onClick = onClick,
        shape = shape,
        color = colorScheme.errorContainer.copy(alpha = RESET_CONTAINER_ALPHA),
        contentColor = colorScheme.error,
        border = BorderStroke(dimens.borderWidth, colorScheme.error.copy(alpha = RESET_BORDER_ALPHA)),
        modifier = modifier
            .height(dimens.minTouchTargetSize)
            .then(if (isCompact) Modifier.width(dimens.minTouchTargetSize) else Modifier)
            .semantics { if (isCompact) contentDescription = label },
    ) {
        if (isCompact) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                ResetIconCircle()
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(
                        start = dimens.paddingSmall,
                        end = dimens.paddingMedium,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                ResetIconCircle()
                Text(
                    text = label,
                    style = LocalAppTypography.current.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.error,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ResetIconCircle(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(dimens.iconSizeMedium)
            .clip(CircleShape)
            .background(colorScheme.error),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.DeleteOutline,
            contentDescription = null,
            tint = colorScheme.onError,
            modifier = Modifier.size(dimens.iconSizeExtraSmall),
        )
    }
}

/**
 * Badge text with the current locale's numerals. Integers as-is; fractions with up to
 * [BADGE_MAX_FRACTION_DIGITS] digits; "99+" above [MAX_BADGE_COUNT].
 */
@Composable
private fun rememberBadgeText(itemCount: BigDecimal): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(itemCount, locale) {
        val format = NumberFormat.getNumberInstance(locale).apply {
            isGroupingUsed = false
            maximumFractionDigits = BADGE_MAX_FRACTION_DIGITS
        }
        if (itemCount > MaxBadgeCount) {
            "${format.format(MAX_BADGE_COUNT.toLong())}+"
        } else {
            format.format(itemCount)
        }
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

/** All previews run in RTL (Persian) so the layout matches the real app. */
@Composable
private fun CartHeaderPreviewContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(KyanTheme.dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingMedium),
                content = content,
            )
        }
    }
}

/** حالت‌های مختلف تعداد: صحیح، اعشاری و بیش از ۹۹. */
@DevicePreviews
@Composable
private fun CartHeaderSectionPreview() {
    CartHeaderPreviewContainer {
        CartHeaderSection(itemCount = BigDecimal(3), canReset = true, onResetClick = {})
        CartHeaderSection(itemCount = BigDecimal("2.5"), canReset = true, onResetClick = {})
        CartHeaderSection(itemCount = BigDecimal(125), canReset = true, onResetClick = {})
    }
}

/** سبد خالی: بدون نشان تعداد و بدون دکمه‌ی ریست. */
@DevicePreviews
@Composable
private fun CartHeaderSectionEmptyPreview() {
    CartHeaderPreviewContainer {
        CartHeaderSection(itemCount = BigDecimal.ZERO, canReset = false, onResetClick = {})
    }
}

/** مقدار کمتر از یک (مثلاً ۰٫۵ کیلو): نشان باید دیده شود. */
@DevicePreviews
@Composable
private fun CartHeaderSectionFractionalPreview() {
    CartHeaderPreviewContainer {
        CartHeaderSection(itemCount = BigDecimal("0.5"), canReset = true, onResetClick = {})
    }
}

/** عرض کم: دکمه‌ی ریست به دایره‌ی آیکون تبدیل می‌شود و عنوان کوتاه می‌شود. */
@DevicePreviews
@Composable
private fun CartHeaderSectionNarrowPreview() {
    CartHeaderPreviewContainer(modifier = Modifier.width(240.dp)) {
        CartHeaderSection(itemCount = BigDecimal(12), canReset = true, onResetClick = {})
    }
}
