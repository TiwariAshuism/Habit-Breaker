package com.habitbreaker.presentation.home

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object NeedsOnboarding : HomeUiState
    data class Active(
        val habitName: String,
        val streakMs: Long,
        val statusLine: String,
        val nextMilestoneLabel: String,
        val streakDisplay: String,
        val milestoneProgress: Float,
    ) : HomeUiState

    data class ConfirmingSlip(
        val streakSummary: String,
    ) : HomeUiState

    data class PostSlip(
        val brokenStreakMs: Long,
        val wasPersonalBest: Boolean,
    ) : HomeUiState

    data class MilestoneCelebration(
        val milestoneLabel: String,
    ) : HomeUiState
}
