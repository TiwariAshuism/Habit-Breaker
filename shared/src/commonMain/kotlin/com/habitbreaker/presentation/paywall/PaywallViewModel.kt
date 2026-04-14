package com.habitbreaker.presentation.paywall

import androidx.lifecycle.viewModelScope
import com.habitbreaker.domain.repository.SubscriptionRepository
import com.habitbreaker.presentation.mvi.BaseMviViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PaywallViewModel(
    private val subscriptionRepository: SubscriptionRepository,
) : BaseMviViewModel<PaywallUiState, PaywallIntent, PaywallEffect>(
    PaywallUiState(),
) {

    private var observing = false

    override fun dispatch(intent: PaywallIntent) {
        when (intent) {
            PaywallIntent.Appeared -> subscribePro()
            PaywallIntent.Purchase -> purchase()
            PaywallIntent.Restore -> restore()
            PaywallIntent.Dismiss -> sendEffect(PaywallEffect.Close)
        }
    }

    private fun subscribePro() {
        if (observing) return
        observing = true
        viewModelScope.launch {
            subscriptionRepository.observeIsPro().collectLatest { pro ->
                setState { copy(isPro = pro) }
                if (pro) {
                    sendEffect(PaywallEffect.Close)
                }
            }
        }
    }

    private fun purchase() {
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            try {
                subscriptionRepository.purchasePro()
                setState { copy(isLoading = false) }
            } catch (e: Exception) {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Purchase failed.",
                    )
                }
                sendEffect(
                    PaywallEffect.ShowMessage(
                        e.message ?: "Purchase failed.",
                    ),
                )
            }
        }
    }

    private fun restore() {
        viewModelScope.launch {
            setState { copy(isLoading = true, errorMessage = null) }
            try {
                subscriptionRepository.restorePurchases()
                setState { copy(isLoading = false) }
            } catch (e: Exception) {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Restore failed.",
                    )
                }
            }
        }
    }
}
