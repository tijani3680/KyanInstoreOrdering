package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.network.model.CountryCodeDto
import com.kyansoftco.instore.ordering.core.network.model.CreateCustomerRequestDto

/** Same values the backend uses for customers created here. */
private const val PHONE_COUNTRY_CODE = "98"
private const val ISO_COUNTRY_CODE = "IR"

/** Area code = the 3 digits after an optional leading 0 (same rule as the backend's regex). */
private val AREA_CODE_REGEX = Regex("""^0?(\d{3})""")

/**
 * Request for creating a customer.
 *
 * - `gender.value` is already the backend's salutation (Mr = 0, Mrs = 1).
 * - The phone number is split into area code and the rest, exactly like the backend does it.
 *
 * @throws IllegalArgumentException if [CustomerInfo.gender] is null: only customers created in the
 * app have a gender, and the backend requires one.
 */
internal fun CustomerInfo.asNetworkDto(): CreateCustomerRequestDto {
    val customerGender = requireNotNull(gender) { "A customer needs a gender to be created" }

    val digits = phoneNumber.toAsciiDigits()
    val areaCode = areaCodeOf(digits)

    return CreateCustomerRequestDto(
        gender = customerGender.value,
        firstName = firstName,
        lastName = lastName,
        nationalId = nationalId,
        countryCodeDto = CountryCodeDto(
            phoneNumberCountryCode = PHONE_COUNTRY_CODE,
            isoCountryCode = ISO_COUNTRY_CODE,
        ),
        areaCode = areaCode,
        phoneNumber = phoneNumberWithoutAreaCode(digits, areaCode),
    )
}

/** First 3 digits after an optional leading 0, or "" when there are none. */
private fun areaCodeOf(phoneNumber: String): String =
    AREA_CODE_REGEX.find(phoneNumber)?.groupValues?.get(1).orEmpty()

/** The phone number without its area code (and without the leading 0 in front of it). */
private fun phoneNumberWithoutAreaCode(phoneNumber: String, areaCode: String): String = when {
    phoneNumber.startsWith("0$areaCode") -> phoneNumber.substring(areaCode.length + 1)
    phoneNumber.startsWith(areaCode) -> phoneNumber.substring(areaCode.length)
    else -> phoneNumber
}

/**
 * Persian (۰-۹) and Arabic-Indic (٠-٩) digits become 0-9. The backend's regex (.NET `\d`) accepts
 * those digits, but Kotlin's `\d` only matches 0-9, so without this the split would silently fail
 * for a number typed with a Persian keyboard.
 */
private fun String.toAsciiDigits(): String = buildString(length) {
    for (char in this@toAsciiDigits) {
        val digit = Character.digit(char, 10)
        append(if (digit >= 0) '0' + digit else char)
    }
}
