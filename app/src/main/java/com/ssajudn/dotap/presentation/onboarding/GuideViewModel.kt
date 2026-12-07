package com.ssajudn.dotap.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssajudn.dotap.domain.port.DispatcherProvider
import com.ssajudn.dotap.domain.repository.InstalledAppsRepository
import com.ssajudn.dotap.domain.repository.SettingsRepository
import com.ssajudn.dotap.domain.usecase.ObserveServiceStatusUseCase
import com.ssajudn.dotap.presentation.common.loadCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GuideViewModel(
    private val settingsRepository: SettingsRepository,
    observeServiceStatus: ObserveServiceStatusUseCase,
    installedAppsRepository: InstalledAppsRepository,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {
    private val state = MutableStateFlow(GuideUiState())
    val uiState = state.asStateFlow()

    private val effects = Channel<GuideUiEffect>(Channel.BUFFERED)
    val uiEffect = effects.receiveAsFlow()

    init {
        viewModelScope.launch(dispatcherProvider.main) {
            combine(settingsRepository.settings, observeServiceStatus(), ::Pair).collect { (settings, status) ->
                state.update { it.copy(settings = settings, serviceStatus = status) }
            }
        }
        viewModelScope.launch(dispatcherProvider.main) {
            val catalog = installedAppsRepository.loadCatalog()
            state.update { it.copy(appsCatalog = catalog) }
        }
    }

    fun onEvent(event: GuideUiEvent) {
        viewModelScope.launch(dispatcherProvider.main) {
            when (event) {
                GuideUiEvent.Displayed -> settingsRepository.update { settings ->
                    if (settings.isQuickStartPending) settings.copy(isQuickStartPending = false) else settings
                }

                GuideUiEvent.BackClicked -> effects.send(GuideUiEffect.NavigateBack)

                GuideUiEvent.ChangeGesturesClicked -> effects.send(GuideUiEffect.NavigateToGestures)

                GuideUiEvent.ToggleGesturesClicked -> state.update { it.copy(showAllGestures = !it.showAllGestures) }
            }
        }
    }
}
