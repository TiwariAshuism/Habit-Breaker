package com.habitbreaker.presentation.paywall

data class PaywallUiState(
    val isLoading: Boolean = false,
    val isPro: Boolean = false,
    val errorMessage: String? = null,
)
