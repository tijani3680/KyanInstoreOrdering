package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.modifier.detectSecretMultiClick
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

/**
 * How many times a too-long title scrolls before it rests. The default of basicMarquee is 3;
 * this keeps it scrolling for as long as the footer is on screen. Lower it to make it stop.
 */

data class KioskFooterItem(
    val title: String,
    val icon: ImageVector? = null,
    val onClick: () -> Unit = {},
    val enabled: Boolean = false,
    // آیتمی که ۵ کلیک مخفی روی آن، Inspector را باز می‌کند
    val isSecretTrigger: Boolean = false,
)

/**
 * Footer with one cell per item. A title that fits stays centered and still; a title that is
 * wider than its cell scrolls (marquee) so it can be read completely.
 */
@Composable
fun KyanFooterBar(
    items: List<KioskFooterItem>,
    onInspectorTriggered: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.minTouchTargetSize)
            .background(colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            // فقط یک مودیفایر کلیک روی هر Box: یا secret یا clickable معمولی
            val clickModifier = if (item.isSecretTrigger) {
                Modifier.detectSecretMultiClick(
                    requiredClicks = 5,
                    timeWindowMillis = 3000L,
                    onSecretTriggered = onInspectorTriggered,
                )
            } else {
                Modifier.clickable(
                    enabled = item.enabled,
                    onClick = item.onClick,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(clickModifier),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    item.icon?.let { icon ->
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(dimens.iconSizeExtraSmall),
                        )
                        Spacer(modifier = Modifier.width(dimens.paddingExtraSmall))
                    }

                    KyanMarqueeText(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (index < items.lastIndex) {
                Box(
                    modifier = Modifier
                        .size(width = 1.dp, height = 20.dp)
                        .background(colorScheme.onSurfaceVariant.copy(alpha = 0.3f)),
                )
            }
        }
    }
}
