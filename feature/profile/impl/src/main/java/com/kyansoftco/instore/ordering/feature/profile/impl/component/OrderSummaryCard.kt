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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.kyansoftco.instore.ordering.core.model.OrderHistoryModel
import com.kyansoftco.instore.ordering.core.model.OrderStatus
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.ProfilePreviewOrders
import com.kyansoftco.instore.ordering.feature.profile.api.R

private data class OrderStatusVisuals(
    val badgeContainerColor: Color,
    val badgeTextColor: Color,
    val badgeLabel: String,
    val cardBorder: BorderStroke? = null,
)

/**
 * کارت خلاصه‌ی یک سفارش: نام مشتری، اطلاعات جانبی، مبلغ و نشان وضعیت.
 *
 * با کلیک روی کارت، نوار عملیات (با انیمیشن) باز می‌شود و با کلیک دوباره روی کارت بسته می‌شود:
 * - وضعیت «در انتظار پرداخت»: دکمه‌های «ویرایش» و «مشاهده»
 * - سایر وضعیت‌ها: فقط دکمه‌ی «مشاهده»
 *
 * @param onClick عملیات مشاهده‌ی سفارش (فقط با دکمه‌ی «مشاهده» اجرا می‌شود)
 * @param onEditClick عملیات ویرایش سفارش (فقط برای وضعیت «در انتظار پرداخت» در دسترس است)
 */
@Composable
internal fun OrderSummaryCard(
    order: OrderHistoryModel,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(dimens.radiusExtraLarge)

    var expanded by rememberSaveable { mutableStateOf(false) }
    val isEditable = order.orderStatus == OrderStatus.PENDING_PAYMENT
    val metaInfo = rememberOrderMetaInfo(order)

    val statusVisuals = when (order.orderStatus) {
        OrderStatus.PENDING_PAYMENT -> OrderStatusVisuals(
            badgeContainerColor = colorScheme.secondaryContainer,
            badgeTextColor = colorScheme.onSecondaryContainer,
            badgeLabel = stringResource(R.string.feature_profile_api_status_pending_payment),
            cardBorder = BorderStroke(
                width = 1.dp,
                color = colorScheme.secondary,
            ),
        )

        OrderStatus.PAYING -> OrderStatusVisuals(
            badgeContainerColor = Color(0xFF0A74B8),
            badgeTextColor = Color.White,
            badgeLabel = stringResource(R.string.feature_profile_api_status_paying),
            cardBorder = null,
        )

        OrderStatus.PAID -> OrderStatusVisuals(
            badgeContainerColor = Color(0xFF0F254A),
            badgeTextColor = Color.White,
            badgeLabel = stringResource(R.string.feature_profile_api_status_paid),
            cardBorder = null,
        )
    }

    KyanElevatedCard(
        onClick = { expanded = !expanded },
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
                // ستون راست (در RTL): نام مشتری + اطلاعات جانبی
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
                }

                // ستون چپ (در RTL): قیمت + بج وضعیت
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

            // نوار عملیات: فقط بعد از کلیک روی کارت باز می‌شود
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // جداکننده‌ی ظریف بین اطلاعات و نوار عملیات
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
                        onEditClick = onEditClick,
                    )
                }
            }
        }
    }
}

/**
 * نوار عملیات پایین کارت (با استفاده از کامپوننت‌های دکمه‌ی دیزاین‌سیستم).
 * - قابل ویرایش: «ویرایش» (دکمه‌ی اصلی، نارنجی) + «مشاهده» (دکمه‌ی خطی)، هر دو با عرض برابر
 * - فقط نمایش: «مشاهده» با عرض کامل
 */
@Composable
private fun OrderActionsBar(
    isEditable: Boolean,
    onViewClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            // دکمه‌ی اصلی: ویرایش (هم‌رنگ با کادر کارت در انتظار پرداخت)
            KyanButton(
                onClick = onEditClick,
                modifier = Modifier.weight(1f),
                container = KyanButtonDefaults.orangeGradient(),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_edit)) },
                leadingIcon = { Icon(imageVector = AppIcons.EditActionIcon, contentDescription = null) },
            )

            // دکمه‌ی ثانویه: مشاهده
            KyanOutlinedButton(
                onClick = onViewClick,
                modifier = Modifier.weight(1f),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_view)) },
                leadingIcon = { Icon(imageVector = AppIcons.ViewActionIcon, contentDescription = null) },
            )
        } else {
            // فقط نمایش: یک دکمه‌ی تمام‌عرض
            KyanButton(
                onClick = onViewClick,
                modifier = Modifier.fillMaxWidth(),
                container = KyanButtonDefaults.navyGradient(),
                text = { ActionLabel(stringResource(R.string.feature_profile_api_action_view)) },
                leadingIcon = { Icon(imageVector = AppIcons.ViewActionIcon, contentDescription = null) },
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
                    onClick = {},
                    onEditClick = {},
                )
            }
        }
    }
}
