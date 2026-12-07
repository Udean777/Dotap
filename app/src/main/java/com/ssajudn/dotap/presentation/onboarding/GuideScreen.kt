package com.ssajudn.dotap.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ssajudn.dotap.R
import com.ssajudn.dotap.domain.model.DotSettings
import com.ssajudn.dotap.domain.model.ServiceStatus
import com.ssajudn.dotap.presentation.common.DotapTopAppBar
import com.ssajudn.dotap.presentation.theme.DotapTheme

@Composable
fun GuideScreen(state: GuideUiState, onEvent: (GuideUiEvent) -> Unit) {
    Scaffold(
        topBar = {
            DotapTopAppBar(stringResource(R.string.guide_title), { onEvent(GuideUiEvent.BackClicked) })
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (state.settings == null) {
                CircularProgressIndicator()
            } else {
                GuideSections(state, state.settings, onEvent)
            }
        }
    }
}

@Composable
private fun GuideSections(state: GuideUiState, settings: DotSettings, onEvent: (GuideUiEvent) -> Unit) {
    GuideFindDot(state.serviceStatus, settings.isDotEnabled)
    GuideSection(R.string.guide_shortcuts_title) { GuideShortcuts(state, settings, onEvent) }
    GuideSection(R.string.guide_move_title) {
        GuideBody(R.string.guide_move_body)
        if (settings.isSnapToEdgeEnabled) GuideBody(R.string.guide_snap_body)
    }
    GuideSection(R.string.guide_customize_title) {
        GuideBody(R.string.guide_customize_body)
        Button(
            onClick = { onEvent(GuideUiEvent.ChangeGesturesClicked) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.guide_change_gestures))
        }
    }
}

@Composable
private fun GuideSection(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun GuideFindDot(status: ServiceStatus, dotEnabled: Boolean) {
    val (title, message) = when (status) {
        ServiceStatus.DISABLED -> R.string.guide_enable_title to R.string.guide_service_disabled

        ServiceStatus.ENABLED_NOT_CONNECTED -> R.string.guide_reconnect_title to R.string.guide_service_disconnected

        ServiceStatus.ENABLED_CONNECTED -> if (dotEnabled) {
            R.string.guide_find_title to R.string.guide_find_body
        } else {
            R.string.dot_visibility_label to R.string.guide_dot_hidden
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            GuideSection(title) { GuideBody(message) }
        }
    }
}

@Composable
private fun GuideBody(message: Int) {
    Text(stringResource(message), style = MaterialTheme.typography.bodyLarge)
}

@Preview(showBackground = true)
@Composable
private fun GuidePreview() {
    DotapTheme {
        GuideScreen(GuideUiState(DotSettings.Default, ServiceStatus.ENABLED_CONNECTED), {})
    }
}

@Preview(showBackground = true, fontScale = 1.5f, locale = "in")
@Composable
private fun GuideSetupPreview() {
    DotapTheme {
        GuideScreen(GuideUiState(settings = DotSettings.Default, showAllGestures = true), {})
    }
}
