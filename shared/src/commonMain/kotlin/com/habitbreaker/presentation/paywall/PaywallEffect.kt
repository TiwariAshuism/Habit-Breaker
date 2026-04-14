package com.habitbreaker.presentation.paywall

sealed interface PaywallEffect {
    data object Close : PaywallEffect
    data class ShowMessage(val text: String) : PaywallEffect
}
