package com.habitbreaker.presentation.onboarding

sealed interface OnboardingEffect {
    data object NavigateHome : OnboardingEffect
    data class ShowError(val message: String) : OnboardingEffect
}
