package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * A simple close icon button (✕) with no background or border.
 *
 * @param onClick Action performed when the button is clicked.
 * @param modifier Custom modifier for positioning and sizing.
 * @param contentDescription Accessibility label (e.g. "بستن"). Pass a localized string so
 * screen readers can announce the button; null leaves it unlabeled.
 * @param tint Icon color.
 */
@Composable
fun CloseIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val dimens = KyanTheme.dimens

    IconButton(
        onClick = onClick,
        modifier = modifier.size(dimens.minTouchTargetSize),
    ) {
        Icon(
            imageVector = AppIcons.Close,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(dimens.iconSizeMedium),
        )
    }
}

// =============================================================================
// PREVIEW
// =============================================================================

@ThemePreviews
@Composable
private fun CloseIconButtonPreview() {
    KyanTheme {
        CloseIconButton(
            onClick = {},
            contentDescription = "بستن",
        )
    }
}
