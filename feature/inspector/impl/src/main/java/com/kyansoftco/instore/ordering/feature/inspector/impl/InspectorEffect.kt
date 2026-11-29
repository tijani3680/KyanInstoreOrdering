package com.kyansoftco.instore.ordering.feature.inspector.impl

import com.kyansoftco.instore.ordering.core.ui.base.Effect

sealed interface InspectorEffect : Effect {
    data object BackToPreviousScreen : InspectorEffect
    data class ShowSuccessToast(val message: String) : InspectorEffect
    data class ShowError(val message: String) : InspectorEffect
}
