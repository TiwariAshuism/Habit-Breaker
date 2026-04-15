package com.example.habitbreaker

import android.app.Application
import android.util.Log
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

/**
 * Initializes RevenueCat using [BuildConfig.REVENUECAT_API_KEY] from Gradle.
 * The key is supplied via root [local.properties] (see [local.properties.example])
 * and is never committed.
 */
class HabitBreakerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val key = BuildConfig.REVENUECAT_API_KEY
        if (key.isBlank()) {
            Log.w(
                TAG,
                "RevenueCat: missing REVENUECAT_API_KEY_ANDROID in local.properties — " +
                        "subscriptions disabled until configured.",
            )
            return
        }
        Purchases.configure(
            PurchasesConfiguration.Builder(this, key).build(),
        )
    }

    private companion object {
        const val TAG = "HabitBreaker"
    }
}
