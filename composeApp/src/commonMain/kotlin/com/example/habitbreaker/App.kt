package com.example.habitbreaker

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        // Test RevenueCat Paywall — switch back to demo UI when done testing
        PaywallScreen()
    }
}
