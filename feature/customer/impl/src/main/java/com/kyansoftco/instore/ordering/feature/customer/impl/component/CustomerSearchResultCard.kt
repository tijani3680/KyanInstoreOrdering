package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedDigitsTransformation
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedNumberFormat

private const val AVATAR_CONTAINER_ALPHA = 0.12f
private const val INFO_TILE_ALPHA = 0.45f

// =============================================================================
// COMPONENT
// =============================================================================

/**
 * کارت نمایش نتیجه‌ی جستجوی مشتری با قابلیت انتخاب و لغو انتخاب با کلیک مجدد.
 *
 * - وقتی [isSelected] برابر `true` باشد، کارت در حالت انتخاب‌شده نمایش داده می‌شود.
 * - با کلیک روی کارت، [onToggleSelect] فراخوانی می‌شود تا وضعیت بین انتخاب و عدم انتخاب جابه‌جا شود.
 * - در حالت انتخاب‌نشده (`isSelected == false`)، دکمه‌ی ادامه‌ی جریان در صفحه‌ی والد غیرفعال می‌ماند.
 */
@Composable
fun CustomerSearchResultCard(
    customer: CustomerInfo,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(dimens.radiusExtraLarge)

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.outlineVariant,
        label = "CustomerResultCardBorderColor",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.surface else colorScheme.surfaceContainerLow,
        label = "CustomerResultCardContainerColor",
    )
    val badgeContainerColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.surfaceContainerHigh,
        label = "CustomerResultBadgeContainerColor",
    )
    val badgeContentColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
        label = "CustomerResultBadgeContentColor",
    )

    val numberFormat = rememberLocalizedNumberFormat()
    val digitsTransformation = rememberLocalizedDigitsTransformation(numberFormat)

    KyanElevatedCard(
        onClick = onToggleSelect,
        modifier = modifier
            .fillMaxWidth()
            .semantics { selected = isSelected },
        shape = cardShape,
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = colorScheme.onSurface,
        ),
        border = BorderStroke(
            width = if (isSelected) dimens.borderWidth * 1.5f else dimens.borderWidth,
            color = borderColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = dimens.paddingSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(dimens.iconTileSize)
                            .clip(CircleShape)
                            .background(colorScheme.primary.copy(alpha = AVATAR_CONTAINER_ALPHA)),
                    ) {
                        Icon(
                            imageVector = AppIcons.Person,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(dimens.iconSizeSmall),
                        )
                    }

                    KyanMarqueeText(
                        text = customer.fullName,
                        style = typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                    )
                }

                SelectionStatusBadge(
                    isSelected = isSelected,
                    containerColor = badgeContainerColor,
                    contentColor = badgeContentColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                CustomerMetaInfoBox(
                    label = stringResource(string.feature_customer_api_create_customer_phone_label),
                    value = customer.phoneNumber,
                    digitsTransformation = digitsTransformation,
                    modifier = Modifier.weight(1f),
                )

                CustomerMetaInfoBox(
                    label = stringResource(string.feature_customer_api_create_customer_national_id_label),
                    value = customer.nationalId,
                    digitsTransformation = digitsTransformation,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

@Composable
private fun SelectionStatusBadge(
    isSelected: Boolean,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            modifier = Modifier.padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingExtraSmall,
            ),
        ) {
            if (isSelected) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(dimens.iconSizeExtraSmall),
                )
            }
            Text(
                text = stringResource(
                    if (isSelected) {
                        string.feature_customer_api_customer_result_selected
                    } else {
                        string.feature_customer_api_customer_result_unselected
                    },
                ),
                style = typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun CustomerMetaInfoBox(
    label: String,
    value: String,
    digitsTransformation: androidx.compose.ui.text.input.VisualTransformation,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val boxShape = RoundedCornerShape(dimens.radiusMedium)
    val displayText = digitsTransformation.filter(
        androidx.compose.ui.text.AnnotatedString(value),
    ).text.text

    Column(
        modifier = modifier
            .clip(boxShape)
            .background(colorScheme.secondaryContainer.copy(alpha = INFO_TILE_ALPHA))
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall,
            ),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Text(
            text = label,
            style = typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = displayText,
            style = typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@Composable
private fun CustomerSearchResultCardPreviewContainer(
    content: @Composable () -> Unit,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(LocalAppDimensions.current.paddingMedium),
            ) {
                content()
            }
        }
    }
}

private val SampleCustomer = CustomerInfo(
    customerId = 0L,
    firstName = "علی",
    lastName = "رضایی",
    phoneNumber = "09121234567",
    nationalId = "0012345679",
)

@DevicePreviews
@Composable
private fun CustomerSearchResultCardSelectedPreview() {
    CustomerSearchResultCardPreviewContainer {
        CustomerSearchResultCard(
            customer = SampleCustomer,
            isSelected = true,
            onToggleSelect = {},
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchResultCardUnselectedPreview() {
    CustomerSearchResultCardPreviewContainer {
        CustomerSearchResultCard(
            customer = SampleCustomer,
            isSelected = false,
            onToggleSelect = {},
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchResultCardNarrowPreview() {
    CustomerSearchResultCardPreviewContainer {
        CustomerSearchResultCard(
            customer = SampleCustomer,
            isSelected = true,
            onToggleSelect = {},
            modifier = Modifier.width(260.dp),
        )
    }
}
