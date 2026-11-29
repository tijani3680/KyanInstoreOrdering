package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

private val BarcodeIconSize = 14.dp
private val BarcodeIconSpacing = 4.dp

private const val BARCODE_CONTENT_ALPHA = 0.7f
private const val BARCODE_ICON_ALPHA = 0.6f

/** Barcode text with a small leading icon, no background. */
@Composable
fun KyanBarcodeTag(
    barcode: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier.padding(vertical = KyanTheme.dimens.paddingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BarcodeIconSpacing),
    ) {
        Icon(
            imageVector = AppIcons.QrCodeScanner,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant.copy(alpha = BARCODE_ICON_ALPHA),
            modifier = Modifier.size(BarcodeIconSize),
        )

        KyanMarqueeText(
            text = barcode,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
            color = colorScheme.onSurfaceVariant.copy(alpha = BARCODE_CONTENT_ALPHA),
        )
    }
}
