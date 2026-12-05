package com.kyansoftco.instore.ordering.core.ui

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.R.string
import java.text.NumberFormat

// =============================================================================
// MODEL
// =============================================================================

/** A single step shown in [KyanStepIndicator]. Label is a string resource, never hardcoded text. */
@Immutable
data class StepItem(
    val id: Int,
    @param:StringRes val labelRes: Int,
)

private enum class StepStatus { Completed, Active, Pending }

// =============================================================================
// COLORS
// =============================================================================

@Immutable
data class StepIndicatorColors(
    val activeContainer: Color,
    val activeContent: Color,
    val activeHalo: Color,
    val completedContainer: Color,
    val completedContent: Color,
    val inactiveBorder: Color,
    val inactiveContent: Color,
    val activeLabel: Color,
    val completedLabel: Color,
    val inactiveLabel: Color,
    val connectorCompleted: Color,
    val connectorPending: Color,
)

object StepIndicatorDefaults {
    val steps = listOf(
        StepItem(id = 1, labelRes = string.core_ui_preview_step_customer),
        StepItem(id = 2, labelRes = string.core_ui_step_items_and_cart),
        StepItem(id = 3, labelRes = string.core_ui_step_finalize),
    )

    @Composable
    fun colors(
        activeContainer: Color = MaterialTheme.colorScheme.secondary,
        activeContent: Color = MaterialTheme.colorScheme.onSecondary,
        activeHalo: Color = activeContainer.copy(alpha = 0.18f),
        completedContainer: Color = MaterialTheme.colorScheme.primary,
        completedContent: Color = MaterialTheme.colorScheme.onPrimary,
        inactiveBorder: Color = MaterialTheme.colorScheme.outlineVariant,
        inactiveContent: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        activeLabel: Color = MaterialTheme.colorScheme.onSurface,
        completedLabel: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        inactiveLabel: Color = MaterialTheme.colorScheme.outline,
        connectorCompleted: Color = MaterialTheme.colorScheme.primary,
        connectorPending: Color = MaterialTheme.colorScheme.outlineVariant,
    ) = StepIndicatorColors(
        activeContainer = activeContainer,
        activeContent = activeContent,
        activeHalo = activeHalo,
        completedContainer = completedContainer,
        completedContent = completedContent,
        inactiveBorder = inactiveBorder,
        inactiveContent = inactiveContent,
        activeLabel = activeLabel,
        completedLabel = completedLabel,
        inactiveLabel = inactiveLabel,
        connectorCompleted = connectorCompleted,
        connectorPending = connectorPending,
    )
}

// =============================================================================
// COMPONENT
// =============================================================================

/**
 * Modern, fully responsive horizontal step indicator.
 *
 * Layout: every step takes an equal share of the width (weight = 1). Each step is a column:
 * a track row (connector - circle - connector) with the label centered underneath. Because the
 * label sits *below* the circle, the component never overflows on narrow screens; long labels
 * wrap to two lines and then ellipsize.
 *
 * Visuals: glossy circles with a soft colored glow, a gently breathing halo on the active step,
 * a dotted track for pending connectors and a gradient flowing into the active step.
 *
 * Layout direction (RTL/LTR) is respected automatically: the first step sits at the start edge.
 * All sizes come from [LocalAppDimensions] and all text styles from [LocalAppTypography].
 *
 * @param steps ordered list of steps (empty list renders nothing).
 * @param currentStepIndex zero-based index of the active step (coerced into the valid range).
 * @param colors color set; defaults to the Material color scheme.
 */
@Composable
fun KyanStepIndicator(
    steps: List<StepItem> = StepIndicatorDefaults.steps,
    currentStepIndex: Int,
    modifier: Modifier = Modifier,
    colors: StepIndicatorColors = StepIndicatorDefaults.colors(),
) {
    if (steps.isEmpty()) return

    val activeIndex = currentStepIndex.coerceIn(0, steps.lastIndex)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        steps.forEachIndexed { index, step ->
            val status = when {
                index < activeIndex -> StepStatus.Completed
                index == activeIndex -> StepStatus.Active
                else -> StepStatus.Pending
            }

            StepItemColumn(
                number = index + 1,
                total = steps.size,
                label = stringResource(step.labelRes),
                status = status,
                hasLeadingConnector = index > 0,
                hasTrailingConnector = index < steps.lastIndex,
                // The connector that arrives at this step is filled once we've reached it.
                leadingFilled = index <= activeIndex,
                // The connector that leaves this step is filled once we've moved past it.
                trailingFilled = index < activeIndex,
                colors = colors,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

@Composable
private fun StepItemColumn(
    number: Int,
    total: Int,
    label: String,
    status: StepStatus,
    hasLeadingConnector: Boolean,
    hasTrailingConnector: Boolean,
    leadingFilled: Boolean,
    trailingFilled: Boolean,
    colors: StepIndicatorColors,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val formattedNumber = rememberLocalizedNumber(number)
    val a11yDescription = stringResource(string.core_ui_step_indicator_a11y, number, total, label)

    val labelColor by animateColorAsState(
        targetValue = when (status) {
            StepStatus.Active -> colors.activeLabel
            StepStatus.Completed -> colors.completedLabel
            StepStatus.Pending -> colors.inactiveLabel
        },
        animationSpec = tween(durationMillis = 300),
        label = "stepLabelColor",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall / 2),
        modifier = modifier.clearAndSetSemantics { contentDescription = a11yDescription },
    ) {
        // Track: connector — circle — connector (connectors always take the remaining space).
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepConnectorHalf(
                visible = hasLeadingConnector,
                filled = leadingFilled,
                // Only the line that arrives at the active step blends into the active color.
                blendToActive = status == StepStatus.Active,
                colors = colors,
            )
            StepCircle(
                formattedNumber = formattedNumber,
                status = status,
                colors = colors,
            )
            StepConnectorHalf(
                visible = hasTrailingConnector,
                filled = trailingFilled,
                blendToActive = false,
                colors = colors,
            )
        }

        Text(
            text = label,
            style = typography.labelMedium,
            fontWeight = if (status == StepStatus.Active) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = dimens.paddingSmall / 2),
        )
    }
}

@Composable
private fun StepCircle(
    formattedNumber: String,
    status: StepStatus,
    colors: StepIndicatorColors,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorSpec = tween<Color>(durationMillis = 300)

    val container by animateColorAsState(
        targetValue = when (status) {
            StepStatus.Active -> colors.activeContainer
            StepStatus.Completed -> colors.completedContainer
            StepStatus.Pending -> Color.Transparent
        },
        animationSpec = colorSpec,
        label = "stepContainer",
    )
    val content by animateColorAsState(
        targetValue = when (status) {
            StepStatus.Active -> colors.activeContent
            StepStatus.Completed -> colors.completedContent
            StepStatus.Pending -> colors.inactiveContent
        },
        animationSpec = colorSpec,
        label = "stepContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (status == StepStatus.Pending) colors.inactiveBorder else Color.Transparent,
        animationSpec = colorSpec,
        label = "stepBorder",
    )
    val haloAlpha by animateFloatAsState(
        targetValue = if (status == StepStatus.Active) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "stepHalo",
    )
    val sheenAlpha by animateFloatAsState(
        targetValue = if (status == StepStatus.Pending) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "stepSheen",
    )
    val glow by animateDpAsState(
        targetValue = if (status == StepStatus.Active) dimens.paddingSmall else 0.dp,
        animationSpec = tween(durationMillis = 350),
        label = "stepGlow",
    )
    val scale by animateFloatAsState(
        targetValue = if (status == StepStatus.Active) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "stepScale",
    )

    // Fixed-size outer box (circle + halo room) so every step keeps the same height.
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(dimens.stepIndicatorCircleSize + dimens.paddingSmall * 2),
    ) {
        // Breathing halo behind the active step (only runs while the step is active).
        if (haloAlpha > 0f) {
            BreathingHalo(
                color = colors.activeHalo,
                visibility = haloAlpha,
                modifier = Modifier.matchParentSize(),
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(dimens.stepIndicatorCircleSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                // Soft colored glow under the active circle.
                .shadow(
                    elevation = glow,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = colors.activeContainer,
                    spotColor = colors.activeContainer,
                )
                .clip(CircleShape)
                .background(container)
                // Glossy top-down highlight, gives the filled circles depth.
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.22f * sheenAlpha),
                            Color.Transparent,
                        ),
                    ),
                )
                .border(BorderStroke(dimens.borderWidth, borderColor), CircleShape),
        ) {
            Crossfade(
                targetState = status == StepStatus.Completed,
                animationSpec = tween(durationMillis = 250),
                label = "stepCircleContent",
            ) { isCompleted ->
                if (isCompleted) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null, // described by the parent's semantics
                        tint = content,
                        modifier = Modifier.size(dimens.stepIndicatorCheckIconSize),
                    )
                } else {
                    Text(
                        text = formattedNumber,
                        style = typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = content,
                    )
                }
            }
        }
    }
}

/** A halo that slowly scales and fades, like a soft heartbeat. */
@Composable
private fun BreathingHalo(
    color: Color,
    visibility: Float,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "haloBreath")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloPulse",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = 0.92f + 0.12f * pulse
                scaleX = s
                scaleY = s
                alpha = visibility * (1f - 0.35f * pulse)
            }
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * One half of the line that links two circles.
 * - Pending part: a dotted line (rounded dots).
 * - Filled part: a solid rounded line that animates from the start edge (flips in RTL).
 * - [blendToActive]: the filled line fades from the completed color into the active color.
 */
@Composable
private fun RowScope.StepConnectorHalf(
    visible: Boolean,
    filled: Boolean,
    blendToActive: Boolean,
    colors: StepIndicatorColors,
) {
    val dimens = LocalAppDimensions.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val progress by animateFloatAsState(
        targetValue = if (filled) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "connectorProgress",
    )

    val fillBrush = remember(blendToActive, isRtl, colors) {
        if (blendToActive) {
            val gradient = listOf(colors.connectorCompleted, colors.activeContainer)
            // Horizontal gradients are always left→right, so flip them for RTL.
            Brush.horizontalGradient(if (isRtl) gradient.reversed() else gradient)
        } else {
            Brush.horizontalGradient(listOf(colors.connectorCompleted, colors.connectorCompleted))
        }
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .height(dimens.borderWidth * 2)
            .then(
                if (visible) {
                    Modifier.drawBehind {
                        val thickness = size.height
                        drawLine(
                            color = colors.connectorPending,
                            start = Offset(thickness / 2, center.y),
                            end = Offset(size.width - thickness / 2, center.y),
                            strokeWidth = thickness,
                            cap = StrokeCap.Round,
                            // Zero-length dashes + round caps = a row of dots.
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(0f, thickness * 2.2f),
                            ),
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        if (visible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(fillBrush),
            )
        }
    }
}

@Composable
private fun rememberLocalizedNumber(number: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) { NumberFormat.getInstance(locale) }
    return remember(formatter, number) { formatter.format(number) }
}

// =============================================================================
// PREVIEWS
// =============================================================================

private val PreviewSteps = listOf(
    StepItem(id = 1, labelRes = string.core_ui_preview_step_customer),
    StepItem(id = 2, labelRes = string.core_ui_preview_step_items_and_cart),
    StepItem(id = 3, labelRes = string.core_ui_preview_step_finalize),
)

/** مرحله‌ی اول فعال: دو مرحله‌ی بعدی در حالت pending. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorFirstStepPreview() {
    KyanTheme {
        KyanStepIndicator(
            steps = PreviewSteps,
            currentStepIndex = 0,
        )
    }
}

/** مرحله‌ی میانی فعال: مرحله‌ی اول تیک‌خورده و کانکتور اول رنگی. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorMiddleStepPreview() {
    KyanTheme {
        KyanStepIndicator(
            steps = PreviewSteps,
            currentStepIndex = 1,
        )
    }
}

/** مرحله‌ی آخر فعال: دو مرحله‌ی قبلی تیک‌خورده. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorLastStepPreview() {
    KyanTheme {
        KyanStepIndicator(
            steps = PreviewSteps,
            currentStepIndex = 2,
        )
    }
}

/** ایندکس خارج از محدوده: به آخرین مرحله coerce می‌شود. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorOutOfRangePreview() {
    KyanTheme {
        KyanStepIndicator(
            steps = PreviewSteps,
            currentStepIndex = 10,
        )
    }
}

/** عرض کم: لیبل‌ها زیر دایره‌ها در چند خط می‌شکنند و چیدمان سرریز نمی‌کند. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorNarrowPreview() {
    KyanTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KyanStepIndicator(
                modifier = Modifier.width(240.dp),
                steps = PreviewSteps,
                currentStepIndex = 1,
            )
        }
    }
}

/** چیدمان راست‌به‌چپ: مرحله‌ی اول در لبه‌ی راست و پیشرفت از راست به چپ. */
@ThemePreviews
@Composable
private fun KyanStepIndicatorRtlPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            KyanStepIndicator(
                steps = PreviewSteps,
                currentStepIndex = 1,
            )
        }
    }
}
