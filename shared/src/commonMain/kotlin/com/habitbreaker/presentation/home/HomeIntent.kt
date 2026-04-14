package com.habitbreaker.presentation.home

sealed interface HomeIntent {
    data object TapSlip : HomeIntent
    data object ConfirmSlip : HomeIntent
    data object CancelSlip : HomeIntent
    data object DismissPostSlip : HomeIntent
    data object DismissCelebration : HomeIntent
    data object OnAppear : HomeIntent
}
