package com.habitbreaker.domain.engine

/**
 * Home screen streak formatting: no seconds; hierarchy days→hours→minutes.
 */
object StreakFormatter {

    private const val MINUTE_MS = 60_000L
    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L

    fun format(streakMs: Long): String {
        if (streakMs <= 0L) return "0 minutes"
        val days = streakMs / DAY_MS
        val remainderAfterDays = streakMs % DAY_MS
        val hours = remainderAfterDays / HOUR_MS
        val minutes = (remainderAfterDays % HOUR_MS) / MINUTE_MS

        return when {
            days > 0 -> {
                val h = hours.toInt()
                if (h > 0) "$days days $h hours" else "$days days"
            }

            hours > 0 -> {
                val m = minutes.toInt()
                if (m > 0) "$hours hours $m minutes" else "$hours hours"
            }

            else -> "${minutes.coerceAtLeast(1)} minutes"
        }
    }
}
