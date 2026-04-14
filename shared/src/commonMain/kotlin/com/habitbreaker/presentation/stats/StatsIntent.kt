package com.habitbreaker.presentation.stats

sealed interface StatsIntent {
    data object Appeared : StatsIntent
    data object Refresh : StatsIntent
}
