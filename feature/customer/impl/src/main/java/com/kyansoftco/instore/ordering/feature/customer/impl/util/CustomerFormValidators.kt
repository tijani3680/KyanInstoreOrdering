package com.kyansoftco.instore.ordering.feature.customer.impl.util

// =============================================================================
// PERSON NAME
// =============================================================================

/** Validation failures for a first/last name. */
enum class NameError {
    /** Input is blank. */
    Empty,

    /** Contains digits, or has no letters at all (e.g. "!!!"). */
    Invalid,
}

object PersonNameValidator {

    const val MAX_LENGTH = 50

    private val MULTIPLE_SPACES = Regex("\\s{2,}")

    private const val ARABIC_YEH = '\u064A'
    private const val ARABIC_ALEF_MAKSURA = '\u0649'
    private const val PERSIAN_YEH = '\u06CC'
    private const val ARABIC_KAF = '\u0643'
    private const val PERSIAN_KAF = '\u06A9'

    /**
     * Cleanup while the user is typing:
     *  - Arabic ي / ى / ك are replaced with the Persian ی / ی / ک, so the same name typed on
     *    different keyboards is stored (and searched) identically;
     *  - leading whitespace is dropped and runs of whitespace collapse to one space;
     *  - the length is capped to [MAX_LENGTH] (never splitting an emoji / surrogate pair).
     *
     * A single trailing space is kept on purpose, so the user can type a space between words.
     */
    fun sanitize(input: String): String =
        input
            .unifyPersianLetters()
            .trimStart()
            .replace(MULTIPLE_SPACES, " ")
            .capTo(MAX_LENGTH)

    /** Final form to submit: [sanitize]d and without trailing whitespace. */
    fun normalize(input: String): String = sanitize(input).trim()

    /** @return `null` when [input] is acceptable, otherwise the reason it isn't. */
    fun validate(input: String): NameError? {
        val name = input.trim()
        return when {
            name.isBlank() -> NameError.Empty
            name.any { it.isDigit() } -> NameError.Invalid
            name.none { it.isLetter() } -> NameError.Invalid
            else -> null
        }
    }

    private fun String.unifyPersianLetters(): String = map { char ->
        when (char) {
            ARABIC_YEH, ARABIC_ALEF_MAKSURA -> PERSIAN_YEH
            ARABIC_KAF -> PERSIAN_KAF
            else -> char
        }
    }.joinToString(separator = "")

    private fun String.capTo(max: Int): String {
        if (length <= max) return this
        val cut = take(max)
        return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
    }
}

// =============================================================================
// PHONE NUMBER
// =============================================================================

/** Validation failures for an Iranian mobile number. */
enum class PhoneNumberError {
    /** Input is blank. */
    Empty,

    /** Not 11 digits, or doesn't start with 09. */
    Invalid,
}

/**
 * Iranian mobile number helpers. A valid number is exactly 11 digits starting with "09"
 * (e.g. 09121234567). Landline numbers are intentionally not accepted.
 *
 * A 10-digit number that starts with 9 (the leading 0 was left out, e.g. 9121234567) is
 * treated as 09121234567 by [validate] and [normalize].
 *
 * Operator prefixes (0910, 0935, …) are deliberately NOT checked: new ranges are added over
 * time, so a hard-coded list would eventually reject real numbers.
 */
object PhoneNumberValidator {

    const val LENGTH = 11

    private const val MOBILE_PREFIX = "09"
    private const val INTERNATIONAL_PLUS_PREFIX = "+98"
    private const val INTERNATIONAL_ZEROS_PREFIX = "0098"
    private const val NATIONAL_TRUNK_PREFIX = "0"

    /**
     * Converts Persian/Arabic-Indic digits to Latin, rewrites a pasted "+98…" / "0098…"
     * prefix to a leading "0", drops non-digits and caps to [LENGTH].
     */
    fun sanitize(input: String): String {
        val latin = input.trim().toLatinDigits()
        val normalized = when {
            latin.startsWith(INTERNATIONAL_PLUS_PREFIX) ->
                NATIONAL_TRUNK_PREFIX + latin.removePrefix(INTERNATIONAL_PLUS_PREFIX)

            latin.startsWith(INTERNATIONAL_ZEROS_PREFIX) ->
                NATIONAL_TRUNK_PREFIX + latin.removePrefix(INTERNATIONAL_ZEROS_PREFIX)

            else -> latin
        }
        return normalized.filter { it in '0'..'9' }.take(LENGTH)
    }

    /**
     * Canonical 11-digit form of [input] (sanitized, and a 10-digit number starting with 9
     * gets its leading 0 back). Use this for the value you send to the server.
     */
    fun normalize(input: String): String = restoreLeadingZero(sanitize(input))

    /** @return `null` when [input] is a valid mobile number, otherwise the reason it isn't. */
    fun validate(input: String): PhoneNumberError? {
        val latin = input.toLatinDigits()

        if (latin.isBlank()) return PhoneNumberError.Empty

        val phone = restoreLeadingZero(latin)
        val isValid = phone.length == LENGTH &&
            phone.all { it in '0'..'9' } &&
            phone.startsWith(MOBILE_PREFIX)

        return if (isValid) null else PhoneNumberError.Invalid
    }

    private fun restoreLeadingZero(digits: String): String =
        if (digits.length == LENGTH - 1 && digits.startsWith("9") && digits.all { it in '0'..'9' }) {
            NATIONAL_TRUNK_PREFIX + digits
        } else {
            digits
        }
}
