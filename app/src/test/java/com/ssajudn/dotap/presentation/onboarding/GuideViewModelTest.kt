package com.ssajudn.dotap.presentation.onboarding

import app.cash.turbine.test
import com.ssajudn.dotap.domain.model.ActionType
import com.ssajudn.dotap.domain.model.DotSettings
import com.ssajudn.dotap.domain.model.ServiceStatus
import com.ssajudn.dotap.domain.port.AccessibilityStatusSource
import com.ssajudn.dotap.domain.status.ServiceConnectionTracker
import com.ssajudn.dotap.domain.usecase.ObserveServiceStatusUseCase
import com.ssajudn.dotap.testutil.FakeInstalledAppsRepository
import com.ssajudn.dotap.testutil.FakeSettingsRepository
import com.ssajudn.dotap.testutil.TestDispatcherProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideViewModelTest {
    private val settings = FakeSettingsRepository()
    private val tracker = ServiceConnectionTracker()
    private val enabled = MutableStateFlow(false)
    private val source = object : AccessibilityStatusSource {
        override val isServiceEnabled = enabled
    }
    private val viewModel = GuideViewModel(
        settings,
        ObserveServiceStatusUseCase(source, tracker),
        FakeInstalledAppsRepository(),
        TestDispatcherProvider(),
    )

    @Test
    fun followsSettingsAndResolvesInstalledAppLabels() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals(DotSettings.Default, initial.settings)
            assertEquals("Camera", initial.appsCatalog.labels["com.android.camera2"])
            settings.update {
                it.copy(
                    doubleTapAction = ActionType.LAUNCH_APP,
                    doubleTapAppPackage = "missing.app",
                    isSnapToEdgeEnabled = false,
                    isDotEnabled = false,
                )
            }
            val updated = awaitItem()
            assertEquals(settings.current, updated.settings)
            assertNull(updated.appsCatalog.labels["missing.app"])
            viewModel.onEvent(GuideUiEvent.ToggleGesturesClicked)
            assertTrue(awaitItem().showAllGestures)
            viewModel.onEvent(GuideUiEvent.ToggleGesturesClicked)
            assertFalse(awaitItem().showAllGestures)
        }
    }

    @Test
    fun followsServiceStatus() = runTest {
        viewModel.uiState.test {
            assertEquals(ServiceStatus.DISABLED, awaitItem().serviceStatus)
            enabled.value = true
            assertEquals(ServiceStatus.ENABLED_NOT_CONNECTED, awaitItem().serviceStatus)
            tracker.setConnected(true)
            assertEquals(ServiceStatus.ENABLED_CONNECTED, awaitItem().serviceStatus)
        }
    }

    @Test
    fun displayingGuideClearsPendingEvenIfServiceIsDisabled() = runTest {
        settings.update { it.copy(isQuickStartPending = true, doubleTapAction = ActionType.FLASHLIGHT) }
        viewModel.onEvent(GuideUiEvent.Displayed)

        assertFalse(settings.current.isQuickStartPending)
        assertEquals(ActionType.FLASHLIGHT, settings.current.doubleTapAction)
    }

    @Test
    fun navigationEventsOpenGesturesAndReturn() = runTest {
        viewModel.uiEffect.test {
            viewModel.onEvent(GuideUiEvent.ChangeGesturesClicked)
            assertEquals(GuideUiEffect.NavigateToGestures, awaitItem())
            viewModel.onEvent(GuideUiEvent.BackClicked)
            assertEquals(GuideUiEffect.NavigateBack, awaitItem())
        }
    }
}
