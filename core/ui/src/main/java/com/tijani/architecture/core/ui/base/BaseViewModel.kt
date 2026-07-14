package com.tijani.architecture.core.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.plus
import kotlin.reflect.KClass

abstract class BaseViewModel<S : State, A : Action<S>, E : Effect, M : Mutation<S, E>> :
    ViewModel() {

    private val cancelableMap = mutableMapOf<KClass<out A>, Job>()

    private val mutableState = MutableStateFlow(initialState())
    val state: StateFlow<S> = mutableState.asStateFlow()

    private val mutableEffect = MutableSharedFlow<E>(
        replay = 0,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
        extraBufferCapacity = 64,
    )
    val effect: SharedFlow<E> = mutableEffect.asSharedFlow()

    private val mutableAction = MutableSharedFlow<A>(
        replay = 0,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
        extraBufferCapacity = 64,
    )

    init {
        mutableAction
            .onEach { action ->
                val scope = provideScopeForAction(action)
                observe(action, scope)
            }
            .launchIn(viewModelScope)
    }

    private fun provideScopeForAction(action: A): CoroutineScope =
        if (action.isCancellable()) {
            val job = Job(viewModelScope.coroutineContext[Job])
            (viewModelScope + job).also { cancelableMap[action::class] = job }
        } else {
            viewModelScope
        }

    private fun observe(action: A, scope: CoroutineScope) {
//  Dispatch the action directly to the ViewModel's internal method.
        handleAction(action, state.value)
            .onEach { mutation ->
                changeState(mutation)
                sendEffect(mutation)
            }
            .onCompletion {
                if (action.isCancellable()) cancelableMap.remove(action::class)
            }
            .launchIn(scope)
    }

    abstract fun handleAction(action: A, currentState: S): Flow<M>

    abstract fun initialState(): S

    private fun sendEffect(mutation: M) {
        mutation.reduce()?.let { mutableEffect.tryEmit(it) }
    }

    private fun changeState(mutation: M) {
        mutableState.update { currentState -> mutation.reduce(currentState) }
    }

    fun emitAction(action: A) {
        if (action.isRegistered(state.value)) {
            mutableAction.tryEmit(action)
        }
    }

    fun cancelAction(action: A) {
        cancelableMap[action::class]?.cancel()
        cancelableMap.remove(action::class)
    }
}
