package com.habitbreaker.presentation.home

sealed interface HomeEffect {
    data object RescheduleNotifications : HomeEffect
    data object CancelPendingNotifications : HomeEffect
    data object ScheduleRecoveryNotification : HomeEffect
}
