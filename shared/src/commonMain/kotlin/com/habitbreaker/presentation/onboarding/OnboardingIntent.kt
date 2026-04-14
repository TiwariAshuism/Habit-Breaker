package com.habitbreaker.presentation.onboarding

import com.habitbreaker.domain.model.HabitPreset

sealed interface OnboardingIntent {
    data class SelectPreset(val preset: HabitPreset) : OnboardingIntent
    data class CustomNameChanged(val name: String) : OnboardingIntent
    data object TapStart : OnboardingIntent
}
