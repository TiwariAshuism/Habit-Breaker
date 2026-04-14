package com.habitbreaker.data.repository

import com.habitbreaker.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Placeholder until RevenueCat is wired; toggles [isPro] for tests.
 */
class StubSubscriptionRepository(
    initialPro: Boolean = false,
) : SubscriptionRepository {

    private val pro = MutableStateFlow(initialPro)

    override fun observeIsPro(): Flow<Boolean> = pro

    override suspend fun purchasePro() {
        pro.value = true
    }

    override suspend fun restorePurchases() {
        // No-op in stub.
    }
}
