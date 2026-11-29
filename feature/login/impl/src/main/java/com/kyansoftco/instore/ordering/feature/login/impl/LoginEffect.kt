package com.kyansoftco.instore.ordering.feature.login.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface LoginEffect : Effect {
    data object NavigateAfterSuccess : LoginEffect
    data class ShowError(val message: String) : LoginEffect
}
