package com.habitbreaker.domain.clock

import kotlinx.datetime.Clock

/**
 * Device-backed time; inject in production, replace in unit tests.
 */
class SystemTimeProvider : TimeProvider {
    override fun nowEpochMs(): Long =
        Clock.System.now().toEpochMilliseconds()
}
