package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.profile.api.R

/** عنوان بخش سفارش‌ها + نشان تعداد؛ راهنما فقط وقتی سفارشی وجود دارد نمایش داده می‌شود. */
@Composable
internal fun OrdersSectionHeader(
    orderCount: Int,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val hasOrders = orderCount > 0

    val badgeContainerColor by animateColorAsState(
        targetValue = if (hasOrders) {
            colorScheme.primaryContainer
        } else {
            colorScheme.surfaceContainerHigh
        },
        label = "OrderBadgeContainerColor",
    )
    val badgeContentColor by animateColorAsState(
        targetValue = if (hasOrders) {
            colorScheme.onPrimaryContainer
        } else {
            colorScheme.onSurfaceVariant
        },
        label = "OrderBadgeContentColor",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            KyanMarqueeText(
                text = stringResource(R.string.feature_profile_api_orders_section_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = colorScheme.onSurface,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = dimens.paddingSmall),
            )

            Surface(
                shape = CircleShape,
                color = badgeContainerColor,
            ) {
                Text(
                    text = pluralStringResource(
                        id = R.plurals.feature_profile_api_orders_count,
                        count = orderCount,
                        orderCount,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = badgeContentColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingExtraSmall,
                    ),
                )
            }
        }

        if (hasOrders) {
            Text(
                text = stringResource(R.string.feature_profile_api_orders_section_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@DevicePreviews
@Composable
private fun OrdersSectionHeaderPreview() {
    KyanTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(KyanTheme.dimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingLarge),
        ) {
            OrdersSectionHeader(orderCount = 0)
            OrdersSectionHeader(orderCount = 3)
        }
    }
}
