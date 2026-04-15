package com.habitbreaker.presentation.home

import androidx.lifecycle.viewModelScope
import com.habitbreaker.domain.clock.TimeProvider
import com.habitbreaker.domain.engine.StreakFormatter
import com.habitbreaker.domain.milestone.MilestoneHelper
import com.habitbreaker.domain.model.Habit
import com.habitbreaker.domain.repository.HabitRepository
import com.habitbreaker.presentation.mvi.BaseMviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeViewModel(
    private val habitRepository: HabitRepository,
    private val timeProvider: TimeProvider,
) : BaseMviViewModel<HomeUiState, HomeIntent, HomeEffect>(HomeUiState.Loading) {

    private var habitJob: Job? = null
    private var tickerJob: Job? = null
    private var cachedHabit: Habit? = null
    private var lastStreakMsForMilestone: Long = 0L

    override fun dispatch(intent: HomeIntent) {
        when (intent) {
            HomeIntent.OnAppear -> attachHabitStream()
            HomeIntent.TapSlip -> onTapSlip()
            HomeIntent.ConfirmSlip -> onConfirmSlip()
            HomeIntent.CancelSlip -> onCancelSlip()
            HomeIntent.DismissPostSlip -> onDismissPostSlip()
            HomeIntent.DismissCelebration -> onDismissCelebration()
        }
    }

    private fun attachHabitStream() {
        habitJob?.cancel()
        habitJob = viewModelScope.launch {
            habitRepository.observePrimaryHabit().collectLatest { habit ->
                cachedHabit = habit
                when (state.value) {
                    is HomeUiState.PostSlip,
                    is HomeUiState.MilestoneCelebration,
                    is HomeUiState.ConfirmingSlip,
                        -> return@collectLatest

                    else -> Unit
                }
                if (habit == null) {
                    stopTicker()
                    setState { HomeUiState.NeedsOnboarding }
                } else {
                    val streak = (timeProvider.nowEpochMs() - habit.lastRelapseEpochMs)
                        .coerceAtLeast(0L)
                    lastStreakMsForMilestone = streak
                    setState { mapActive(habit, streak) }
                    startTicker()
                }
            }
        }
    }

    private fun onTapSlip() {
        val s = state.value
        if (s !is HomeUiState.Active) return
        stopTicker()
        setState {
            HomeUiState.ConfirmingSlip(
                streakSummary = StreakFormatter.format(s.streakMs),
            )
        }
    }

    private fun onCancelSlip() {
        val habit = cachedHabit ?: return
        val streak = (timeProvider.nowEpochMs() - habit.lastRelapseEpochMs)
            .coerceAtLeast(0L)
        lastStreakMsForMilestone = streak
        setState { mapActive(habit, streak) }
        startTicker()
    }

    private fun onConfirmSlip() {
        viewModelScope.launch {
            val recording = habitRepository.recordRelapse(timeProvider.nowEpochMs())
            sendEffect(HomeEffect.CancelPendingNotifications)
            sendEffect(HomeEffect.ScheduleRecoveryNotification)
            setState {
                HomeUiState.PostSlip(
                    brokenStreakMs = recording.brokenStreakMs,
                    wasPersonalBest = recording.wasLongestEver,
                )
            }
        }
    }

    private fun onDismissPostSlip() {
        val habit = cachedHabit ?: return
        val streak = (timeProvider.nowEpochMs() - habit.lastRelapseEpochMs)
            .coerceAtLeast(0L)
        lastStreakMsForMilestone = streak
        setState { mapActive(habit, streak) }
        startTicker()
    }

    private fun onDismissCelebration() {
        val habit = cachedHabit ?: return
        val streak = (timeProvider.nowEpochMs() - habit.lastRelapseEpochMs)
            .coerceAtLeast(0L)
        lastStreakMsForMilestone = streak
        setState { mapActive(habit, streak) }
        startTicker()
    }

    private fun mapActive(habit: Habit, streakMs: Long): HomeUiState.Active {
        val nextMs = MilestoneHelper.nextMilestoneMs(streakMs)
        val label = nextMs?.let { MilestoneHelper.labelForDurationMs(it) }
            ?: "next goal"
        return HomeUiState.Active(
            habitName = habit.name,
            streakMs = streakMs,
            statusLine = "You are clean",
            nextMilestoneLabel = label,
            streakDisplay = StreakFormatter.format(streakMs),
            milestoneProgress = MilestoneHelper.progressToNext(streakMs),
        )
    }

    private fun startTicker() {
        stopTicker()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                if (state.value !is HomeUiState.Active) continue
                val h = cachedHabit ?: continue
                val streak = (timeProvider.nowEpochMs() - h.lastRelapseEpochMs)
                    .coerceAtLeast(0L)
                val crossed = MilestoneHelper.crossedMilestone(
                    lastStreakMsForMilestone,
                    streak,
                )
                lastStreakMsForMilestone = streak
                if (crossed != null) {
                    sendEffect(HomeEffect.RescheduleNotifications)
                    setState {
                        HomeUiState.MilestoneCelebration(
                            milestoneLabel = MilestoneHelper.labelForDurationMs(crossed),
                        )
                    }
                    stopTicker()
                } else {
                    setState { mapActive(h, streak) }
                }
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }
}
