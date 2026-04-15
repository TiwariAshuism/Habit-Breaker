package com.example.habitbreaker.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.habitbreaker.presentation.mvi.MviHost
import kotlinx.coroutines.flow.Flow

/**
 * Collects one-shot [MviHost.effects] in composition scope. Place next to the screen root.
 */
@Composable
fun <Effect : Any> MviEffectCollector(
    effects: Flow<Effect>,
    onEffect: suspend (Effect) -> Unit,
) {
    LaunchedEffect(effects) {
        effects.collect { onEffect(it) }
    }
}

/**
 * Overload that reads effects from a [MviHost] (e.g. [com.habitbreaker.presentation.mvi.BaseMviViewModel]).
 */
@Composable
fun <State : Any, Intent : Any, Effect : Any> MviEffectCollector(
    host: MviHost<State, Intent, Effect>,
    onEffect: suspend (Effect) -> Unit,
) {
    LaunchedEffect(host) {
        host.effects.collect { onEffect(it) }
    }
}
