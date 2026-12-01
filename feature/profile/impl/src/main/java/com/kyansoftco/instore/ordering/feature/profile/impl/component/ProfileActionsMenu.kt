package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.profile.api.R

private const val MENU_GLASS_TOP_ALPHA = 0.24f
private const val MENU_GLASS_BOTTOM_ALPHA = 0.06f
private const val MENU_RIM_ALPHA = 0.65f
private const val MENU_ITEM_ICON_BG_ALPHA = 0.12f

// ضخامت خطوط آیکن منو نسبت به اندازه‌ی آیکن
private const val MENU_LINE_WIDTH_FRACTION = 0.104f

private const val TAG_MENU_BUTTON = "profile_menu_button"
private const val TAG_LOGOUT_ITEM = "profile_logout_menu_item"
private const val TAG_LOGOUT_PROGRESS = "profile_logout_progress"

/**
 * دکمه‌ی شیشه‌ای منو با آیکن متحرک و آیتم خروج.
 * در حین خروج، آیکن منو با یک اسپینر جایگزین می‌شود و منو باز نمی‌شود.
 */
@Composable
internal fun ProfileActionsMenu(
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    var menuExpanded by remember { mutableStateOf(false) }
    val glassColor = colorScheme.onPrimary

    Box(modifier = modifier) {
        Surface(
            onClick = { if (!isLoggingOut) menuExpanded = true },
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .size(dimens.minTouchTargetSize)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            glassColor.copy(alpha = MENU_GLASS_TOP_ALPHA),
                            glassColor.copy(alpha = MENU_GLASS_BOTTOM_ALPHA),
                        ),
                    ),
                    shape = CircleShape,
                )
                .border(
                    width = dimens.borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glassColor.copy(alpha = MENU_RIM_ALPHA),
                            glassColor.copy(alpha = MENU_GLASS_BOTTOM_ALPHA),
                            colorScheme.secondary.copy(alpha = MENU_RIM_ALPHA),
                        ),
                    ),
                    shape = CircleShape,
                )
                .testTag(TAG_MENU_BUTTON),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isLoggingOut) {
                    KyanCircularProgressIndicator(
                        modifier = Modifier
                            .size(dimens.iconSizeSmall)
                            .testTag(TAG_LOGOUT_PROGRESS),
                        color = glassColor,
                        strokeWidth = 2.dp,
                    )
                } else {
                    AnimatedMenuIcon(
                        isOpen = menuExpanded,
                        color = glassColor,
                        accentColor = colorScheme.secondary,
                        contentDescription = stringResource(R.string.feature_profile_api_menu_content_desc),
                        modifier = Modifier.size(dimens.iconSizeSmall),
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            offset = DpOffset(x = 0.dp, y = dimens.paddingSmall),
            shape = RoundedCornerShape(dimens.radiusLarge),
            containerColor = colorScheme.surface,
        ) {
            DropdownMenuItem(
                enabled = !isLoggingOut,
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = colorScheme.error.copy(alpha = MENU_ITEM_ICON_BG_ALPHA),
                                    shape = CircleShape,
                                )
                                .padding(dimens.paddingSmall),
                        ) {
                            Icon(
                                imageVector = AppIcons.Logout,
                                contentDescription = null,
                                tint = colorScheme.error,
                                modifier = Modifier.size(dimens.iconSizeSmall),
                            )
                        }
                        Text(
                            text = stringResource(R.string.feature_profile_api_logout),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colorScheme.onSurface,
                        )
                    }
                },
                onClick = {
                    menuExpanded = false
                    onLogoutClick()
                },
                modifier = Modifier.testTag(TAG_LOGOUT_ITEM),
            )
        }
    }
}

/** سه خط پلکانی (خط وسط با رنگ [accentColor]) که هنگام باز شدن منو نرم به ضربدر تبدیل می‌شوند. */
@Composable
internal fun AnimatedMenuIcon(
    isOpen: Boolean,
    color: Color,
    accentColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val openProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        label = "ProfileMenuIcon",
    )

    Canvas(
        modifier = modifier.semantics { this.contentDescription = contentDescription },
    ) {
        val width = size.width
        val height = size.height
        // ضخامت خط نسبت به اندازه‌ی آیکن (که خودش از dimens می‌آید)
        val strokeWidth = size.minDimension * MENU_LINE_WIDTH_FRACTION

        fun point(x: Float, y: Float) = Offset(width * x, height * y)

        // خط بالا و پایین: از حالت پلکانی (راست‌چین) به دو قطر ضربدر
        drawLine(
            color = color,
            start = lerp(point(0.05f, 0.2f), point(0.18f, 0.18f), openProgress),
            end = lerp(point(0.95f, 0.2f), point(0.82f, 0.82f), openProgress),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = lerp(point(0.25f, 0.8f), point(0.18f, 0.82f), openProgress),
            end = lerp(point(0.95f, 0.8f), point(0.82f, 0.18f), openProgress),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        // خط وسط محو می‌شود
        drawLine(
            color = accentColor,
            start = point(0.5f, 0.5f),
            end = point(0.95f, 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
            alpha = (1f - openProgress).coerceIn(0f, 1f),
        )
    }
}

@DevicePreviews
@Composable
private fun ProfileActionsMenuPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .background(kyanPrimaryGradientBrush())
                .padding(KyanTheme.dimens.paddingLarge),
        ) {
            ProfileActionsMenu(isLoggingOut = false, onLogoutClick = {})
        }
    }
}

@DevicePreviews
@Composable
private fun ProfileActionsMenuLoggingOutPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .background(kyanPrimaryGradientBrush())
                .padding(KyanTheme.dimens.paddingLarge),
        ) {
            ProfileActionsMenu(isLoggingOut = true, onLogoutClick = {})
        }
    }
}

@DevicePreviews
@Composable
private fun AnimatedMenuIconPreview() {
    val colorScheme = MaterialTheme.colorScheme
    KyanTheme {
        Row(
            modifier = Modifier
                .background(kyanPrimaryGradientBrush())
                .padding(KyanTheme.dimens.paddingLarge),
            horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
        ) {
            listOf(false, true).forEach { isOpen ->
                AnimatedMenuIcon(
                    isOpen = isOpen,
                    color = colorScheme.onPrimary,
                    accentColor = colorScheme.secondary,
                    contentDescription = "",
                    modifier = Modifier.size(KyanTheme.dimens.iconSizeSmall),
                )
            }
        }
    }
}
