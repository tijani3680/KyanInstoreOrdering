package com.tijani.architecture.core.ui.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun <S : State, A : Action<S>, E : Effect, VM : BaseViewModel<S, A, E, *>> BaseScreen(
    viewModel: VM,
    handleEffect: (E) -> Unit,
    onStart: (suspend (emit: (A) -> Unit) -> Unit)? = null,
    onStop: (suspend (emit: (A) -> Unit) -> Unit)? = null,
    content: @Composable (
        state: S,
        emitAction: (A) -> Unit,
        cancelAction: (A) -> Unit,
    ) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // The latest handleEffect, even if the screen recomposed with a new lambda after collecting began.
    val currentHandleEffect by rememberUpdatedState(handleEffect)
    LaunchedEffect(viewModel, lifecycleOwner) {
        // Only while the screen is visible: effects sent in the background wait in the ViewModel's
        // buffer until the user is back, instead of navigating behind their back.
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Handle each effect in the same frame it is received, so it cannot be lost if the
            // screen is torn down between receiving and handling it.
            withContext(Dispatchers.Main.immediate) {
                viewModel.effect.collect { effect -> currentHandleEffect(effect) }
            }
        }
    }

    LaunchedEffect(Unit) {
        onStart?.invoke(viewModel::emitAction)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Event.ON_STOP) {
                coroutineScope.launch {
                    onStop?.invoke(viewModel::emitAction)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    content(state, viewModel::emitAction, viewModel::cancelAction)
}
