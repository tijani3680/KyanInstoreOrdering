package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.KioskScreenPreviews

private const val CONTAINER_ALPHA = 0.6f

/** Negative z-index so the indicator is drawn behind the tab labels. */
private const val INDICATOR_Z_INDEX = -1f

/**
 * @param titles Each pair is (label, badge count).
 */
@Composable
internal fun InspectorTabRow(
    titles: List<Pair<String, Int>>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.tabRowCornerRadius),
        color = colorScheme.surfaceContainerHigh.copy(alpha = CONTAINER_ALPHA),
    ) {
        TabRow(
            selectedTabIndex = selectedIndex,
            containerColor = Color.Transparent,
            contentColor = colorScheme.primary,
            indicator = { tabPositions ->
                tabPositions.getOrNull(selectedIndex)?.let { position ->
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(position)
                            .fillMaxSize()
                            .padding(dimens.paddingExtraSmall)
                            .zIndex(INDICATOR_Z_INDEX)
                            .background(
                                color = colorScheme.surface,
                                shape = RoundedCornerShape(dimens.tabIndicatorCornerRadius),
                            ),
                    )
                }
            },
            divider = {},
        ) {
            titles.forEachIndexed { index, (title, count) ->
                InspectorTab(
                    title = title,
                    count = count,
                    isSelected = index == selectedIndex,
                    onClick = { onTabSelected(index) },
                )
            }
        }
    }
}

@Composable
private fun InspectorTab(
    title: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    val textColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
        label = "InspectorTabTextColor",
    )

    Tab(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.clip(RoundedCornerShape(dimens.tabIndicatorCornerRadius)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                space = dimens.paddingSmall,
                alignment = Alignment.CenterHorizontally,
            ),
            // Padding lives inside the Tab so the whole area is tappable and ripples.
            modifier = Modifier.padding(vertical = dimens.paddingSmall + dimens.paddingExtraSmall),
        ) {
            Text(
                text = title,
                style = KyanTheme.typography.bodySmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
            )
            InspectorCountBadge(count = count, isSelected = isSelected)
        }
    }
}

@Composable
private fun InspectorCountBadge(
    count: Int,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Badge(
        modifier = modifier,
        containerColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainerHighest,
        contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = count.toString(),
            style = KyanTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = KyanTheme.dimens.badgeContentPadding),
        )
    }
}

// =============================================================================
// PREVIEW
// =============================================================================

@KioskScreenPreviews
@Composable
private fun InspectorTabRowPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            InspectorTabRow(
                titles = listOf("Network Logs" to 12, "Crash Logs" to 3),
                selectedIndex = 0,
                onTabSelected = {},
                modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
            )
        }
    }
}
