package com.kyansoftco.instore.ordering.core.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass

abstract class BaseViewModel<S : State, A : Action<S>, E : Effect, M : Mutation<S>> : ViewModel() {
    /** The running job of each cancellable action type; only the latest one per type is kept. */
    private val cancellableJobs = ConcurrentHashMap<KClass<out A>, Job>()

    private val mutableState = MutableStateFlow(initialState())
    val state: StateFlow<S> = mutableState.asStateFlow()

    // A Channel, not a SharedFlow: an effect sent while no screen is collecting (e.g. during a
    // rotation, when the screen is recreated but the ViewModel is not) waits in the buffer until
    // the next screen collects it, and each effect is received exactly once.
    // See BaseViewModelEffectTest.
    private val effectChannel = Channel<E>(Channel.BUFFERED)
    val effect: Flow<E> = effectChannel.receiveAsFlow()

    abstract fun handleAction(action: A, currentState: S): Flow<M>

    abstract fun initialState(): S

    /**
     * Called when [handleAction]'s flow fails. The default rethrows, i.e. the app crashes exactly as
     * it would without this hook, so no error is ever swallowed silently. Override it to turn the
     * error into state or an effect the user can see.
     */
    protected open fun onActionError(action: A, throwable: Throwable): Unit = throw throwable

    protected fun changeState(mutation: M) {
        mutableState.update { currentState -> mutation.reduce(currentState) }
    }

    protected fun emitEffect(effect: E) {
        effectChannel.trySend(effect)
    }

    /**
     * Runs [action] straight away, in call order. There is no queue in between, so an action can't
     * be dropped, even one sent right after the ViewModel is created. See BaseViewModelActionTest.
     */
    fun emitAction(action: A) {
        if (action.isRegistered(state.value)) {
            dispatch(action)
        }
    }

    fun cancelAction(action: A) {
        cancellableJobs.remove(action::class)?.cancel()
    }

    private fun dispatch(action: A) {
        // A newer action of a cancellable type replaces the one still running.
        if (action.isCancellable()) cancellableJobs.remove(action::class)?.cancel()

        // The job launchIn returns completes by itself when the action ends, so nothing is left
        // behind on viewModelScope.
        val job = handleAction(action, state.value)
            .onEach(::changeState)
            .catch { throwable ->
                // Cancellation is how a newer action stops this one; it is not an error.
                if (throwable is CancellationException) throw throwable
                onActionError(action, throwable)
            }
            .launchIn(viewModelScope)

        if (action.isCancellable()) {
            cancellableJobs[action::class] = job
            // Conditional remove: a newer job of the same type must stay registered.
            job.invokeOnCompletion { cancellableJobs.remove(action::class, job) }
        }
    }
}
