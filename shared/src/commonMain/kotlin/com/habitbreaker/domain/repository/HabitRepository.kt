package com.habitbreaker.domain.repository

import com.habitbreaker.domain.model.Habit
import com.habitbreaker.domain.model.RelapseListItem
import com.habitbreaker.domain.model.RelapseRecording
import kotlinx.coroutines.flow.Flow

/**
 * Persistence and observation for the primary habit and relapse history.
 */
interface HabitRepository {
    fun observePrimaryHabit(): Flow<Habit?>

    suspend fun saveOnboardingAndStart(
        name: String,
        startedAtEpochMs: Long,
    )

    suspend fun recordRelapse(atEpochMs: Long): RelapseRecording

    suspend fun recentRelapses(limit: Int): List<RelapseListItem>

    suspend fun statsSnapshot(): HabitStatsSnapshot
}

data class HabitStatsSnapshot(
    val currentStreakMs: Long,
    val longestStreakMs: Long,
    val totalRelapses: Int,
)
