package com.habitbreaker.presentation.stats

import com.habitbreaker.domain.model.RelapseListItem

data class StatsUiState(
    val isLoading: Boolean = false,
    val currentStreakMs: Long = 0L,
    val longestStreakMs: Long = 0L,
    val totalRelapses: Int = 0,
    val recentRelapses: List<RelapseListItem> = emptyList(),
    val errorMessage: String? = null,
)
