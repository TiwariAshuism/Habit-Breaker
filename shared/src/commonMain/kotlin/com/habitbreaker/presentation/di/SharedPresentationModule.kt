package com.habitbreaker.presentation.di

import com.habitbreaker.data.repository.InMemoryHabitRepository
import com.habitbreaker.data.repository.StubSubscriptionRepository
import com.habitbreaker.domain.clock.SystemTimeProvider
import com.habitbreaker.domain.clock.TimeProvider
import com.habitbreaker.domain.repository.HabitRepository
import com.habitbreaker.domain.repository.SubscriptionRepository
import com.habitbreaker.presentation.home.HomeViewModel
import com.habitbreaker.presentation.onboarding.OnboardingViewModel
import com.habitbreaker.presentation.paywall.PaywallViewModel
import com.habitbreaker.presentation.stats.StatsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Koin bindings for shared ViewModels and stub repositories (swap for SQLDelight + RC).
 */
val sharedPresentationModule = module {
    singleOf(::SystemTimeProvider) bind TimeProvider::class
    singleOf(::InMemoryHabitRepository) bind HabitRepository::class
    singleOf(::StubSubscriptionRepository) bind SubscriptionRepository::class
    factory { HomeViewModel(get(), get()) }
    factory { OnboardingViewModel(get(), get()) }
    factory { StatsViewModel(get()) }
    factory { PaywallViewModel(get()) }
}
