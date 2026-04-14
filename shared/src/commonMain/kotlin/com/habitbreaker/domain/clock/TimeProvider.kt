package com.habitbreaker.domain.clock

/**
 * Abstraction over the system clock for testable streak and scheduling logic.
 */
fun interface TimeProvider {
    fun nowEpochMs(): Long
}
