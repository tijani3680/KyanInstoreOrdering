package com.kyansoftco.instore.ordering.feature.profile.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.CustomOrderStepType
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.WorkerDailyOrder
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.ProfilePreviewOrders
import com.kyansoftco.instore.ordering.feature.profile.api.R

private data class OrderStatusVisuals(
    val badgeContainerColor: Color,
    val badgeTextColor: Color,
    val badgeLabel: String,
    val cardBorder: BorderStroke? = null,
)

@Composable
internal fun OrderSummaryCard(
    order: WorkerDailyOrder,
    expanded: Boolean,
    onExpandToggle: () -> Unit,
    onClick: () -> Unit,
    onEditClick: (CustomerInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = KyanTheme.extendedColors
    val shape = RoundedCornerShape(dimens.radiusExtraLarge)

    val isEditable = order.customOrderStepType == CustomOrderStepType.BOOKED
    val metaInfo = rememberOrderMetaInfo(order)
    val lastChangeDate = remember(order.lastWorkerChangeDateTime, order.orderDate) {
        resolveOrderDateText(
            lastWorkerChangeDateTime = order.lastWorkerChangeDateTime,
            fallbackOrderDate = order.orderDate,
        )
    }

    // رنگ هر وضعیت با کارت وضعیت صفحه‌ی جزئیات سفارش یکی است.
    val statusVisuals = when (order.customOrderStepType) {
        CustomOrderStepType.BOOKED -> OrderStatusVisuals(
            badgeContainerColor = extendedColors.messageWarning.container,
            badgeTextColor = extendedColors.messageWarning.onContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_booked),
            cardBorder = BorderStroke(
                width = 1.dp,
                color = extendedColors.messageWarning.accent,
            ),
        )

        CustomOrderStepType.PAYING -> OrderStatusVisuals(
            badgeContainerColor = extendedColors.messageInfo.container,
            badgeTextColor = extendedColors.messageInfo.onContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_paying),
            cardBorder = null,
        )

        CustomOrderStepType.FULFILLED -> OrderStatusVisuals(
            badgeContainerColor = extendedColors.messageSuccess.container,
            badgeTextColor = extendedColors.messageSuccess.onContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_fulfilled),
            cardBorder = null,
        )

        CustomOrderStepType.CANCELED -> OrderStatusVisuals(
            badgeContainerColor = extendedColors.messageError.container,
            badgeTextColor = extendedColors.messageError.onContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_canceled),
            cardBorder = null,
        )

        else -> OrderStatusVisuals(
            badgeContainerColor = colorScheme.error,
            badgeTextColor = colorScheme.onErrorContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_mismatch),
            cardBorder = BorderStroke(
                width = 1.dp,
                color = colorScheme.error,
            ),
        )
    }

    KyanElevatedCard(
        onClick = onExpandToggle,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface,
            contentColor = colorScheme.onSurface,
        ),
        border = statusVisuals.cardBorder,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingMedium,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = dimens.paddingSmall),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                ) {
                    KyanMarqueeText(
                        text = order.customerInfo.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color(0xFF0F254A),
                    )

                    KyanMarqueeText(
                        text = metaInfo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )

                    if (lastChangeDate.isNotBlank()) {
                        KyanMarqueeText(
                            text = lastChangeDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                ) {
                    KyanPriceText(
                        price = order.totalPrice,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        priceColor = Color(0xFF0F254A),
                        currencyColor = Color(0xFF0F254A),
                    )

                    Surface(
                        shape = CircleShape,
                        color = statusVisuals.badgeContainerColor,
                    ) {
                        Text(
                            text = statusVisuals.badgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = statusVisuals.badgeTextColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(
                                horizontal = dimens.paddingMedium,
                                vertical = dimens.paddingExtraSmall,
                            ),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.paddingMedium)
                            .height(1.dp)
                            .background(colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    )

                    OrderActionsBar(
                        isEditable = isEditable,
                        onViewClick = onClick,
                        onEditClick = {
                            onEditClick(order.customerInfo)
                        },
                    )
                }
            }
        }
    }
}

private fun resolveOrderDateText(lastWorkerChangeDateTime: String, fallbackOrderDate: String): String {
    val primary = JalaliCalendarConverter.formatIsoToJalaliDateTime(lastWorkerChangeDateTime)
    if (primary.isNotBlank()) return primary

    val fallback = JalaliCalendarConverter.formatIsoToJalaliDateTime(fallbackOrderDate)
    if (fallback.isNotBlank()) return fallback

    return lastWorkerChangeDateTime.ifBlank { fallbackOrderDate }
}

@Composable
private fun OrderActionsBar(isEditable: Boolean, onViewClick: () -> Unit, onEditClick: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall,
            ),
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isEditable) {
            KyanButton(
                onClick = onEditClick,
                modifier = Modifier.weight(1f),
                container = KyanButtonDefaults.orangeGradient(),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_edit)) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.EditActionIcon,
                        contentDescription = null,
                    )
                },
            )

            KyanOutlinedButton(
                onClick = onViewClick,
                modifier = Modifier.weight(1f),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_view)) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.ViewActionIcon,
                        contentDescription = null,
                    )
                },
            )
        } else {
            KyanButton(
                onClick = onViewClick,
                modifier = Modifier.fillMaxWidth(),
                container = KyanButtonDefaults.navyGradient(),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_view)) },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.ViewActionIcon,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

@Composable
private fun ActionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@DevicePreviews
@Composable
private fun OrderSummaryCardPreview() {
    KyanTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(KyanTheme.dimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingMedium),
        ) {
            ProfilePreviewOrders.forEach { order ->
                OrderSummaryCard(
                    order = order,
                    expanded = false,
                    onExpandToggle = {},
                    onClick = {},
                    onEditClick = {},
                )
            }
        }
    }
}
