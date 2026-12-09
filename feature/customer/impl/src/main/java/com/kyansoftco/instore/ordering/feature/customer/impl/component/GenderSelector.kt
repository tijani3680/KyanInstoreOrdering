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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
private const val SELECTED_GRADIENT_START_ALPHA = 0.14f
private const val SELECTED_GRADIENT_END_ALPHA = 0.04f
private const val UNSELECTED_CONTAINER_ALPHA = 0.55f
private const val UNSELECTED_ICON_BG_ALPHA = 0.7f
private const val SELECTED_BORDER_MULTIPLIER = 1.5f
private const val CHECK_ICON_RATIO = 0.65f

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
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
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
    val cardHeight = maxOf(TextFieldDefaults.MinHeight, dimens.defaultButtonHeight)

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = SELECTED_CONTAINER_ALPHA).compositeOver(colorScheme.surface)
        } else {
            colorScheme.surfaceContainerLow.copy(alpha = UNSELECTED_CONTAINER_ALPHA)
        },
        label = "GenderOptionContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> colorScheme.primary
            isError -> colorScheme.error
            else -> colorScheme.outlineVariant
        },
        label = "GenderOptionBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) dimens.borderWidth * SELECTED_BORDER_MULTIPLIER else dimens.borderWidth,
        label = "GenderOptionBorderWidth",
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.surfaceContainerHigh.copy(alpha = UNSELECTED_ICON_BG_ALPHA),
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

    val selectedBrush = remember(colorScheme.primary) {
        Brush.horizontalGradient(
            listOf(
                colorScheme.primary.copy(alpha = SELECTED_GRADIENT_START_ALPHA),
                colorScheme.primary.copy(alpha = SELECTED_GRADIENT_END_ALPHA),
            ),
        )
    }

    Box(
        modifier = modifier
            .heightIn(min = cardHeight)
            .clip(shape)
            .background(containerColor)
            .then(
                if (isSelected) {
                    Modifier.background(selectedBrush)
                } else {
                    Modifier
                },
            )
            .border(width = borderWidth, color = borderColor, shape = shape)
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.iconSizeMedium)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = gender.icon(),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(dimens.iconSizeExtraSmall),
                )
            }

            Text(
                text = gender.label(),
                style = typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                SelectedCheckBadge()
            }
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

@DevicePreviews
@Composable
private fun GenderSelectorEmptyPreview() = GenderSelectorPreviewContainer()

@DevicePreviews
@Composable
private fun GenderSelectorMalePreview() = GenderSelectorPreviewContainer(selected = Gender.MALE)

@DevicePreviews
@Composable
private fun GenderSelectorFemalePreview() = GenderSelectorPreviewContainer(selected = Gender.FEMALE)

@DevicePreviews
@Composable
private fun GenderSelectorErrorPreview() = GenderSelectorPreviewContainer(showError = true)

@DevicePreviews
@Composable
private fun GenderSelectorDisabledPreview() = GenderSelectorPreviewContainer(
    selected = Gender.FEMALE,
    enabled = false,
)

@DevicePreviews
@Composable
private fun GenderSelectorNarrowPreview() = GenderSelectorPreviewContainer(
    modifier = Modifier.width(240.dp),
    selected = Gender.MALE,
)
