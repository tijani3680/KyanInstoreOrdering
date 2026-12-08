package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedTextField
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextFieldDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanSecondaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel
import com.kyansoftco.instore.ordering.core.model.SearchCustomerModel.SearchType
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.PhoneNumberError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.PhoneNumberValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.message
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedNumberFormat
import java.text.NumberFormat

private const val COMBO_BOX_START_ALPHA = 0.08f
private const val COMBO_BOX_END_ALPHA = 0.02f
private const val COMBO_BOX_BORDER_ALPHA = 0.24f
private const val ICON_TILE_START_ALPHA = 0.18f
private const val ICON_TILE_END_ALPHA = 0.06f
private const val ICON_TILE_BORDER_ALPHA = 0.22f
private const val ARROW_ROTATION_OPEN = 180f
private const val ARROW_ROTATION_CLOSED = 0f

private val COMPACT_CARD_WIDTH = 420.dp

private val SupportedSearchTypes = listOf(
    SearchType.NATIONAL_SECURITY_CODE,
    SearchType.PHONE_NUMBER,
)

@Composable
fun CustomerSearchCard(
    onSearch: (SearchCustomerModel) -> Unit,
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    initialSearchText: String = "",
    initialSearchType: SearchType = SearchType.NATIONAL_SECURITY_CODE,
) {
    val startType = initialSearchType.takeIf { it in SupportedSearchTypes }
        ?: SearchType.NATIONAL_SECURITY_CODE

    var searchType by rememberSaveable { mutableStateOf(startType) }
    var searchText by rememberSaveable { mutableStateOf(startType.sanitize(initialSearchText)) }
    var nationalIdError by rememberSaveable { mutableStateOf<NationalIdError?>(null) }
    var phoneNumberError by rememberSaveable { mutableStateOf<PhoneNumberError?>(null) }
    val focusManager = LocalFocusManager.current

    val error: SearchError? = when (searchType) {
        SearchType.PHONE_NUMBER -> phoneNumberError?.let { SearchError.Phone(it) }
        else -> nationalIdError?.let { SearchError.NationalId(it) }
    }

    CustomerSearchCardContent(
        searchType = searchType,
        searchText = searchText,
        error = error,
        isSearching = isSearching,
        onSearchTypeChange = { newType ->
            if (newType != searchType) {
                searchType = newType
                searchText = ""
                nationalIdError = null
                phoneNumberError = null
            }
        },
        onSearchTextChange = { input ->
            val sanitized = searchType.sanitize(input)
            searchText = sanitized
            val isComplete = sanitized.length == searchType.maxLength()
            when (searchType) {
                SearchType.PHONE_NUMBER ->
                    phoneNumberError = if (isComplete) PhoneNumberValidator.validate(sanitized) else null

                else ->
                    nationalIdError = if (isComplete) NationalIdValidator.validate(sanitized) else null
            }
        },
        onClearClick = {
            searchText = ""
            nationalIdError = null
            phoneNumberError = null
        },
        onSearchClick = {
            if (!isSearching) {
                when (searchType) {
                    SearchType.PHONE_NUMBER -> {
                        val validationError = PhoneNumberValidator.validate(searchText)
                        phoneNumberError = validationError
                        if (validationError == null) {
                            focusManager.clearFocus()
                            onSearch(SearchCustomerModel(searchText, SearchType.PHONE_NUMBER))
                        }
                    }

                    else -> {
                        val validationError = NationalIdValidator.validate(searchText)
                        nationalIdError = validationError
                        if (validationError == null) {
                            val normalized = NationalIdValidator.normalize(searchText)
                            searchText = normalized
                            focusManager.clearFocus()
                            onSearch(SearchCustomerModel(normalized, SearchType.NATIONAL_SECURITY_CODE))
                        }
                    }
                }
            }
        },
        modifier = modifier,
    )
}

private sealed interface SearchError {
    data class NationalId(val error: NationalIdError) : SearchError
    data class Phone(val error: PhoneNumberError) : SearchError
}

@Composable
private fun CustomerSearchCardContent(
    searchType: SearchType,
    searchText: String,
    error: SearchError?,
    isSearching: Boolean,
    onSearchTypeChange: (SearchType) -> Unit,
    onSearchTextChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val fieldHeight = maxOf(TextFieldDefaults.MinHeight, dimens.defaultButtonHeight)

    KyanElevatedCard(
        modifier = modifier
            .widthIn(max = dimens.maxContentWidth)
            .fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.edgeDialogWidth)
                    .background(kyanSecondaryGradientBrush()),
            )

            Column(
                modifier = Modifier.padding(dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
            ) {
                SearchComboHeaderBox(
                    selected = searchType,
                    onSelect = onSearchTypeChange,
                    enabled = !isSearching,
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < COMPACT_CARD_WIDTH) {
                        Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                            SearchFieldBlock(
                                searchType = searchType,
                                searchText = searchText,
                                error = error,
                                isSearching = isSearching,
                                fieldHeight = fieldHeight,
                                onSearchTextChange = onSearchTextChange,
                                onClearClick = onClearClick,
                                onSearchClick = onSearchClick,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            SearchButton(
                                isSearching = isSearching,
                                onClick = onSearchClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(fieldHeight),
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                            verticalAlignment = Alignment.Top,
                        ) {
                            SearchFieldBlock(
                                searchType = searchType,
                                searchText = searchText,
                                error = error,
                                isSearching = isSearching,
                                fieldHeight = fieldHeight,
                                onSearchTextChange = onSearchTextChange,
                                onClearClick = onClearClick,
                                onSearchClick = onSearchClick,
                                modifier = Modifier.weight(1f),
                            )
                            SearchButton(
                                isSearching = isSearching,
                                onClick = onSearchClick,
                                modifier = Modifier.height(fieldHeight),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * یک کامبوباکس یکپارچه که هم عنوان و توضیح هماهنگ با نوع جستجو را نشان می‌دهد
 * و هم با کلیک، منوی انتخاب نوع جستجو را باز می‌کند.
 */
@Composable
private fun SearchComboHeaderBox(
    selected: SearchType,
    onSelect: (SearchType) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    var expanded by remember { mutableStateOf(false) }
    var anchorWidthPx by remember { mutableIntStateOf(0) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) ARROW_ROTATION_OPEN else ARROW_ROTATION_CLOSED,
        label = "SearchComboArrow",
    )

    val boxShape = remember(dimens.radiusLarge) { RoundedCornerShape(dimens.radiusLarge) }
    val tileShape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }

    val boxBrush = remember(colorScheme.primary) {
        Brush.horizontalGradient(
            listOf(
                colorScheme.primary.copy(alpha = COMBO_BOX_START_ALPHA),
                colorScheme.primary.copy(alpha = COMBO_BOX_END_ALPHA),
            ),
        )
    }
    val tileBrush = remember(colorScheme.primary) {
        Brush.linearGradient(
            listOf(
                colorScheme.primary.copy(alpha = ICON_TILE_START_ALPHA),
                colorScheme.primary.copy(alpha = ICON_TILE_END_ALPHA),
            ),
        )
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.minTouchTargetSize)
                .onSizeChanged { anchorWidthPx = it.width }
                .clip(boxShape)
                .background(boxBrush)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.primary.copy(alpha = COMBO_BOX_BORDER_ALPHA),
                    shape = boxShape,
                )
                .clickable(
                    enabled = enabled,
                    role = Role.DropdownList,
                    onClick = { expanded = true },
                )
                .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimens.iconTileSize)
                    .clip(tileShape)
                    .background(tileBrush)
                    .border(
                        width = dimens.borderWidth,
                        color = colorScheme.primary.copy(alpha = ICON_TILE_BORDER_ALPHA),
                        shape = tileShape,
                    ),
            ) {
                Crossfade(targetState = selected, label = "SearchComboIcon") { type ->
                    Icon(
                        imageVector = type.icon(),
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(dimens.iconSizeSmall),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
            ) {
                Crossfade(targetState = selected, label = "SearchComboTitle") { type ->
                    Text(
                        text = type.title(),
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Crossfade(targetState = selected, label = "SearchComboSubtitle") { type ->
                    Text(
                        text = type.subtitle(),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimens.iconSizeMedium)
                    .clip(CircleShape)
                    .background(colorScheme.surface.copy(alpha = COMBO_BOX_BORDER_ALPHA)),
            ) {
                Icon(
                    imageVector = AppIcons.KeyboardArrowDown,
                    contentDescription = stringResource(string.feature_customer_api_customer_search_change_type),
                    tint = colorScheme.primary,
                    modifier = Modifier
                        .size(dimens.iconSizeSmall)
                        .rotate(arrowRotation),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(colorScheme.surface)
                .then(
                    if (anchorWidthPx > 0) {
                        Modifier.width(with(density) { anchorWidthPx.toDp() })
                    } else {
                        Modifier
                    },
                ),
        ) {
            SupportedSearchTypes.forEachIndexed { index, type ->
                val isSelected = type == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text = type.label(),
                            style = typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = type.icon(),
                            contentDescription = null,
                            tint = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(dimens.iconSizeExtraSmall),
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(dimens.iconSizeExtraSmall),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(type)
                    },
                )
                if (index < SupportedSearchTypes.lastIndex) {
                    HorizontalDivider(
                        thickness = dimens.borderWidth,
                        color = colorScheme.outlineVariant.copy(alpha = COMBO_BOX_BORDER_ALPHA),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchFieldBlock(
    searchType: SearchType,
    searchText: String,
    error: SearchError?,
    isSearching: Boolean,
    fieldHeight: Dp,
    onSearchTextChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val numberFormat = rememberLocalizedNumberFormat()
    val totalLength = searchType.maxLength()

    Column(modifier = modifier) {
        KyanOutlinedTextField(
            value = searchText,
            onValueChange = onSearchTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight),
            readOnly = isSearching,
            isError = error != null,
            textStyle = typography.bodyLarge.copy(
                textAlign = TextAlign.Center,
                textDirection = TextDirection.Ltr,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Search,
            ),
            keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
            placeholder = {
                Text(
                    text = searchType.placeholder(),
                    style = typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = KyanTextFieldDefaults.PLACEHOLDER_ALPHA,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            trailingIcon = if (searchText.isNotEmpty() && !isSearching) {
                { ClearButton(onClick = onClearClick) }
            } else {
                null
            },
        )

        Spacer(modifier = Modifier.height(dimens.paddingSmall))

        DigitProgressBar(
            length = searchText.length,
            total = totalLength,
            hasError = error != null,
            modifier = Modifier.padding(horizontal = dimens.paddingSmall),
        )

        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))

        FieldFooter(
            length = searchText.length,
            total = totalLength,
            error = error,
            numberFormat = numberFormat,
        )
    }
}

@Composable
private fun SearchButton(
    isSearching: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    KyanButton(
        onClick = onClick,
        modifier = modifier,
        loading = isSearching,
        container = KyanButtonDefaults.navyGradient(),
        text = { Text(text = stringResource(string.feature_customer_api_customer_search_action)) },
        leadingIcon = {
            Icon(
                imageVector = AppIcons.Search,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
        },
    )
}

@Composable
private fun ClearButton(onClick: () -> Unit) {
    val dimens = LocalAppDimensions.current

    IconButton(
        onClick = onClick,
        modifier = Modifier.size(dimens.minTouchTargetSize),
    ) {
        Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(string.feature_customer_api_customer_search_clear),
            modifier = Modifier.size(dimens.iconSizeExtraSmall),
        )
    }
}

@Composable
private fun DigitProgressBar(
    length: Int,
    total: Int,
    hasError: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val segmentShape = RoundedCornerShape(dimens.borderWidth * 2)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        repeat(total) { index ->
            val filled = index < length
            val color by animateColorAsState(
                targetValue = when {
                    !filled -> colorScheme.outlineVariant
                    hasError -> colorScheme.error
                    else -> colorScheme.primary
                },
                label = "SearchSegmentColor",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(dimens.borderWidth * 2)
                    .clip(segmentShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun FieldFooter(
    length: Int,
    total: Int,
    error: SearchError?,
    numberFormat: NumberFormat,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val counterText = stringResource(
        string.feature_customer_api_customer_search_digits_counter,
        numberFormat.format(length),
        numberFormat.format(total),
    )
    val isComplete = length == total && error == null
    val counterColor by animateColorAsState(
        targetValue = when {
            error != null -> colorScheme.error
            isComplete -> colorScheme.primary
            else -> colorScheme.onSurfaceVariant
        },
        label = "SearchCounterColor",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.paddingSmall),
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = error, label = "SearchErrorMessage") { currentError ->
                if (currentError != null) {
                    Text(
                        text = currentError.text(),
                        style = typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.error,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Text(
            text = counterText,
            style = typography.labelSmall,
            color = counterColor,
        )
    }
}

private fun SearchType.maxLength(): Int = when (this) {
    SearchType.PHONE_NUMBER -> PhoneNumberValidator.LENGTH
    else -> NationalIdValidator.LENGTH
}

private fun SearchType.sanitize(input: String): String = when (this) {
    SearchType.PHONE_NUMBER -> PhoneNumberValidator.sanitize(input)
    else -> NationalIdValidator.sanitize(input)
}

private fun SearchType.icon(): ImageVector = when (this) {
    SearchType.PHONE_NUMBER -> AppIcons.Phone
    else -> AppIcons.Badge
}

@Composable
private fun SearchType.title(): String = stringResource(
    when (this) {
        SearchType.PHONE_NUMBER -> string.feature_customer_api_customer_search_type_phone
        else -> string.feature_customer_api_customer_search_type_national_id
    },
)

@Composable
private fun SearchType.label(): String = stringResource(
    when (this) {
        SearchType.PHONE_NUMBER -> string.feature_customer_api_customer_search_type_phone
        else -> string.feature_customer_api_customer_search_type_national_id
    },
)

@Composable
private fun SearchType.subtitle(): String = stringResource(
    when (this) {
        SearchType.PHONE_NUMBER -> string.feature_customer_api_customer_search_subtitle_phone
        else -> string.feature_customer_api_customer_search_subtitle_national_id
    },
)

@Composable
private fun SearchType.placeholder(): String = stringResource(
    when (this) {
        SearchType.PHONE_NUMBER -> string.feature_customer_api_customer_search_phone_placeholder
        else -> string.feature_customer_api_customer_search_national_id_placeholder
    },
)

@Composable
private fun SearchError.text(): String = when (this) {
    is SearchError.NationalId -> error.message()
    is SearchError.Phone -> error.phoneMessage()
}

@Composable
private fun PhoneNumberError.phoneMessage(): String = when (this) {
    PhoneNumberError.Empty -> stringResource(string.feature_customer_api_create_customer_phone_error_empty)
    PhoneNumberError.Invalid -> stringResource(string.feature_customer_api_create_customer_phone_error_invalid)
}

@Composable
private fun CustomerSearchCardPreviewContainer(content: @Composable () -> Unit) {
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

@Composable
private fun PreviewCard(
    searchType: SearchType,
    searchText: String,
    modifier: Modifier = Modifier,
    error: SearchError? = null,
    isSearching: Boolean = false,
) {
    CustomerSearchCardContent(
        modifier = modifier,
        searchType = searchType,
        searchText = searchText,
        error = error,
        isSearching = isSearching,
        onSearchTypeChange = {},
        onSearchTextChange = {},
        onClearClick = {},
        onSearchClick = {},
    )
}

@DevicePreviews
@Composable
private fun CustomerSearchCardEmptyPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(searchType = SearchType.NATIONAL_SECURITY_CODE, searchText = "")
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardNationalIdFilledPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(searchType = SearchType.NATIONAL_SECURITY_CODE, searchText = "0012345679")
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardNationalIdInvalidPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(
            searchType = SearchType.NATIONAL_SECURITY_CODE,
            searchText = "0012345678",
            error = SearchError.NationalId(NationalIdError.Invalid),
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardPhoneEmptyPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(searchType = SearchType.PHONE_NUMBER, searchText = "")
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardPhonePartialPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(searchType = SearchType.PHONE_NUMBER, searchText = "09121")
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardPhoneInvalidPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(
            searchType = SearchType.PHONE_NUMBER,
            searchText = "08121234567",
            error = SearchError.Phone(PhoneNumberError.Invalid),
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardSearchingPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(
            searchType = SearchType.PHONE_NUMBER,
            searchText = "09121234567",
            isSearching = true,
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardNarrowPreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(
            modifier = Modifier.width(280.dp),
            searchType = SearchType.PHONE_NUMBER,
            searchText = "0912123",
        )
    }
}

@DevicePreviews
@Composable
private fun CustomerSearchCardWidePreview() {
    CustomerSearchCardPreviewContainer {
        PreviewCard(
            modifier = Modifier.width(900.dp),
            searchType = SearchType.NATIONAL_SECURITY_CODE,
            searchText = "00123",
        )
    }
}
