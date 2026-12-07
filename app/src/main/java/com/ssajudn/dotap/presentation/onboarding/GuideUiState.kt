package com.ssajudn.dotap.presentation.onboarding

import com.ssajudn.dotap.domain.model.DotSettings
import com.ssajudn.dotap.domain.model.ServiceStatus
import com.ssajudn.dotap.presentation.common.AppsCatalogState

data class GuideUiState(
    val settings: DotSettings? = null,
    val serviceStatus: ServiceStatus = ServiceStatus.DISABLED,
    val appsCatalog: AppsCatalogState = AppsCatalogState(),
    val showAllGestures: Boolean = false,
)
