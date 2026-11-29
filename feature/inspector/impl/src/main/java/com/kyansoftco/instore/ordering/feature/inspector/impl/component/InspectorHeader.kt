package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.KioskScreenPreviews

@Composable
internal fun InspectorHeader(
    onBackClick: () -> Unit,
    onDeleteAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colorScheme = MaterialTheme.colorScheme

    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // سمت راست: منوی سه نقطه با استایل مدرن‌تر
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(dimens.minTouchTargetSize)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainerHigh),
                ) {
                    Icon(
                        imageVector = AppIcons.MoreVert,
                        contentDescription = "More options",
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(dimens.iconSizeMedium),
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    offset = DpOffset(x = 0.dp, y = 6.dp),
                    modifier = Modifier
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp))
                        .background(
                            color = colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(20.dp),
                        )
                        .border(
                            width = 1.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(20.dp),
                        ),
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "حذف کل لاگ‌ها",
                                style = typography.labelLarge,
                                color = colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = null,
                                tint = colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        contentPadding = MenuDefaults.DropdownMenuItemContentPadding,
                        onClick = {
                            menuExpanded = false
                            onDeleteAllClick()
                        },
                    )
                }
            }
        }

        // سمت چپ: دکمه بستن (Close) با ساختار PillButton
        CloseIconButton(onClick = onBackClick)
    }
}

// =============================================================================
// PREVIEW
// =============================================================================

@KioskScreenPreviews
@Composable
private fun InspectorHeaderPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            InspectorHeader(
                onBackClick = {},
                onDeleteAllClick = {},
            )
        }
    }
}
