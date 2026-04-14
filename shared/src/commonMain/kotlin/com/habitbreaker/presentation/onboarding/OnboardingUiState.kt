package com.habitbreaker.presentation.onboarding

import com.habitbreaker.domain.model.HabitPreset

data class OnboardingUiState(
    val isLoading: Boolean = false,
    val selectedPreset: HabitPreset = HabitPreset.SMOKING,
    val customName: String = "",
    val errorMessage: String? = null,
)
