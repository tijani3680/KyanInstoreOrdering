package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeMode
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.R.string

// -----------------------------------------------------------------------------
// CONSTANTS
// Sizes come from the dimens of the active size tier. These are only ratios and alphas
// the design system has no token for.
// -----------------------------------------------------------------------------

/** Soft light in the top-start / bottom-end corners, as multiples of the toolbar height. */
private const val TOP_GLOW_RADIUS_FACTOR = 1.1f
private const val BOTTOM_GLOW_RADIUS_FACTOR = 0.7f
private const val BOTTOM_GLOW_ALPHA_FACTOR = 0.7f

/** "Glass": fill and border are brightest at the top and fade towards the bottom. */
private const val GLASS_FILL_BOTTOM_ALPHA_FACTOR = 0.55f
private const val GLASS_BORDER_BOTTOM_ALPHA_FACTOR = 0.4f

private const val AVATAR_ALPHA = 0.2f
private const val PRESSED_SCALE = 0.92f

/** The customer badge takes at most this share of the toolbar width, so the title keeps room. */
private const val CUSTOMER_BADGE_MAX_WIDTH_FRACTION = 0.4f
private const val CUSTOMER_MARQUEE_INITIAL_DELAY_MS = 1_500

class ArchBottomShape(private val curveDepth: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val depth = with(density) { curveDepth.toPx() }
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            quadraticTo(size.width / 2f, size.height - depth * 2f, 0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

@Immutable
data class KyanToolbarColors(
    val background: Brush,
    val sheen: Color,
    val edge: Color,
    val title: Color,
    val buttonContainer: Color,
    val buttonBorder: Color,
    val buttonContent: Color,
)

object KyanToolbarDefaults {
    @Composable
    fun colors(
        background: Brush = kyanPrimaryGradientBrush(),
        sheen: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f),
        edge: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.30f),
        title: Color = MaterialTheme.colorScheme.onPrimary,
        buttonContainer: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
        buttonBorder: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.28f),
        buttonContent: Color = MaterialTheme.colorScheme.onPrimary,
    ) = KyanToolbarColors(
        background = background,
        sheen = sheen,
        edge = edge,
        title = title,
        buttonContainer = buttonContainer,
        buttonBorder = buttonBorder,
        buttonContent = buttonContent,
    )
}

/**
 * Top bar with an arched bottom edge on the primary gradient: a soft glow in two corners, glass
 * buttons, and the optional customer name in a glass pill. A name that doesn't fit its pill scrolls
 * (marquee) so it can be read completely.
 *
 * The back arrow follows the layout direction: it points right in RTL and left in LTR.
 */
@Composable
fun KyanToolbar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    customerName: String? = null,
    colors: KyanToolbarColors = KyanToolbarDefaults.colors(),
    titleStyle: TextStyle = LocalAppTypography.current.titleLarge,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val dimens = LocalAppDimensions.current
    val curveDepth = dimens.radiusMedium
    val shape = remember(curveDepth) { ArchBottomShape(curveDepth) }
    val rimWidth = dimens.borderWidth * 2

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.background)
            .background(Brush.verticalGradient(listOf(colors.sheen, Color.Transparent)))
            // Built once per size (not on every frame): corner glows and the lit rim of the arch.
            .drawWithCache {
                val depth = curveDepth.toPx()
                val rim = Path().apply {
                    moveTo(0f, size.height)
                    quadraticTo(size.width / 2f, size.height - depth * 2f, size.width, size.height)
                }
                val rimStroke = Stroke(width = rimWidth.toPx())

                val startX = if (layoutDirection == LayoutDirection.Rtl) size.width else 0f
                val endX = size.width - startX

                val topGlow = Brush.radialGradient(
                    colors = listOf(colors.sheen, Color.Transparent),
                    center = Offset(startX, 0f),
                    radius = size.height * TOP_GLOW_RADIUS_FACTOR,
                )
                val bottomGlow = Brush.radialGradient(
                    colors = listOf(
                        colors.sheen.copy(alpha = colors.sheen.alpha * BOTTOM_GLOW_ALPHA_FACTOR),
                        Color.Transparent,
                    ),
                    center = Offset(endX, size.height),
                    radius = size.height * BOTTOM_GLOW_RADIUS_FACTOR,
                )

                onDrawBehind {
                    drawRect(brush = topGlow)
                    drawRect(brush = bottomGlow)
                    drawPath(path = rim, color = colors.edge, style = rimStroke)
                }
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .padding(bottom = curveDepth),
        ) {
            val badgeMaxWidth = maxWidth * CUSTOMER_BADGE_MAX_WIDTH_FRACTION

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimens.topBarHeight)
                    .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingSmall),
            ) {
                OrderingToolbarIconButton(
                    imageVector = AppIcons.KeyboardArrowLeft,
                    contentDescription = stringResource(string.core_ui_action_back),
                    onClick = onBackClick,
                    colors = colors,
                )

                KyanMarqueeText(
                    text = title,
                    style = titleStyle,
                    fontWeight = FontWeight.Bold,
                    color = colors.title,
                    modifier = Modifier.weight(1f),
                )

                if (!customerName.isNullOrBlank()) {
                    ToolbarCustomerBadge(
                        customerName = customerName,
                        colors = colors,
                        maxWidth = badgeMaxWidth,
                    )
                }

                actions()
            }
        }
    }
}

/** Glass pill: a round avatar with the person icon, then the name (scrolls if it is too long). */
@Composable
private fun ToolbarCustomerBadge(
    customerName: String,
    colors: KyanToolbarColors,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val avatarSize = dimens.iconSizeSmall + dimens.paddingExtraSmall * 2

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        modifier = modifier
            .widthIn(max = maxWidth)
            .heightIn(min = dimens.minTouchTargetSize)
            .glass(colors = colors, shape = CircleShape, borderWidth = dimens.borderWidth)
            .padding(
                start = dimens.paddingExtraSmall,
                end = dimens.paddingSmall + dimens.paddingExtraSmall,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(avatarSize)
                .background(colors.buttonContent.copy(alpha = AVATAR_ALPHA), CircleShape),
        ) {
            Icon(
                imageVector = AppIcons.Person,
                contentDescription = null,
                tint = colors.buttonContent,
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
        }

        // fill = false: a short name keeps the pill small; a long one fills it and scrolls.
        KyanMarqueeText(
            text = customerName,
            style = typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.buttonContent,
            mode = KyanMarqueeMode.ScrollToEnd,
            initialDelayMillis = CUSTOMER_MARQUEE_INITIAL_DELAY_MS,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/** Round glass icon button with a small press-down animation. */
@Composable
fun OrderingToolbarIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: KyanToolbarColors = KyanToolbarDefaults.colors(),
) {
    val dimens = LocalAppDimensions.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) PRESSED_SCALE else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "ToolbarButtonPress",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dimens.minTouchTargetSize)
            // Read at draw time, so the animation doesn't recompose the button.
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .glass(colors = colors, shape = CircleShape, borderWidth = dimens.borderWidth)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = colors.buttonContent,
            modifier = Modifier.size(dimens.iconSizeSmall),
        )
    }
}

/**
 * Frosted-glass look on top of the toolbar gradient: the fill and the border are lit at the top
 * and fade towards the bottom. Built from the two existing button colors, so [KyanToolbarColors]
 * didn't have to change.
 */
private fun Modifier.glass(
    colors: KyanToolbarColors,
    shape: Shape,
    borderWidth: Dp,
): Modifier {
    val fill = colors.buttonContainer
    val border = colors.buttonBorder

    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(fill, fill.copy(alpha = fill.alpha * GLASS_FILL_BOTTOM_ALPHA_FACTOR)),
            ),
        )
        .border(
            width = borderWidth,
            brush = Brush.verticalGradient(
                listOf(border, border.copy(alpha = border.alpha * GLASS_BORDER_BOTTOM_ALPHA_FACTOR)),
            ),
            shape = shape,
        )
}

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun PreviewSurface(content: @Composable BoxScope.() -> Unit) {
    KyanTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            content = content,
        )
    }
}

@ThemePreviews
@Composable
private fun KyanToolbarPreview() {
    PreviewSurface {
        KyanToolbar(
            title = "کالا و سبد خرید",
            customerName = "علی رضایی",
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun KyanToolbarLongCustomerNamePreview() {
    PreviewSurface {
        KyanToolbar(
            title = "کالا و سبد خرید",
            customerName = "محمدحسین عبدالرحمان‌زاده شیرازی نیک‌نام",
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun KyanToolbarWithoutCustomerPreview() {
    PreviewSurface {
        KyanToolbar(
            title = "انتخاب مشتری",
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun KyanToolbarLtrPreview() {
    PreviewSurface {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            KyanToolbar(
                title = "Order & Cart",
                customerName = "Ali Rezaei",
                onBackClick = {},
            )
        }
    }
}
