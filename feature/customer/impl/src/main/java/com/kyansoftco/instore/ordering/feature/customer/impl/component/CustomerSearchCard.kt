package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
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
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.message
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedNumberFormat
import java.text.NumberFormat

private const val ICON_TILE_START_ALPHA = 0.16f
private const val ICON_TILE_END_ALPHA = 0.06f
private const val ICON_TILE_BORDER_ALPHA = 0.18f

/** Below this card width the search button moves under the field instead of beside it. */
private val COMPACT_CARD_WIDTH = 420.dp

// =============================================================================
// COMPONENT (stateful)
// =============================================================================

/**
 * Card for looking up a customer by Iranian national ID.
 *
 * Owns the text and validation state, so the caller only reacts to a *valid* search:
 *  - Input is normalized (Persian/Arabic digits -> Latin, non-digits dropped, max 10 chars).
 *  - Once 10 digits are typed, the ID is validated immediately.
 *  - Tapping search (or the keyboard's search action) validates; [onSearch] is called
 *    only when the ID is valid. Codes of 8 or 9 digits are padded with leading zeros to the
 *    canonical 10 digits first, and [onSearch] always receives the 10-digit form.
 *  - A clear button appears while there is text. A segmented progress bar and a digit
 *    counter show how far along the user is.
 *
 * The field always shows Latin digits (no locale numeral transformation) and is laid out
 * left-to-right, so the caret follows the typed digits. The digit counter still uses the
 * current locale's numerals. Layout direction of the card is respected: in RTL the field
 * sits at the start (right) and the search button at the end (left).
 *
 * Responsive: the card is capped at the app's max content width; on narrow cards the search
 * button drops below the field and stretches to full width.
 *
 * @param onSearch called with a valid, Latin-digit national ID.
 * @param isSearching shows a spinner on the button and makes the field read-only.
 * @param initialNationalId optional prefill (sanitized).
 */
@Composable
fun CustomerSearchCard(
    onSearch: (nationalId: String) -> Unit,
    modifier: Modifier = Modifier,
    isSearching: Boolean = false,
    initialNationalId: String = "",
) {
    var nationalId by rememberSaveable {
        mutableStateOf(NationalIdValidator.sanitize(initialNationalId))
    }
    var error by rememberSaveable { mutableStateOf<NationalIdError?>(null) }
    val focusManager = LocalFocusManager.current

    CustomerSearchCardContent(
        nationalId = nationalId,
        error = error,
        isSearching = isSearching,
        onNationalIdChange = { input ->
            val sanitized = NationalIdValidator.sanitize(input)
            nationalId = sanitized
            error = if (sanitized.length == NationalIdValidator.LENGTH) {
                NationalIdValidator.validate(sanitized)
            } else {
                null
            }
        },
        onClearClick = {
            nationalId = ""
            error = null
        },
        onSearchClick = {
            if (!isSearching) {
                val validationError = NationalIdValidator.validate(nationalId)
                error = validationError
                if (validationError == null) {
                    // 8-9 digit codes are padded to the canonical 10 digits; show and send that.
                    val normalized = NationalIdValidator.normalize(nationalId)
                    nationalId = normalized
                    focusManager.clearFocus()
                    onSearch(normalized)
                }
            }
        },
        modifier = modifier,
    )
}

// =============================================================================
// CONTENT (stateless)
// =============================================================================

@Composable
private fun CustomerSearchCardContent(
    nationalId: String,
    error: NationalIdError?,
    isSearching: Boolean,
    onNationalIdChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    // Field and button share one fixed height; the larger of the two minimums wins so the
    // button never drops below the kiosk touch target.
    val fieldHeight = maxOf(TextFieldDefaults.MinHeight, dimens.defaultButtonHeight)

    KyanElevatedCard(
        // Capped on desktop / tablets; the caller decides where the capped card sits.
        modifier = modifier
            .widthIn(max = dimens.maxContentWidth)
            .fillMaxWidth(),
    ) {
        Column {
            // Thin brand accent along the top edge of the card.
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
                SearchHeader()

                // Layout adapts to the width the card actually gets (not the screen width),
                // so it also works inside split panes and dialogs.
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < COMPACT_CARD_WIDTH) {
                        Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)) {
                            NationalIdFieldBlock(
                                nationalId = nationalId,
                                error = error,
                                isSearching = isSearching,
                                fieldHeight = fieldHeight,
                                onNationalIdChange = onNationalIdChange,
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
                            // Top-aligned: the footer under the field never moves the button.
                            verticalAlignment = Alignment.Top,
                        ) {
                            NationalIdFieldBlock(
                                nationalId = nationalId,
                                error = error,
                                isSearching = isSearching,
                                fieldHeight = fieldHeight,
                                onNationalIdChange = onNationalIdChange,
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

// =============================================================================
// PRIVATE PARTS
// =============================================================================

/** Tonal gradient icon tile + title + subtitle. */
@Composable
private fun SearchHeader(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val tileShape = RoundedCornerShape(dimens.radiusMedium)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(dimens.iconTileSize)
                .clip(tileShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            colorScheme.primary.copy(alpha = ICON_TILE_START_ALPHA),
                            colorScheme.primary.copy(alpha = ICON_TILE_END_ALPHA),
                        ),
                    ),
                )
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.primary.copy(alpha = ICON_TILE_BORDER_ALPHA),
                    shape = tileShape,
                ),
        ) {
            Icon(
                imageVector = AppIcons.Badge,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(string.feature_customer_api_customer_search_title),
                style = typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(string.feature_customer_api_customer_search_subtitle),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The text field with its progress bar and footer (error message + digit counter). */
@Composable
private fun NationalIdFieldBlock(
    nationalId: String,
    error: NationalIdError?,
    isSearching: Boolean,
    fieldHeight: androidx.compose.ui.unit.Dp,
    onNationalIdChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val numberFormat = rememberLocalizedNumberFormat()

    Column(modifier = modifier) {
        KyanOutlinedTextField(
            value = nationalId,
            onValueChange = onNationalIdChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight),
            readOnly = isSearching,
            isError = error != null,
            // The ID is always Latin digits, so the text is forced to LTR (even in an RTL screen):
            // digits flow left-to-right and the caret stays right after the last typed digit.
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
                    text = stringResource(string.feature_customer_api_customer_search_national_id_placeholder),
                    style = typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = KyanTextFieldDefaults.PLACEHOLDER_ALPHA,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            trailingIcon = if (nationalId.isNotEmpty() && !isSearching) {
                { ClearButton(onClick = onClearClick) }
            } else {
                null
            },
        )

        Spacer(modifier = Modifier.height(dimens.paddingSmall))

        DigitProgressBar(
            length = nationalId.length,
            hasError = error != null,
            modifier = Modifier.padding(horizontal = dimens.paddingSmall),
        )

        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))

        FieldFooter(
            length = nationalId.length,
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

/**
 * Segmented progress under the field: one rounded segment per digit.
 * Segments fill with the primary color as digits are typed and turn to the error color on error.
 * Purely decorative (the counter text below carries the same info), so it has no semantics.
 */
@Composable
private fun DigitProgressBar(
    length: Int,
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
        repeat(NationalIdValidator.LENGTH) { index ->
            val filled = index < length
            val color by animateColorAsState(
                targetValue = when {
                    !filled -> colorScheme.outlineVariant
                    hasError -> colorScheme.error
                    else -> colorScheme.primary
                },
                label = "NationalIdSegmentColor",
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

/**
 * Row under the progress bar: validation message at the start, digit counter at the end.
 * The counter keeps the row's height constant, so showing/hiding the error never shifts the layout.
 */
@Composable
private fun FieldFooter(
    length: Int,
    error: NationalIdError?,
    numberFormat: NumberFormat,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    val counterText = stringResource(
        string.feature_customer_api_customer_search_digits_counter,
        numberFormat.format(length),
        numberFormat.format(NationalIdValidator.LENGTH),
    )
    val isComplete = length == NationalIdValidator.LENGTH && error == null
    val counterColor by animateColorAsState(
        targetValue = when {
            error != null -> colorScheme.error
            isComplete -> colorScheme.primary
            else -> colorScheme.onSurfaceVariant
        },
        label = "NationalIdCounterColor",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.paddingSmall),
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = error, label = "NationalIdErrorMessage") { currentError ->
                if (currentError != null) {
                    Text(
                        text = currentError.message(),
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

// =============================================================================
// PREVIEWS
// =============================================================================

/** All previews run in RTL (Persian) so the layout matches the real app: field on the right, button on the left. */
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

/** حالت اولیه: فیلد خالی، placeholder و شمارنده‌ی ۰/۱۰. */
@DevicePreviews
@Composable
private fun CustomerSearchCardEmptyPreview() {
    CustomerSearchCardPreviewContainer {
        CustomerSearchCardContent(
            nationalId = "",
            error = null,
            isSearching = false,
            onNationalIdChange = {},
            onClearClick = {},
            onSearchClick = {},
        )
    }
}

/** کد ملی معتبر: نوار پیشرفت کامل، شمارنده‌ی رنگی و دکمه‌ی پاک کردن. */
@DevicePreviews
@Composable
private fun CustomerSearchCardFilledPreview() {
    CustomerSearchCardPreviewContainer {
        CustomerSearchCardContent(
            nationalId = "0012345679",
            error = null,
            isSearching = false,
            onNationalIdChange = {},
            onClearClick = {},
            onSearchClick = {},
        )
    }
}

/** کد ملی ۱۰ رقمی ولی نامعتبر (رقم کنترلی اشتباه): نوار قرمز. */
@DevicePreviews
@Composable
private fun CustomerSearchCardInvalidPreview() {
    CustomerSearchCardPreviewContainer {
        CustomerSearchCardContent(
            nationalId = "0012345678",
            error = NationalIdError.Invalid,
            isSearching = false,
            onNationalIdChange = {},
            onClearClick = {},
            onSearchClick = {},
        )
    }
}

/** کد ملی ناقص: خطای تعداد ارقام. */
@DevicePreviews
@Composable
private fun CustomerSearchCardIncompletePreview() {
    CustomerSearchCardPreviewContainer {
        CustomerSearchCardContent(
            nationalId = "00123",
            error = NationalIdError.InvalidLength,
            isSearching = false,
            onNationalIdChange = {},
            onClearClick = {},
            onSearchClick = {},
        )
    }
}

/** در حال جستجو: دکمه spinner دارد، فیلد read-only است و دکمه‌ی پاک کردن مخفی است. */
@DevicePreviews
@Composable
private fun CustomerSearchCardSearchingPreview() {
    CustomerSearchCardPreviewContainer {
        CustomerSearchCardContent(
            nationalId = "0012345679",
            error = null,
            isSearching = true,
            onNationalIdChange = {},
            onClearClick = {},
            onSearchClick = {},
        )
    }
}

/** عرض کم: دکمه زیر فیلد می‌رود و تمام عرض را می‌گیرد. */
@DevicePreviews
@Composable
private fun CustomerSearchCardNarrowPreview() {
    CustomerSearchCardPreviewContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomerSearchCardContent(
                modifier = Modifier.width(280.dp),
                nationalId = "0012345678",
                error = NationalIdError.Invalid,
                isSearching = false,
                onNationalIdChange = {},
                onClearClick = {},
                onSearchClick = {},
            )
        }
    }
}

/** عرض زیاد (دسکتاپ/تبلت): کارت به حداکثر عرض محتوا محدود می‌شود و دکمه کنار فیلد می‌ماند. */
@DevicePreviews
@Composable
private fun CustomerSearchCardWidePreview() {
    CustomerSearchCardPreviewContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomerSearchCardContent(
                modifier = Modifier.width(900.dp),
                nationalId = "00123",
                error = null,
                isSearching = false,
                onNationalIdChange = {},
                onClearClick = {},
                onSearchClick = {},
            )
        }
    }
}
