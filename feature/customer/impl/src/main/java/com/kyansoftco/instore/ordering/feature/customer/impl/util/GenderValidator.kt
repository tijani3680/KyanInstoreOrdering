package com.kyansoftco.instore.ordering.feature.customer.impl.util

import com.kyansoftco.instore.ordering.core.model.Gender

/** Validation failures for the gender choice. */
enum class GenderError {
    /** Nothing is selected. */
    NotSelected,
}

object GenderValidator {

    /** @return `null` when a gender is selected, otherwise the reason it isn't. */
    fun validate(gender: Gender?): GenderError? =
        if (gender == null) GenderError.NotSelected else null
}
