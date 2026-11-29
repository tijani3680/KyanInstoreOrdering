package com.kyansoftco.instore.ordering.feature.inspector.impl

import com.kyansoftco.instore.ordering.core.domain.api.InspectorRepository
import com.kyansoftco.instore.ordering.core.ui.base.BaseViewModel
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.BackClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.ClearAllLogs
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.CrashItemClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.Init
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.NetworkItemClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorEffect.BackToPreviousScreen
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorEffect.ShowSuccessToast
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorMutation.LogsLoaded
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorMutation.ToggleCrashExpanded
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorMutation.ToggleNetworkExpanded
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class InspectorViewModel @Inject constructor(
    private val inspectorRepository: InspectorRepository,
) :
    BaseViewModel<InspectorState, InspectorAction, InspectorEffect, InspectorMutation>() {
    override fun initialState(): InspectorState = InspectorState.Init()
    override fun handleAction(
        action: InspectorAction,
        currentState: InspectorState,
    ): Flow<InspectorMutation> = flow {
        when (action) {
            Init -> combine(
                inspectorRepository.getNetworkLogs(),
                inspectorRepository.getCrashLogs(),
            ) { networks, crashes ->
                LogsLoaded(networks, crashes)
            }.collect { mutation ->
                changeState(mutation)
            }

            BackClicked -> emitEffect(BackToPreviousScreen)

            ClearAllLogs -> {
                inspectorRepository.clearAllLogs()
                emitEffect(ShowSuccessToast("تمام لاگ‌ها با موفقیت پاک شدند."))
            }

            is CrashItemClicked -> changeState(ToggleCrashExpanded(crashId = action.crashId))

            is NetworkItemClicked -> changeState(ToggleNetworkExpanded(routePath = action.routePath))
        }
    }
}
