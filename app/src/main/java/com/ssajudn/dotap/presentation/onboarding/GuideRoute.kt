package com.ssajudn.dotap.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun GuideRoute(viewModel: GuideViewModel, onEffect: (GuideUiEffect) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onEvent(GuideUiEvent.Displayed)
        onPauseOrDispose {}
    }
    LaunchedEffect(viewModel) { viewModel.uiEffect.collect(onEffect) }
    GuideScreen(state, viewModel::onEvent)
}
