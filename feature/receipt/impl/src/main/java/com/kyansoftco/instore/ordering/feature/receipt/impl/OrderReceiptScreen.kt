package com.kyansoftco.instore.ordering.feature.receipt.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.ShowError
import kotlinx.coroutines.launch

// =============================================================================
// SCREEN
// =============================================================================

@Composable
fun OrderReceiptScreen(
    modifier: Modifier = Modifier,
    viewModel: OrderReceiptViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }
            }
        },
        onStart = { },
    ) { state, emit, _ ->
        val uiState = state as? OrderReceiptState.ShowOrderReceipt ?: return@BaseScreen
    }
}
