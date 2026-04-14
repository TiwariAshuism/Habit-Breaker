package com.habitbreaker.domain.milestone

/**
 * Ordered milestone targets (epoch deltas from last relapse), for UI labels
 * and progress. Values match product spec: 1h … 1y.
 */
object MilestoneHelper {

    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L

    val milestoneDurationsMs: List<Long> = listOf(
        1 * HOUR_MS,
        6 * HOUR_MS,
        12 * HOUR_MS,
        1 * DAY_MS,
        3 * DAY_MS,
        7 * DAY_MS,
        14 * DAY_MS,
        30 * DAY_MS,
        90 * DAY_MS,
        365 * DAY_MS,
    )

    fun nextMilestoneMs(currentStreakMs: Long): Long? =
        milestoneDurationsMs.firstOrNull { it > currentStreakMs }

    fun progressToNext(currentStreakMs: Long): Float {
        val next = nextMilestoneMs(currentStreakMs) ?: return 1f
        val prev = milestoneDurationsMs.lastOrNull { it <= currentStreakMs } ?: 0L
        val span = (next - prev).coerceAtLeast(1L)
        val p = (currentStreakMs - prev).toFloat() / span.toFloat()
        return p.coerceIn(0f, 1f)
    }

    fun labelForDurationMs(durationMs: Long): String = when (durationMs) {
        1 * HOUR_MS -> "1 hour"
        6 * HOUR_MS -> "6 hours"
        12 * HOUR_MS -> "12 hours"
        1 * DAY_MS -> "1 day"
        3 * DAY_MS -> "3 days"
        7 * DAY_MS -> "1 week"
        14 * DAY_MS -> "2 weeks"
        30 * DAY_MS -> "1 month"
        90 * DAY_MS -> "3 months"
        365 * DAY_MS -> "1 year"
        else -> "next goal"
    }

    fun crossedMilestone(
        previousStreakMs: Long,
        currentStreakMs: Long,
    ): Long? {
        if (currentStreakMs <= previousStreakMs) return null
        return milestoneDurationsMs.find { threshold ->
            previousStreakMs < threshold && currentStreakMs >= threshold
        }
    }
}
