package com.habitbreaker.presentation.app

/**
 * Cross-screen navigation requested by shared ViewModels (consume on platform).
 */
sealed interface NavigationEffect {
    data object ToHome : NavigationEffect
    data object ToOnboarding : NavigationEffect
    data object ToStats : NavigationEffect
}
