package com.habitbreaker.domain.model

/**
 * Single tracked habit row (MVP: one habit on free tier).
 */
data class Habit(
    val id: Long,
    val name: String,
    val lastRelapseEpochMs: Long,
    val longestStreakMs: Long,
    val totalRelapses: Int,
    val createdAtEpochMs: Long,
)

/**
 * Result of persisting a relapse.
 */
data class RelapseRecording(
    val brokenStreakMs: Long,
    val wasLongestEver: Boolean,
    val previousLongestMs: Long,
)

/**
 * One row for stats history list.
 */
data class RelapseListItem(
    val id: Long,
    val atEpochMs: Long,
    val streakBeforeMs: Long,
)

/**
 * Preset labels shown during onboarding.
 */
enum class HabitPreset(val displayName: String) {
    SMOKING("Smoking"),
    NAIL_BITING("Nail Biting"),
    SCREEN_ADDICTION("Screen Addiction"),
    CUSTOM("Custom"),
}
