package com.ssajudn.dotap.presentation.onboarding

sealed interface GuideUiEvent {
    data object Displayed : GuideUiEvent
    data object BackClicked : GuideUiEvent
    data object ChangeGesturesClicked : GuideUiEvent
    data object ToggleGesturesClicked : GuideUiEvent
}
