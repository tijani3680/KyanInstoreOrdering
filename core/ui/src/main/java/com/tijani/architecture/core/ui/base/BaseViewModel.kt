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
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass

abstract class BaseViewModel<S : State, A : Action<S>, E : Effect, M : Mutation<S>> :
    ViewModel() {

    private val cancelableMap = ConcurrentHashMap<KClass<out A>, Job>()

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
            .onEach { action -> dispatch(action) }
            .launchIn(viewModelScope)
    }

    private fun dispatch(action: A) {
        val scope = provideScopeForAction(action)
        handleAction(action, state.value)
            .onEach(::changeState)
            .onCompletion { releaseScope(action, scope) }
            .launchIn(scope)
    }

    private fun provideScopeForAction(action: A): CoroutineScope {
        if (!action.isCancellable()) return viewModelScope
        cancelableMap[action::class]?.cancel()
        val job = Job(viewModelScope.coroutineContext[Job])
        cancelableMap[action::class] = job
        return viewModelScope + job
    }

    private fun releaseScope(action: A, scope: CoroutineScope) {
        if (!action.isCancellable()) return
        val job = scope.coroutineContext[Job] ?: return
        cancelableMap.remove(action::class, job)
    }

    abstract fun handleAction(action: A, currentState: S): Flow<M>

    abstract fun initialState(): S

    protected fun changeState(mutation: M) {
        mutableState.update { currentState -> mutation.reduce(currentState) }
    }

    protected fun emitEffect(effect: E) {
        mutableEffect.tryEmit(effect)
    }

    fun emitAction(action: A) {
        if (action.isRegistered(state.value)) {
            mutableAction.tryEmit(action)
        }
    }

    fun cancelAction(action: A) {
        cancelableMap.remove(action::class)?.cancel()
    }
}
