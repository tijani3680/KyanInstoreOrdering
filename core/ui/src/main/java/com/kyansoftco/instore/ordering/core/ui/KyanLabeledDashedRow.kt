package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.kyansoftco.instore.ordering.core.designsystem.component.DashedDivider
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * A reusable UI row component that displays a label on the right (RTL),
 * a dashed leader line in the middle, and custom value content on the left.
 *
 * @param label The label text (e.g., "شناسه تراکنش", "مبلغ قابل پرداخت").
 * @param modifier Row layout modifier.
 * @param labelStyle Optional style override for the label; falls back to the default look when null.
 * @param valueContent Custom Composable content for the left side (e.g., Text, KioskPriceText).
 */
@Composable
fun KyanLabeledDashedRow(
    label: String,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle? = null,
    valueContent: @Composable () -> Unit,
) {
    val dimens = KyanTheme.dimens

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Label (Right side in RTL)
        Text(
            text = label,
            style = labelStyle ?: KyanTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            ),
        )

        // Middle Dashed Divider
        DashedDivider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimens.paddingSmall),
        )

        // Value Content (Left side in RTL)
        valueContent()
    }
}

/**
 * Convenience overload for simple String values.
 */
@Composable
fun KyanLabeledDashedRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle? = null,
) {
    KyanLabeledDashedRow(
        label = label,
        modifier = modifier,
        labelStyle = labelStyle,
    ) {
        Text(
            text = value,
            style = KyanTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        )
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KioskLabeledDashedRowPreview() {
    KyanTheme {
        KyanLabeledDashedRow(
            label = "شناسه تراکنش",
            value = "21212121",
            modifier = Modifier.padding(KyanTheme.dimens.paddingMedium),
        )
    }
}
