package com.ssajudn.dotap.presentation.home

import com.ssajudn.dotap.domain.model.ServiceStatus

data class HomeUiState(
    val serviceStatus: ServiceStatus = ServiceStatus.DISABLED,
    val isDotEnabled: Boolean = true,
    val showRestrictedSettingsDialog: Boolean = false,
    val isQuickStartPending: Boolean = false,
) {
    val shouldOpenQuickStart: Boolean
        get() = isQuickStartPending && serviceStatus == ServiceStatus.ENABLED_CONNECTED
}
