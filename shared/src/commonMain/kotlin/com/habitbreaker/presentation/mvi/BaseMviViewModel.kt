package com.habitbreaker.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Shared MVI wiring: one [StateFlow] for render, one cold [Flow] for one-off effects.
 *
 * Subclasses implement [dispatch] to handle [Intent]s; use [setState] for synchronous updates and
 * [sendEffect] for one-shot [Effect]s (navigation, toasts, side channels).
 */
abstract class BaseMviViewModel<State : Any, Intent : Any, Effect : Any>(
    initialState: State,
) : ViewModel(), MviHost<State, Intent, Effect> {

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<State> = _state.asStateFlow()

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    override val effects: Flow<Effect> = effectChannel.receiveAsFlow()

    protected fun setState(reducer: State.() -> State) {
        _state.value = _state.value.reducer()
    }

    protected fun sendEffect(effect: Effect) {
        viewModelScope.launch {
            effectChannel.send(effect)
        }
    }

    abstract override fun dispatch(intent: Intent)
}
