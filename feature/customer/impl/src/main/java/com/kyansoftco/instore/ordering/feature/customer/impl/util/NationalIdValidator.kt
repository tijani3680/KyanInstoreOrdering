package com.kyansoftco.instore.ordering.feature.customer.impl.util

/** Validation failures for an Iranian national ID. */
internal enum class NationalIdError {
    /** Input is blank. */
    Empty,

    /** Input has fewer than [NationalIdValidator.MIN_LENGTH] or more than [NationalIdValidator.LENGTH] digits. */
    InvalidLength,

    /** Right length, but all digits are the same or the check digit doesn't match. */
    Invalid,
}

/**
 * Iranian national ID (کد ملی) helpers.
 *
 * Rules:
 *  1. 10 digits. Shorter codes of 8 or 9 digits are accepted too: their leading zeros were
 *     dropped (e.g. when the ID was stored as a number), so they are padded back to 10 digits
 *     with [normalize] before anything else happens.
 *  2. Not all digits equal (e.g. 1111111111).
 *  3. Check digit: with s = Σ(digit[i] * (10 - i)) for i in 0..8 and r = s % 11,
 *     the 10th digit must be r when r < 2, otherwise 11 - r.
 */
internal object NationalIdValidator {

    const val LENGTH = 10

    /** Shortest input that is still accepted (and padded to [LENGTH]). */
    const val MIN_LENGTH = 8

    private const val CHECKSUM_MODULO = 11
    private const val CHECKSUM_THRESHOLD = 2

    /** @return `null` when [input] is a valid national ID, otherwise the reason it isn't. */
    fun validate(input: String): NationalIdError? {
        val latin = input.toLatinDigits()

        if (latin.isBlank()) return NationalIdError.Empty
        if (!latin.all { it in '0'..'9' }) return NationalIdError.InvalidLength

        val id = padLeadingZeros(latin)
        if (id.length != LENGTH) return NationalIdError.InvalidLength
        if (id.all { it == id.first() }) return NationalIdError.Invalid

        val checkDigit = id[LENGTH - 1].digitToInt()
        val sum = (0 until LENGTH - 1).sumOf { index ->
            id[index].digitToInt() * (LENGTH - index)
        }
        val remainder = sum % CHECKSUM_MODULO
        val expected = if (remainder < CHECKSUM_THRESHOLD) remainder else CHECKSUM_MODULO - remainder

        return if (checkDigit == expected) null else NationalIdError.Invalid
    }

    /** Converts Persian/Arabic-Indic digits to Latin, drops non-digits and caps to [LENGTH]. */
    fun sanitize(input: String): String =
        input.toLatinDigits().filter { it in '0'..'9' }.take(LENGTH)

    /**
     * Canonical 10-digit form of [input]: sanitized, and codes of [MIN_LENGTH]..9 digits are
     * left-padded with zeros. Use this for the value you send to the server.
     */
    fun normalize(input: String): String = padLeadingZeros(sanitize(input))

    private fun padLeadingZeros(digits: String): String =
        if (digits.length in MIN_LENGTH until LENGTH) digits.padStart(LENGTH, '0') else digits
}

private const val PERSIAN_ZERO = '\u06F0'
private const val ARABIC_INDIC_ZERO = '\u0660'

/** Maps Persian (۰-۹) and Arabic-Indic (٠-٩) digits to Latin (0-9); other chars are untouched. */
internal fun String.toLatinDigits(): String = map { char ->
    when (char) {
        in PERSIAN_ZERO..(PERSIAN_ZERO + 9) -> '0' + (char - PERSIAN_ZERO)
        in ARABIC_INDIC_ZERO..(ARABIC_INDIC_ZERO + 9) -> '0' + (char - ARABIC_INDIC_ZERO)
        else -> char
    }
}.joinToString(separator = "")
