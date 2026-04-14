package com.habitbreaker.data.repository

import com.habitbreaker.domain.clock.TimeProvider
import com.habitbreaker.domain.model.Habit
import com.habitbreaker.domain.model.RelapseListItem
import com.habitbreaker.domain.model.RelapseRecording
import com.habitbreaker.domain.repository.HabitRepository
import com.habitbreaker.domain.repository.HabitStatsSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * In-memory implementation for development; replace with SQLDelight.
 */
class InMemoryHabitRepository(
    private val timeProvider: TimeProvider,
) : HabitRepository {

    private val mutex = Mutex()
    private var habit: Habit? = null
    private val habitFlow = MutableStateFlow<Habit?>(null)
    private val relapses = mutableListOf<RelapseListItem>()
    private var nextRelapseId = 1L

    override fun observePrimaryHabit(): Flow<Habit?> = habitFlow.asStateFlow()

    override suspend fun saveOnboardingAndStart(
        name: String,
        startedAtEpochMs: Long,
    ) = mutex.withLock {
        val h = Habit(
            id = 1L,
            name = name,
            lastRelapseEpochMs = startedAtEpochMs,
            longestStreakMs = 0L,
            totalRelapses = 0,
            createdAtEpochMs = startedAtEpochMs,
        )
        habit = h
        habitFlow.value = h
    }

    override suspend fun recordRelapse(atEpochMs: Long): RelapseRecording = mutex.withLock {
        val h = habit ?: error("No habit")
        val brokenStreakMs = (atEpochMs - h.lastRelapseEpochMs).coerceAtLeast(0L)
        val wasLongestEver = brokenStreakMs > h.longestStreakMs
        val newLongest = maxOf(h.longestStreakMs, brokenStreakMs)
        relapses.add(
            RelapseListItem(
                id = nextRelapseId++,
                atEpochMs = atEpochMs,
                streakBeforeMs = brokenStreakMs,
            ),
        )
        val updated = h.copy(
            lastRelapseEpochMs = atEpochMs,
            longestStreakMs = newLongest,
            totalRelapses = h.totalRelapses + 1,
        )
        habit = updated
        habitFlow.value = updated
        RelapseRecording(
            brokenStreakMs = brokenStreakMs,
            wasLongestEver = wasLongestEver,
            previousLongestMs = h.longestStreakMs,
        )
    }

    override suspend fun recentRelapses(limit: Int): List<RelapseListItem> = mutex.withLock {
        relapses.takeLast(limit).asReversed()
    }

    override suspend fun statsSnapshot(): HabitStatsSnapshot = mutex.withLock {
        val h = habit ?: return@withLock HabitStatsSnapshot(0L, 0L, 0)
        val now = timeProvider.nowEpochMs()
        val current = (now - h.lastRelapseEpochMs).coerceAtLeast(0L)
        HabitStatsSnapshot(
            currentStreakMs = current,
            longestStreakMs = maxOf(h.longestStreakMs, current),
            totalRelapses = h.totalRelapses,
        )
    }
}
