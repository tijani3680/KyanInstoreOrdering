package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.R.string

// =============================================================================
// SHAPE
// =============================================================================

/**
 * لبه‌ی پایینی قوسی: وسط لبه به اندازه‌ی [curveDepth] بالاتر از کناره‌هاست.
 * (همان قوس هدر پروفایل؛ می‌توانید ProfileHeader هم از همین شکل استفاده کند.)
 */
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
            // نقطه‌ی کنترل دو برابر عمق است تا رأس منحنی دقیقاً به اندازه‌ی depth بالا بیاید
            quadraticTo(size.width / 2f, size.height - depth * 2f, 0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

// =============================================================================
// COLORS
// =============================================================================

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

// =============================================================================
// COMPONENT
// =============================================================================

/**
 * Compact, fully responsive top bar: [back button][title] ........ [actions].
 *
 * Style: brand gradient that extends behind the status bar, an arched bottom edge with a thin
 * light rim, a soft top sheen and frosted-glass rounded-square buttons. No circles.
 *
 * Responsive behavior:
 * - the background always spans the full width, while the content is centered and capped at
 *   [LocalAppDimensions.maxContentWidth] (tablets / foldables / landscape);
 * - horizontal padding tightens on very narrow screens;
 * - long titles scroll (marquee) instead of being cut;
 * - the status bar inset is handled inside the gradient.
 *
 * Layout direction is respected automatically (in RTL the back button sits on the right).
 * All sizes come from [LocalAppDimensions] and all text styles from [LocalAppTypography].
 *
 * @param title screen title.
 * @param onBackClick back button callback.
 * @param colors color set; defaults to the brand gradient with on-primary content.
 * @param titleStyle override to change the title text style per screen.
 * @param windowInsets pass WindowInsets(0, 0, 0, 0) if the parent already consumes status bar insets.
 * @param actions optional trailing content; use [OrderingToolbarIconButton] to match the style.
 */
@Composable
fun KyanToolbar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: KyanToolbarColors = KyanToolbarDefaults.colors(),
    titleStyle: TextStyle = LocalAppTypography.current.titleLarge,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val dimens = LocalAppDimensions.current

    // عمق قوس پایین؛ محتوا به همین اندازه از پایین فاصله می‌گیرد تا زیر قوس نرود
    val curveDepth = dimens.radiusMedium
    val shape = remember(curveDepth) { ArchBottomShape(curveDepth) }
    val rimWidth = dimens.borderWidth * 2

    // روی صفحه‌های خیلی باریک، فاصله‌ی افقی کمتر می‌شود
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val horizontalPadding = dimens.paddingSmall

    // ساختار دقیقاً مثل ProfileHeader: پس‌زمینه همیشه تمام عرض والد را می‌گیرد
    // و فقط محتوای داخلی وسط‌چین و محدود به maxContentWidth است.
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.background)
            // درخشش ملایم از بالا برای حس عمق
            .background(Brush.verticalGradient(listOf(colors.sheen, Color.Transparent)))
            // خط نور باریک روی لبه‌ی قوس
            .drawBehind {
                val depth = curveDepth.toPx()
                val rim = Path().apply {
                    moveTo(0f, size.height)
                    quadraticTo(size.width / 2f, size.height - depth * 2f, size.width, size.height)
                }
                drawPath(rim, color = colors.edge, style = Stroke(width = rimWidth.toPx()))
            },
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .padding(bottom = curveDepth),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimens.topBarHeight)
                    .padding(horizontal = horizontalPadding, vertical = dimens.paddingSmall),
            ) {
                OrderingToolbarIconButton(
                    imageVector = AppIcons.KeyboardArrowLeft,
                    // AppIcons.KeyboardArrowLeft must be the AutoMirrored variant so it points
                    // in the "back" direction in both LTR and RTL.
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

                actions()
            }
        }
    }
}

/** دکمه‌ی آیکونی مربع‌گرد با ظاهر شیشه‌ای؛ برای بازگشت و actionهای تولبار. */
@Composable
fun OrderingToolbarIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: KyanToolbarColors = KyanToolbarDefaults.colors(),
) {
    val dimens = LocalAppDimensions.current
    val shape = RoundedCornerShape(dimens.radiusMedium)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dimens.minTouchTargetSize)
            .clip(shape)
            .background(colors.buttonContainer)
            .border(BorderStroke(dimens.borderWidth, colors.buttonBorder), shape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = colors.buttonContent,
            modifier = Modifier.size(dimens.iconSizeSmall),
        )
    }
}

private val NARROW_WIDTH = 360.dp

// =============================================================================
// PREVIEWS
// =============================================================================

/** پس‌زمینه‌ی صفحه تا قوس پایین تولبار دیده شود. */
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

/** حالت ساده: فقط بازگشت و عنوان. */
@ThemePreviews
@Composable
private fun KyanToolbarPreview() {
    PreviewSurface {
        KyanToolbar(
            title = "انتخاب مشتری",
            onBackClick = {},
        )
    }
}

/** با دکمه‌ی عملیات در انتهای تولبار. */
@ThemePreviews
@Composable
private fun KyanToolbarWithActionPreview() {
    PreviewSurface {
        KyanToolbar(
            title = "انتخاب مشتری",
            onBackClick = {},
            actions = {
                OrderingToolbarIconButton(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    onClick = {},
                )
            },
        )
    }
}

/** عنوان خیلی بلند: marquee می‌شود و فضای دکمه‌ها حفظ می‌ماند. */
@ThemePreviews
@Composable
private fun KyanToolbarLongTitlePreview() {
    PreviewSurface {
        KyanToolbar(
            title = "انتخاب مشتری برای ثبت سفارش جدید در فروشگاه مرکزی",
            onBackClick = {},
            actions = {
                OrderingToolbarIconButton(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    onClick = {},
                )
            },
        )
    }
}

/** چیدمان چپ‌به‌راست: دکمه‌ی بازگشت در سمت چپ. */
@ThemePreviews
@Composable
private fun KyanToolbarLtrPreview() {
    PreviewSurface {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            KyanToolbar(
                title = "Select customer",
                onBackClick = {},
            )
        }
    }
}
