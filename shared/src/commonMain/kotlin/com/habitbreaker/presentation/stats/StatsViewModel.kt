package com.habitbreaker.presentation.stats

import androidx.lifecycle.viewModelScope
import com.habitbreaker.domain.repository.HabitRepository
import com.habitbreaker.presentation.mvi.BaseMviViewModel
import kotlinx.coroutines.launch

class StatsViewModel(
    private val habitRepository: HabitRepository,
) : BaseMviViewModel<StatsUiState, StatsIntent, Unit>(
    StatsUiState(isLoading = true),
) {

    override fun dispatch(intent: StatsIntent) {
        when (intent) {
            StatsIntent.Appeared,
            StatsIntent.Refresh,
                -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            try {
                val snap = habitRepository.statsSnapshot()
                val recent = habitRepository.recentRelapses(limit = 5)
                setState {
                    copy(
                        isLoading = false,
                        currentStreakMs = snap.currentStreakMs,
                        longestStreakMs = snap.longestStreakMs,
                        totalRelapses = snap.totalRelapses,
                        recentRelapses = recent,
                    )
                }
            } catch (e: Exception) {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Could not load stats.",
                    )
                }
            }
        }
    }
}
