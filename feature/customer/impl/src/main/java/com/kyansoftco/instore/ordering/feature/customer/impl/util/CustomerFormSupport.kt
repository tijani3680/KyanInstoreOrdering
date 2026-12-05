package com.kyansoftco.instore.ordering.feature.customer.impl.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import java.text.NumberFormat

/** Shared building blocks for the customer search card and the create-customer dialog. */

@Composable
internal fun NationalIdError.message(): String = when (this) {
    NationalIdError.Empty -> stringResource(string.feature_customer_api_customer_national_id_error_empty)

    NationalIdError.InvalidLength ->
        stringResource(
            string.feature_customer_api_customer_national_id_error_length,
            NationalIdValidator.LENGTH,
        )

    NationalIdError.Invalid -> stringResource(string.feature_customer_api_customer_national_id_error_invalid)
}

/** Locale-aware number formatter without grouping (shared by counters and the digit display). */
@Composable
internal fun rememberLocalizedNumberFormat(): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        NumberFormat.getInstance(locale).apply { isGroupingUsed = false }
    }
}

/**
 * Displays Latin digits using the current locale's numerals (Persian for `fa`).
 * Mapping is 1:1 per character, so cursor offsets are unchanged. Falls back to no
 * transformation if the locale's digits are not single characters.
 */
@Composable
internal fun rememberLocalizedDigitsTransformation(numberFormat: NumberFormat): VisualTransformation {
    return remember(numberFormat) {
        val localizedDigits = (0..9).map { numberFormat.format(it) }

        if (localizedDigits.any { it.length != 1 }) {
            VisualTransformation.None
        } else {
            VisualTransformation { text ->
                val transformed = buildString {
                    text.text.forEach { char ->
                        append(if (char in '0'..'9') localizedDigits[char - '0'] else char.toString())
                    }
                }
                TransformedText(AnnotatedString(transformed), OffsetMapping.Identity)
            }
        }
    }
}
