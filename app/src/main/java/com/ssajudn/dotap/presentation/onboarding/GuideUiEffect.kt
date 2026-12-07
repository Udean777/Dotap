package com.ssajudn.dotap.presentation.onboarding

sealed interface GuideUiEffect {
    data object NavigateBack : GuideUiEffect
    data object NavigateToGestures : GuideUiEffect
}
