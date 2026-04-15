package com.habitbreaker.presentation.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Optional marker for UI state types. Implement on your `*UiState` when you want a clear MVI boundary.
 */
interface MviState

/**
 * Optional marker for user/system action types (`*Intent`).
 */
interface MviIntent

/**
 * Optional marker for one-shot events (`*Effect`): navigation, snackbars, analytics, etc.
 */
interface MviEffect

/**
 * Contract for any MVI presenter: hot [state], cold [effects], and a single [dispatch] entry.
 * [BaseMviViewModel] implements this; fake implementations are useful in tests and previews.
 */
interface MviHost<State : Any, Intent : Any, Effect : Any> {
    val state: StateFlow<State>
    val effects: Flow<Effect>
    fun dispatch(intent: Intent)
}
