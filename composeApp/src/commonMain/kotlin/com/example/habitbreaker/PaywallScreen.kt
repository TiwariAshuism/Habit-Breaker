package com.example.habitbreaker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.revenuecat.purchases.kmp.ui.revenuecatui.Paywall
import com.revenuecat.purchases.kmp.ui.revenuecatui.PaywallOptions

/**
 * RevenueCat dashboard paywall (Compose). For testing — requires Purchases configured and a paywall in the dashboard.
 */
@Composable
fun PaywallScreen() {
    var showPaywall by remember { mutableStateOf(true) }
    if (showPaywall) {
        Paywall(
            options = PaywallOptions.Builder(dismissRequest = { showPaywall = false })
                .apply { shouldDisplayDismissButton = true }
                .build(),
        )
    }
}
