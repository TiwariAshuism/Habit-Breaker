package com.habitbreaker.presentation.paywall

sealed interface PaywallIntent {
    data object Appeared : PaywallIntent
    data object Purchase : PaywallIntent
    data object Restore : PaywallIntent
    data object Dismiss : PaywallIntent
}
