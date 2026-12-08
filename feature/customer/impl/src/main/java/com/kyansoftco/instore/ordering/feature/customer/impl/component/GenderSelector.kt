package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.Gender
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string

private const val SELECTED_CONTAINER_ALPHA = 0.08f
private const val SELECTED_BORDER_MULTIPLIER = 1.5f
private const val CHECK_ICON_RATIO = 0.65f

// =============================================================================
// COMPONENT
// =============================================================================

/**
 * Required single choice between the genders, drawn as two side-by-side selectable cards with an
 * icon, the label and a check badge on the selected one.
 *
 * Nothing is preselected, and a selection can't be cleared, only changed. Pass [errorMessage] to
 * show the "required" state: the message appears under the cards and the unselected cards get an
 * error border. The cards are as tall as the form's text fields, so the form lines up.
 *
 * Accessibility: the cards form a radio group; each one reads as "label, radio button, selected".
 * Layout direction is respected: in RTL the first option is on the right.
 *
 * @param selected current choice; `null` = nothing chosen yet.
 * @param onSelect called with the tapped gender (also when it is already selected).
 * @param enabled when false the cards ignore taps (e.g. while the form is submitting).
 * @param errorMessage message shown under the cards; `null` hides it.
 */
@Composable
fun GenderSelector(
    selected: Gender?,
    onSelect: (Gender) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Text(
            text = stringResource(string.feature_customer_api_gender_label),
            style = typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Gender.entries.forEach { gender ->
                GenderOptionCard(
                    gender = gender,
                    isSelected = gender == selected,
                    isError = errorMessage != null,
                    enabled = enabled,
                    onClick = { onSelect(gender) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Crossfade(targetState = errorMessage, label = "GenderSelectorError") { message ->
            if (message != null) {
                Text(
                    text = message,
                    style = typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.error,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimens.paddingSmall),
                )
            }
        }
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

@Composable
private fun GenderOptionCard(
    gender: Gender,
    isSelected: Boolean,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val shape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }
    // Same height rule as the form's text fields.
    val cardHeight = maxOf(TextFieldDefaults.MinHeight, dimens.defaultButtonHeight)

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = SELECTED_CONTAINER_ALPHA).compositeOver(colorScheme.surface)
        } else {
            colorScheme.surface
        },
        label = "GenderOptionContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> colorScheme.primary
            isError -> colorScheme.error
            else -> colorScheme.outline
        },
        label = "GenderOptionBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) dimens.borderWidth * SELECTED_BORDER_MULTIPLIER else dimens.borderWidth,
        label = "GenderOptionBorderWidth",
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.surfaceContainerHigh,
        label = "GenderOptionIconContainer",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
        label = "GenderOptionIconTint",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.onSurface,
        label = "GenderOptionLabel",
    )

    Box(
        modifier = modifier
            .heightIn(min = cardHeight)
            .clip(shape)
            .background(containerColor)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.iconSizeSmall + dimens.paddingSmall * 2)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = gender.icon(),
                    contentDescription = null, // the card's label carries the meaning
                    tint = iconTint,
                    modifier = Modifier.size(dimens.iconSizeSmall),
                )
            }

            Text(
                text = gender.label(),
                style = typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(dimens.paddingExtraSmall),
        ) {
            SelectedCheckBadge()
        }
    }
}

@Composable
private fun SelectedCheckBadge(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(dimens.iconSizeExtraSmall)
            .clip(CircleShape)
            .background(colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.Check,
            contentDescription = null,
            tint = colorScheme.onPrimary,
            modifier = Modifier.size(dimens.iconSizeExtraSmall * CHECK_ICON_RATIO),
        )
    }
}

@Composable
private fun Gender.label(): String = when (this) {
    Gender.MALE -> stringResource(string.feature_customer_api_gender_male)
    Gender.FEMALE -> stringResource(string.feature_customer_api_gender_female)
}

private fun Gender.icon(): ImageVector = when (this) {
    Gender.MALE -> AppIcons.Male
    Gender.FEMALE -> AppIcons.Female
}

// =============================================================================
// PREVIEWS
// =============================================================================

/** All previews run in RTL (Persian) so the layout matches the real app. */
@Composable
private fun GenderSelectorPreviewContainer(
    modifier: Modifier = Modifier,
    selected: Gender? = null,
    enabled: Boolean = true,
    showError: Boolean = false,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(LocalAppDimensions.current.paddingMedium),
            ) {
                GenderSelector(
                    selected = selected,
                    onSelect = {},
                    modifier = modifier,
                    enabled = enabled,
                    errorMessage = if (showError) {
                        stringResource(string.feature_customer_api_gender_error_required)
                    } else {
                        null
                    },
                )
            }
        }
    }
}

/** هیچ‌کدام انتخاب نشده. */
@DevicePreviews
@Composable
private fun GenderSelectorEmptyPreview() = GenderSelectorPreviewContainer()

/** مرد انتخاب شده. */
@DevicePreviews
@Composable
private fun GenderSelectorMalePreview() = GenderSelectorPreviewContainer(selected = Gender.MALE)

/** زن انتخاب شده. */
@DevicePreviews
@Composable
private fun GenderSelectorFemalePreview() = GenderSelectorPreviewContainer(selected = Gender.FEMALE)

/** بعد از ثبت بدون انتخاب: بوردر قرمز و پیام خطا. */
@DevicePreviews
@Composable
private fun GenderSelectorErrorPreview() = GenderSelectorPreviewContainer(showError = true)

/** در حال ثبت: انتخاب قفل است ولی انتخاب فعلی دیده می‌شود. */
@DevicePreviews
@Composable
private fun GenderSelectorDisabledPreview() = GenderSelectorPreviewContainer(
    selected = Gender.FEMALE,
    enabled = false,
)

/** عرض خیلی کم: متن کارت‌ها کوتاه می‌شود و آیکون سر جایش می‌ماند. */
@DevicePreviews
@Composable
private fun GenderSelectorNarrowPreview() = GenderSelectorPreviewContainer(
    modifier = Modifier.width(240.dp),
    selected = Gender.MALE,
)
