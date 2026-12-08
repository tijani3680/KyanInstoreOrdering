package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kyansoftco.instore.ordering.core.designsystem.component.KioskDialogContent
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanDialog
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanSecondaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel.SearchType
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedDigitsTransformation
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedNumberFormat

private val COMPACT_DIALOG_WIDTH = 420.dp

private const val CREATE_BUTTON_WEIGHT = 1.6f
private const val CLOSE_BUTTON_WEIGHT = 1f

private const val ICON_INNER_SIZE_MULTIPLIER = 1.4f
private const val ICON_OUTER_SIZE_MULTIPLIER = 2f
private const val ICON_INNER_ALPHA = 0.16f
private const val ICON_OUTER_ALPHA = 0.08f

@Composable
fun CustomerNotFoundDialog(
    searchQuery: String,
    searchType: SearchType,
    onCreateCustomerClick: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KyanDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
            decorFitsSystemWindows = false,
        ),
    ) {
        CustomerNotFoundDialogContent(
            searchQuery = searchQuery,
            searchType = searchType,
            onCreateCustomerClick = onCreateCustomerClick,
            onCloseClick = onDismissRequest,
        )
    }
}

@Composable
private fun CustomerNotFoundDialogContent(
    searchQuery: String,
    searchType: SearchType,
    onCreateCustomerClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val numberFormat = rememberLocalizedNumberFormat()
    val digitsTransformation = rememberLocalizedDigitsTransformation(numberFormat)
    val localizedQuery = remember(searchQuery, digitsTransformation) {
        digitsTransformation.filter(AnnotatedString(searchQuery)).text.text
    }

    val messageRes = when (searchType) {
        SearchType.PHONE_NUMBER -> string.feature_customer_api_customer_not_found_phone_message
        else -> string.feature_customer_api_customer_not_found_message
    }
    val message = stringResource(messageRes, localizedQuery)

    val highlightColor = colorScheme.primary
    val annotatedMessage = remember(message, localizedQuery, highlightColor) {
        buildAnnotatedString {
            append(message)
            val start = message.indexOf(localizedQuery)
            if (localizedQuery.isNotEmpty() && start >= 0) {
                addStyle(
                    style = SpanStyle(fontWeight = FontWeight.Bold, color = highlightColor),
                    start = start,
                    end = start + localizedQuery.length,
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.borderWidth * 3)
                .background(kyanSecondaryGradientBrush()),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(dimens.paddingLarge),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < COMPACT_DIALOG_WIDTH

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                ) {
                    NotFoundIconBadge()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                    ) {
                        Text(
                            text = stringResource(string.feature_customer_api_customer_not_found_title),
                            style = typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text(
                            text = annotatedMessage,
                            style = typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    NotFoundActions(
                        isCompact = isCompact,
                        onCreateClick = onCreateCustomerClick,
                        onCloseClick = onCloseClick,
                        modifier = Modifier.padding(top = dimens.paddingSmall),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotFoundIconBadge(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val accent = MaterialTheme.colorScheme.secondary

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dimens.iconTileSize * ICON_OUTER_SIZE_MULTIPLIER)
            .clip(CircleShape)
            .background(accent.copy(alpha = ICON_OUTER_ALPHA)),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(dimens.iconTileSize * ICON_INNER_SIZE_MULTIPLIER)
                .clip(CircleShape)
                .background(accent.copy(alpha = ICON_INNER_ALPHA)),
        ) {
            Icon(
                imageVector = AppIcons.SearchOff,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(dimens.iconSizeMedium),
            )
        }
    }
}

@Composable
private fun NotFoundActions(
    isCompact: Boolean,
    onCreateClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    if (isCompact) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            CreateCustomerButton(
                onClick = onCreateClick,
                modifier = Modifier.fillMaxWidth(),
            )
            CloseDialogButton(
                onClick = onCloseClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CreateCustomerButton(
                onClick = onCreateClick,
                modifier = Modifier.weight(CREATE_BUTTON_WEIGHT),
            )
            CloseDialogButton(
                onClick = onCloseClick,
                modifier = Modifier.weight(CLOSE_BUTTON_WEIGHT),
            )
        }
    }
}

@Composable
private fun CreateCustomerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    KyanButton(
        onClick = onClick,
        modifier = modifier,
        container = KyanButtonDefaults.navyGradient(),
        leadingIcon = {
            Icon(
                imageVector = AppIcons.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
        },
        text = {
            Text(
                text = stringResource(string.feature_customer_api_customer_not_found_create),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
private fun CloseDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KyanOutlinedButton(
        onClick = onClick,
        modifier = modifier,
        text = {
            Text(
                text = stringResource(string.feature_customer_api_create_customer_close),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
private fun CustomerNotFoundDialogPreviewContainer(
    modifier: Modifier = Modifier,
    searchQuery: String = "0098765432",
    searchType: SearchType = SearchType.NATIONAL_SECURITY_CODE,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(LocalAppDimensions.current.paddingMedium),
            ) {
                KioskDialogContent(modifier = modifier) {
                    CustomerNotFoundDialogContent(
                        searchQuery = searchQuery,
                        searchType = searchType,
                        onCreateCustomerClick = {},
                        onCloseClick = {},
                    )
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun CustomerNotFoundDialogNationalIdPreview() {
    CustomerNotFoundDialogPreviewContainer(
        searchQuery = "0098765432",
        searchType = SearchType.NATIONAL_SECURITY_CODE,
    )
}

@DevicePreviews
@Composable
private fun CustomerNotFoundDialogPhonePreview() {
    CustomerNotFoundDialogPreviewContainer(
        searchQuery = "09123456789",
        searchType = SearchType.PHONE_NUMBER,
    )
}

@DevicePreviews
@Composable
private fun CustomerNotFoundDialogNarrowPreview() {
    CustomerNotFoundDialogPreviewContainer(modifier = Modifier.width(300.dp))
}

@DevicePreviews
@Composable
private fun CustomerNotFoundDialogWidePreview() {
    CustomerNotFoundDialogPreviewContainer(modifier = Modifier.width(640.dp))
}
