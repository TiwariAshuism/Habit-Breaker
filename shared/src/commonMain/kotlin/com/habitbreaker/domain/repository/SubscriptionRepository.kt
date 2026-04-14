package com.habitbreaker.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * RevenueCat-backed entitlement; [observeIsPro] drives paywall visibility.
 */
interface SubscriptionRepository {
    fun observeIsPro(): Flow<Boolean>

    suspend fun purchasePro()

    suspend fun restorePurchases()
}
