package com.kyansoftco.instore.ordering.feature.customer.impl.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.kyansoftco.instore.ordering.core.designsystem.component.KioskDialogContent
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanDialog
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedTextField
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanSecondaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.Gender
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.util.GenderError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.GenderValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NameError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.NationalIdValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.PersonNameValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.PhoneNumberError
import com.kyansoftco.instore.ordering.feature.customer.impl.util.PhoneNumberValidator
import com.kyansoftco.instore.ordering.feature.customer.impl.util.message
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedDigitsTransformation
import com.kyansoftco.instore.ordering.feature.customer.impl.util.rememberLocalizedNumberFormat

/**
 * Below this inner width the first/last name fields are stacked and the action buttons
 * stretch to full width (same idea as the customer search card).
 */
private val COMPACT_FORM_WIDTH = 420.dp

// The confirm button is wider than the cancel button when they sit side by side (matches the design).
private const val CONFIRM_BUTTON_WEIGHT = 1.6f
private const val CANCEL_BUTTON_WEIGHT = 1f

private const val DIVIDER_ALPHA = 0.6f

// =============================================================================
// COMPONENT (stateful)
// =============================================================================

/**
 * Dialog for creating a new customer (first name, last name, gender, mobile number, national ID).
 *
 * Owns the form state and validation, so the caller only reacts to a *valid* submit:
 *  - Names: required, trimmed, capped at [PersonNameValidator.MAX_LENGTH].
 *  - Gender: required; nothing is preselected (see [GenderSelector]).
 *  - Mobile: Iranian mobile format (09 + 11 digits); validated live once all digits are typed.
 *  - National ID: Iranian national ID checksum; validated live once 10 digits are typed and
 *    a success hint is shown when it is valid.
 *  - Tapping confirm (or the keyboard's done action on the last field) validates everything;
 *    [onConfirm] is called only when all fields are valid.
 *
 * Phone and national ID are displayed with the locale's numerals while the values passed to
 * [onConfirm] are always Latin. The form scrolls on small screens / with the keyboard open.
 *
 * Theme colors, layout direction and keyboard/system-bar insets are all handled by [KyanDialog]:
 * the dialog gets the calling screen's colors and direction, and the window is not resized by the
 * keyboard (the card pads itself by the safe-drawing insets instead). Call this dialog from inside
 * the screen's RTL content so it follows the screen's direction.
 *
 * Responsive: below [COMPACT_FORM_WIDTH] the name fields are stacked and the buttons stretch
 * to full width; wider dialogs keep the side-by-side layout.
 *
 * The dialog does not close itself: the caller hides it (e.g. after a successful create).
 * Outside taps don't dismiss it, so typed data isn't lost by accident.
 *
 * @param onDismissRequest close button, cancel button and back press. Ignored while [isSubmitting].
 * @param onConfirm called with a valid [CustomerInfo] (trimmed names, chosen gender, Latin digits).
 * @param isSubmitting shows a spinner on the confirm button and locks the form.
 * @param initialNationalId optional prefill, e.g. the ID the user just searched for (sanitized).
 */
@Composable
fun CreateCustomerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (CustomerInfo) -> Unit,
    modifier: Modifier = Modifier,
    isSubmitting: Boolean = false,
    initialNationalId: String = "",
    initialPhoneNumber: String = "",
) {
    val focusManager = LocalFocusManager.current

    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf<Gender?>(null) }
    var phoneNumber by rememberSaveable {
        mutableStateOf(PhoneNumberValidator.sanitize(initialPhoneNumber))
    }
    var nationalId by rememberSaveable {
        mutableStateOf(NationalIdValidator.sanitize(initialNationalId))
    }
    var firstNameError by rememberSaveable { mutableStateOf<NameError?>(null) }
    var lastNameError by rememberSaveable { mutableStateOf<NameError?>(null) }
    var genderError by rememberSaveable { mutableStateOf<GenderError?>(null) }
    var phoneNumberError by rememberSaveable { mutableStateOf<PhoneNumberError?>(null) }
    var nationalIdError by rememberSaveable { mutableStateOf<NationalIdError?>(null) }

    val dismiss: () -> Unit = { if (!isSubmitting) onDismissRequest() }

    KyanDialog(
        onDismissRequest = dismiss,
        modifier = modifier,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            // Keyboard + system bars are handled by KyanDialog, not by a window resize.
            decorFitsSystemWindows = false,
        ),
    ) {
        CreateCustomerDialogContent(
            values = CreateCustomerFormValues(
                firstName = firstName,
                lastName = lastName,
                gender = gender,
                phoneNumber = phoneNumber,
                nationalId = nationalId,
            ),
            errors = CreateCustomerFormErrors(
                firstName = firstNameError,
                lastName = lastNameError,
                gender = genderError,
                phoneNumber = phoneNumberError,
                nationalId = nationalIdError,
            ),
            isSubmitting = isSubmitting,
            onFirstNameChange = {
                firstName = PersonNameValidator.sanitize(it)
                firstNameError = null
            },
            onLastNameChange = {
                lastName = PersonNameValidator.sanitize(it)
                lastNameError = null
            },
            onGenderChange = {
                gender = it
                genderError = null
            },
            onPhoneNumberChange = { input ->
                val sanitized = PhoneNumberValidator.sanitize(input)
                phoneNumber = sanitized
                phoneNumberError = if (sanitized.length == PhoneNumberValidator.LENGTH) {
                    PhoneNumberValidator.validate(sanitized)
                } else {
                    null
                }
                // اگر شماره موبایل معتبر شد، خطای «خالی بودن» کد ملی را پاک کن
                if (sanitized.length == PhoneNumberValidator.LENGTH && phoneNumberError == null && nationalId.isEmpty()) {
                    nationalIdError = null
                }
            },
            onNationalIdChange = { input ->
                val sanitized = NationalIdValidator.sanitize(input)
                nationalId = sanitized
                nationalIdError = if (sanitized.length == NationalIdValidator.LENGTH) {
                    NationalIdValidator.validate(sanitized)
                } else {
                    null
                }
                // اگر کد ملی معتبر شد، خطای «خالی بودن» شماره موبایل را پاک کن
                if (sanitized.length == NationalIdValidator.LENGTH && nationalIdError == null && phoneNumber.isEmpty()) {
                    phoneNumberError = null
                }
            },
            onSubmit = {
                if (!isSubmitting) {
                    val newFirstNameError = PersonNameValidator.validate(firstName)
                    val newLastNameError = PersonNameValidator.validate(lastName)
                    val newGenderError = GenderValidator.validate(gender)

                    val isPhoneEmpty = phoneNumber.isBlank()
                    val isNationalIdEmpty = nationalId.isBlank()

                    val rawPhoneError = PhoneNumberValidator.validate(phoneNumber)
                    val rawNationalIdError = NationalIdValidator.validate(nationalId)

                    val hasValidPhone = !isPhoneEmpty && rawPhoneError == null
                    val hasValidNationalId = !isNationalIdEmpty && rawNationalIdError == null

                    val newPhoneNumberError = when {
                        isPhoneEmpty && hasValidNationalId -> null
                        else -> rawPhoneError
                    }
                    val newNationalIdError = when {
                        isNationalIdEmpty && hasValidPhone -> null
                        else -> rawNationalIdError
                    }

                    firstNameError = newFirstNameError
                    lastNameError = newLastNameError
                    genderError = newGenderError
                    phoneNumberError = newPhoneNumberError
                    nationalIdError = newNationalIdError

                    val isFormValid = newFirstNameError == null &&
                        newLastNameError == null &&
                        newGenderError == null &&
                        newPhoneNumberError == null &&
                        newNationalIdError == null

                    if (isFormValid) {
                        focusManager.clearFocus()
                        onConfirm(
                            CustomerInfo(
                                customerId = 0L,
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                phoneNumber = phoneNumber,
                                nationalId = nationalId,
                                gender = gender,
                            ),
                        )
                    }
                }
            },
            onCancel = dismiss,
        )
    }
}

// =============================================================================
// CONTENT (stateless)
// =============================================================================

private data class CreateCustomerFormValues(
    val firstName: String = "",
    val lastName: String = "",
    val gender: Gender? = null,
    val phoneNumber: String = "",
    val nationalId: String = "",
)

private data class CreateCustomerFormErrors(
    val firstName: NameError? = null,
    val lastName: NameError? = null,
    val gender: GenderError? = null,
    val phoneNumber: PhoneNumberError? = null,
    val nationalId: NationalIdError? = null,
)

/** Feedback shown under a field: a validation error or a success hint. */
private sealed interface FieldFeedback {
    data class Error(val message: String) : FieldFeedback
    data class Success(val message: String) : FieldFeedback
}

@Composable
private fun CreateCustomerDialogContent(
    values: CreateCustomerFormValues,
    errors: CreateCustomerFormErrors,
    isSubmitting: Boolean,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onNationalIdChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val focusManager = LocalFocusManager.current

    val numberFormat = rememberLocalizedNumberFormat()
    val digitsTransformation = rememberLocalizedDigitsTransformation(numberFormat)
    // Digits read left-to-right even in RTL, so they are aligned like in the design.
    val digitsTextStyle = typography.bodyLarge.copy(textDirection = TextDirection.Ltr)

    val moveToNextField = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })

    val firstNameFeedback = errors.firstName?.let {
        FieldFeedback.Error(stringResource(string.feature_customer_api_create_customer_first_name_error))
    }
    val lastNameFeedback = errors.lastName?.let {
        FieldFeedback.Error(stringResource(string.feature_customer_api_create_customer_last_name_error))
    }
    val genderErrorMessage = errors.gender?.let {
        stringResource(string.feature_customer_api_gender_error_required)
    }
    val phoneNumberFeedback = errors.phoneNumber?.let {
        FieldFeedback.Error(it.message())
    }

    val isNationalIdValid = remember(values.nationalId) {
        values.nationalId.length == NationalIdValidator.LENGTH &&
            NationalIdValidator.validate(values.nationalId) == null
    }
    val nationalIdError = errors.nationalId
    val nationalIdFeedback = when {
        nationalIdError != null -> FieldFeedback.Error(nationalIdError.message())

        isNationalIdValid ->
            FieldFeedback.Success(stringResource(string.feature_customer_api_create_customer_national_id_valid))

        else -> null
    }

    val firstNameField: @Composable (Modifier) -> Unit = { fieldModifier ->
        FormTextField(
            modifier = fieldModifier,
            label = stringResource(string.feature_customer_api_create_customer_first_name_label),
            value = values.firstName,
            onValueChange = onFirstNameChange,
            feedback = firstNameFeedback,
            readOnly = isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = moveToNextField,
        )
    }
    val lastNameField: @Composable (Modifier) -> Unit = { fieldModifier ->
        FormTextField(
            modifier = fieldModifier,
            label = stringResource(string.feature_customer_api_create_customer_last_name_label),
            value = values.lastName,
            onValueChange = onLastNameChange,
            feedback = lastNameFeedback,
            readOnly = isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = moveToNextField,
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Thin brand accent along the top edge of the dialog (clipped by the card's shape).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.edgeDialogWidth)
                .background(kyanSecondaryGradientBrush()),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(dimens.paddingLarge),
        ) {
            // Layout adapts to the width the dialog actually gets (not the screen width).
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < COMPACT_FORM_WIDTH

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                ) {
                    CreateCustomerHeader(
                        onCloseClick = onCancel,
                        closeEnabled = !isSubmitting,
                    )

                    HeaderDivider()

                    if (isCompact) {
                        Column(verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium)) {
                            firstNameField(Modifier.fillMaxWidth())
                            lastNameField(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                            verticalAlignment = Alignment.Top,
                        ) {
                            firstNameField(Modifier.weight(1f))
                            lastNameField(Modifier.weight(1f))
                        }
                    }

                    GenderSelector(
                        selected = values.gender,
                        onSelect = onGenderChange,
                        enabled = !isSubmitting,
                        errorMessage = genderErrorMessage,
                    )

                    FormTextField(
                        label = stringResource(string.feature_customer_api_create_customer_phone_label),
                        value = values.phoneNumber,
                        onValueChange = onPhoneNumberChange,
                        feedback = phoneNumberFeedback,
                        readOnly = isSubmitting,
                        textStyle = digitsTextStyle,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = moveToNextField,
                        visualTransformation = digitsTransformation,
                    )

                    FormTextField(
                        label = stringResource(string.feature_customer_api_create_customer_national_id_label),
                        value = values.nationalId,
                        onValueChange = onNationalIdChange,
                        feedback = nationalIdFeedback,
                        readOnly = isSubmitting,
                        textStyle = digitsTextStyle,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                        visualTransformation = digitsTransformation,
                    )

                    CreateCustomerActions(
                        isCompact = isCompact,
                        isSubmitting = isSubmitting,
                        onConfirmClick = onSubmit,
                        onCancelClick = onCancel,
                    )
                }
            }
        }
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

/** Orange icon tile + title/subtitle at the start, close button at the end. */
@Composable
private fun CreateCustomerHeader(
    onCloseClick: () -> Unit,
    closeEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val tileContainer = KyanButtonDefaults.orangeGradient()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimens.iconTileSize)
                    .clip(CircleShape)
                    .background(tileContainer.toBrush()),
            ) {
                Icon(
                    imageVector = AppIcons.PersonAdd,
                    contentDescription = null,
                    tint = tileContainer.contentColor,
                    modifier = Modifier.size(dimens.iconSizeSmall),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(string.feature_customer_api_create_customer_title),
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(string.feature_customer_api_create_customer_subtitle),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        DialogCloseButton(onClick = onCloseClick, enabled = closeEnabled)
    }
}

@Composable
private fun HeaderDivider(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.borderWidth)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA)),
    )
}

@Composable
private fun DialogCloseButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val shape = RoundedCornerShape(dimens.radiusMedium)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(dimens.minTouchTargetSize)
            .clip(shape)
            .border(
                BorderStroke(dimens.borderWidth, MaterialTheme.colorScheme.outlineVariant),
                shape,
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(string.feature_customer_api_create_customer_close),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSizeExtraSmall),
        )
    }
}

/**
 * Confirm + cancel buttons. Side by side on wide dialogs (confirm wider, first);
 * stacked and full width on compact ones.
 */
@Composable
private fun CreateCustomerActions(
    isCompact: Boolean,
    isSubmitting: Boolean,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    if (isCompact) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            ConfirmButton(
                isSubmitting = isSubmitting,
                onClick = onConfirmClick,
                modifier = Modifier.fillMaxWidth(),
            )
            CancelButton(
                enabled = !isSubmitting,
                onClick = onCancelClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConfirmButton(
                isSubmitting = isSubmitting,
                onClick = onConfirmClick,
                modifier = Modifier.weight(CONFIRM_BUTTON_WEIGHT),
            )
            CancelButton(
                enabled = !isSubmitting,
                onClick = onCancelClick,
                modifier = Modifier.weight(CANCEL_BUTTON_WEIGHT),
            )
        }
    }
}

@Composable
private fun ConfirmButton(
    isSubmitting: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KyanButton(
        onClick = onClick,
        modifier = modifier,
        loading = isSubmitting,
        container = KyanButtonDefaults.navyGradient(),
        text = {
            Text(
                text = stringResource(string.feature_customer_api_create_customer_confirm),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
private fun CancelButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KyanOutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        text = {
            Text(
                text = stringResource(string.feature_customer_api_create_customer_cancel),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

/**
 * Label on top, [KyanOutlinedTextField] in the middle, feedback (error / success) below.
 * Feedback lives outside the field, so the field's own height never changes.
 */
@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    feedback: FieldFeedback?,
    readOnly: Boolean,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalAppTypography.current.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val fieldHeight = maxOf(TextFieldDefaults.MinHeight, dimens.defaultButtonHeight)

    Column(
        modifier = modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Text(
            text = label,
            style = typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )

        KyanOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = fieldHeight),
            readOnly = readOnly,
            isError = feedback is FieldFeedback.Error,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
        )

        Crossfade(
            targetState = feedback,
            label = "CreateCustomerFieldFeedback",
        ) { currentFeedback ->
            if (currentFeedback != null) {
                FieldFeedbackRow(feedback = currentFeedback)
            }
        }
    }
}

@Composable
private fun FieldFeedbackRow(
    feedback: FieldFeedback,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    when (feedback) {
        is FieldFeedback.Error -> Text(
            text = feedback.message,
            style = typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.error,
            textAlign = TextAlign.Start,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingSmall),
        )

        is FieldFeedback.Success -> Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
            Text(
                text = feedback.message,
                style = typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colorScheme.primary,
                textAlign = TextAlign.Start,
            )
        }
    }
}

@Composable
private fun PhoneNumberError.message(): String = when (this) {
    PhoneNumberError.Empty -> stringResource(string.feature_customer_api_create_customer_phone_error_empty)
    PhoneNumberError.Invalid -> stringResource(string.feature_customer_api_create_customer_phone_error_invalid)
}

// =============================================================================
// PREVIEWS
// =============================================================================

/** All previews run in RTL (Persian) so the layout matches the real app. */
@Composable
private fun CreateCustomerDialogPreviewContainer(
    modifier: Modifier = Modifier,
    values: CreateCustomerFormValues = CreateCustomerFormValues(),
    errors: CreateCustomerFormErrors = CreateCustomerFormErrors(),
    isSubmitting: Boolean = false,
) {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(LocalAppDimensions.current.paddingMedium),
            ) {
                KioskDialogContent(modifier = modifier) {
                    CreateCustomerDialogContent(
                        values = values,
                        errors = errors,
                        isSubmitting = isSubmitting,
                        onFirstNameChange = {},
                        onLastNameChange = {},
                        onGenderChange = {},
                        onPhoneNumberChange = {},
                        onNationalIdChange = {},
                        onSubmit = {},
                        onCancel = {},
                    )
                }
            }
        }
    }
}

/** ورود از نتیجه‌ی جستجو: فقط کد ملیِ معتبر پر شده و پیام موفقیت دارد. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogPrefilledNationalIdPreview() {
    CreateCustomerDialogPreviewContainer(
        values = CreateCustomerFormValues(nationalId = "0012345679"),
    )
}

/** فرم کاملاً پر و معتبر. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogFilledPreview() {
    CreateCustomerDialogPreviewContainer(
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            gender = Gender.MALE,
            phoneNumber = "09121234567",
            nationalId = "0012345679",
        ),
    )
}

/** بعد از زدن «ثبت و ادامه» روی فرم خالی: خطای همه‌ی فیلدها، از جمله جنسیت. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogEmptySubmitPreview() {
    CreateCustomerDialogPreviewContainer(
        errors = CreateCustomerFormErrors(
            firstName = NameError.Empty,
            lastName = NameError.Empty,
            gender = GenderError.NotSelected,
            phoneNumber = PhoneNumberError.Empty,
            nationalId = NationalIdError.Empty,
        ),
    )
}

/** همه‌چیز درست پر شده ولی جنسیت انتخاب نشده. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogGenderMissingPreview() {
    CreateCustomerDialogPreviewContainer(
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            phoneNumber = "09121234567",
            nationalId = "0012345679",
        ),
        errors = CreateCustomerFormErrors(gender = GenderError.NotSelected),
    )
}

/** شماره همراه و کد ملی کامل ولی نامعتبر. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogInvalidPreview() {
    CreateCustomerDialogPreviewContainer(
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            gender = Gender.FEMALE,
            phoneNumber = "08121234567",
            nationalId = "0012345678",
        ),
        errors = CreateCustomerFormErrors(
            phoneNumber = PhoneNumberError.Invalid,
            nationalId = NationalIdError.Invalid,
        ),
    )
}

/** در حال ثبت: فرم قفل است، دکمه‌ی تأیید spinner دارد و بستن/انصراف غیرفعال است. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogSubmittingPreview() {
    CreateCustomerDialogPreviewContainer(
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            gender = Gender.MALE,
            phoneNumber = "09121234567",
            nationalId = "0012345679",
        ),
        isSubmitting = true,
    )
}

/** عرض کم: نام و نام‌خانوادگی زیر هم و دکمه‌ها زیر هم و تمام‌عرض. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogNarrowPreview() {
    CreateCustomerDialogPreviewContainer(
        modifier = Modifier.width(300.dp),
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            gender = Gender.FEMALE,
        ),
    )
}

/** عرض زیاد (تبلت/کیوسک): نام و نام‌خانوادگی کنار هم و دکمه‌ها کنار هم. */
@DevicePreviews
@Composable
private fun CreateCustomerDialogWidePreview() {
    CreateCustomerDialogPreviewContainer(
        modifier = Modifier.width(640.dp),
        values = CreateCustomerFormValues(
            firstName = "علی",
            lastName = "رضایی",
            gender = Gender.MALE,
            phoneNumber = "09121234567",
            nationalId = "0012345679",
        ),
    )
}
