package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

// =============================================================================
// 1. OUTLINED TEXT FIELD (تکست‌فیلد کادردار)
// =============================================================================

/**
 * Base kiosk Outlined text field with generic slots.
 */
@Composable
fun KyanOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    shape: Shape = KyanTextFieldDefaults.outlinedShape,
    colors: TextFieldColors = KyanTextFieldDefaults.outlinedColors(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
    )
}

/**
 * Kiosk Outlined text field with a top label and a separate error message (convenience overload).
 */
@Composable
fun KyanOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    labelText: String? = null,
    placeholderText: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
) {
    Column(modifier = modifier) {
        if (labelText != null) {
            KyanFieldLabel(text = labelText, enabled = enabled)
        }

        KyanOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            isError = isError,
            placeholder = placeholderText?.let { { KyanFieldPlaceholder(text = it, style = textStyle) } },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            singleLine = singleLine,
            supportingText = kyanErrorSupportingTextOrNull(isError, errorMessage),
        )
    }
}

// =============================================================================
// 2. FILLED TEXT FIELD (تکست‌فیلد پرشده/بدون Border)
// =============================================================================

/**
 * Base kiosk Filled text field without an outline and with a solid background.
 */
@Composable
fun KyanFilledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    shape: Shape = KyanTextFieldDefaults.filledShape,
    colors: TextFieldColors = KyanTextFieldDefaults.filledColors(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    // Focus-aware border: the field was fully flat before (transparent indicator at every
    // state), so there was no visual cue it was interactive until you tapped it. A thin
    // border now, a highlighted one on focus — same TextField, same behavior, just drawn
    // with an outer border since Material3's TextField indicator is a bottom line only.
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }
    val borderWidth = if (isFocused || isError) 1.5.dp else 1.dp

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.border(BorderStroke(borderWidth, borderColor), shape),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors,
    )
}

/**
 * Kiosk Filled text field with a top label and a separate error message (convenience overload).
 */
@Composable
fun KyanFilledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    labelText: String? = null,
    placeholderText: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
) {
    Column(modifier = modifier) {
        if (labelText != null) {
            KyanFieldLabel(text = labelText, enabled = enabled)
        }

        KyanFilledTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            isError = isError,
            placeholder = placeholderText?.let { { KyanFieldPlaceholder(text = it, style = textStyle) } },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            singleLine = singleLine,
            supportingText = kyanErrorSupportingTextOrNull(isError, errorMessage),
        )
    }
}

// =============================================================================
// 3. SHARED INTERNAL PIECES
// =============================================================================

@Composable
private fun KyanFieldLabel(text: String, enabled: Boolean) {
    val dimens = KyanTheme.dimens
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) {
            MaterialTheme.colorScheme.onBackground
        } else {
            MaterialTheme.colorScheme.onBackground.copy(
                alpha = KyanTextFieldDefaults.DISABLED_TEXT_ALPHA,
            )
        },
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
}

/** Placeholder text composable shared by both convenience overloads. */
@Composable
private fun KyanFieldPlaceholder(
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
            alpha = KyanTextFieldDefaults.PLACEHOLDER_ALPHA,
        ),
        textAlign = style.textAlign,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Error supporting-text composable shared by both convenience overloads. */
@Composable
private fun KyanFieldErrorSupportingText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun kyanErrorSupportingTextOrNull(
    isError: Boolean,
    errorMessage: String?,
): @Composable (() -> Unit)? {
    return if (isError && errorMessage != null) {
        { KyanFieldErrorSupportingText(message = errorMessage) }
    } else {
        null
    }
}

// =============================================================================
// 4. DEFAULTS & CONFIGURATIONS
// =============================================================================

object KyanTextFieldDefaults {
    val outlinedShape: Shape
        @Composable
        get() = RoundedCornerShape(KyanTheme.dimens.radiusMedium / 1.5f)

    // Slightly larger radius than before — a softer, friendlier shape for a field
    // that now also carries a visible border (sharp corners + visible border read harsher).
    val filledShape: Shape
        @Composable
        get() = RoundedCornerShape(KyanTheme.dimens.radiusMedium * 1.2f)

    const val PLACEHOLDER_ALPHA = 0.6f
    const val DISABLED_TEXT_ALPHA = 0.38f

    @Composable
    fun outlinedColors(): TextFieldColors {
        // Was hardcoded Color.White before — broke dark theme (field stayed white
        // no matter the theme). Now follows the color scheme like everything else.
        return TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            errorIndicatorColor = MaterialTheme.colorScheme.error,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    @Composable
    fun filledColors(): TextFieldColors {
        // Subtle focus feedback on the container too (not just the border added above):
        // focused state gets a faint primary tint instead of looking identical to idle.
        return TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,

            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
            errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.12f),

            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,

            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// =============================================================================
// 5. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanOutlinedTextFieldPersianPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            KyanOutlinedTextField(
                value = "۰۹۱۲۳۴۵۶۷۸۹",
                onValueChange = {},
                labelText = "شماره همراه",
                placeholderText = "مثلاً ۰۹۱۲۳۴۵۶۷۸۹",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun KyanFilledTextFieldImageStylePreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            KyanFilledTextField(
                value = "",
                onValueChange = {},
                placeholderText = "Server Host",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun KyanFilledTextFieldSearchPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            KyanFilledTextField(
                value = "",
                onValueChange = {},
                placeholderText = "جستجوی محصول...",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}
