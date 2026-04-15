package com.habitbreaker.presentation.onboarding

import androidx.lifecycle.viewModelScope
import com.habitbreaker.domain.clock.TimeProvider
import com.habitbreaker.domain.model.HabitPreset
import com.habitbreaker.domain.repository.HabitRepository
import com.habitbreaker.presentation.mvi.BaseMviViewModel
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) : BaseMviViewModel<OnboardingUiState, OnboardingIntent, OnboardingEffect>(
    OnboardingUiState(),
) {

    override fun dispatch(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.SelectPreset -> setState {
                copy(selectedPreset = intent.preset, errorMessage = null)
            }

            is OnboardingIntent.CustomNameChanged -> setState {
                copy(customName = intent.name, errorMessage = null)
            }

            OnboardingIntent.TapStart -> startHabit()
        }
    }

    private fun startHabit() {
        val name = resolvedHabitName()
        if (name.isBlank()) {
            sendEffect(OnboardingEffect.ShowError("Enter a habit name."))
            return
        }
        setState { copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                habitRepository.saveOnboardingAndStart(
                    name = name,
                    startedAtEpochMs = timeProvider.nowEpochMs(),
                )
                setState { copy(isLoading = false) }
                sendEffect(OnboardingEffect.NavigateHome)
            } catch (e: Exception) {
                setState {
                    copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Could not start.",
                    )
                }
                sendEffect(
                    OnboardingEffect.ShowError(
                        e.message ?: "Could not start.",
                    ),
                )
            }
        }
    }

    private fun resolvedHabitName(): String {
        val s = state.value
        return when (s.selectedPreset) {
            HabitPreset.CUSTOM -> s.customName.trim()
            else -> s.selectedPreset.displayName
        }
    }
}
