package com.ssajudn.dotap.presentation.onboarding

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ssajudn.dotap.R
import com.ssajudn.dotap.domain.model.ActionType
import com.ssajudn.dotap.domain.model.DotSettings
import com.ssajudn.dotap.domain.model.GestureType
import com.ssajudn.dotap.presentation.common.DotapCard
import com.ssajudn.dotap.presentation.common.DotapDivider
import com.ssajudn.dotap.presentation.common.labelRes
import com.ssajudn.dotap.presentation.panel.iconRes

@Composable
internal fun GuideShortcuts(state: GuideUiState, settings: DotSettings, onEvent: (GuideUiEvent) -> Unit) {
    DotapCard {
        GuideShortcut(state, settings, GestureType.SINGLE_TAP)
        DotapDivider(Modifier.padding(horizontal = 16.dp))
        GuideShortcut(state, settings, GestureType.DOUBLE_TAP)
    }
    TextButton(onClick = { onEvent(GuideUiEvent.ToggleGesturesClicked) }) {
        val label = if (state.showAllGestures) R.string.guide_hide_gestures else R.string.guide_show_gestures
        Text(stringResource(label))
    }
    if (state.showAllGestures) {
        DotapCard {
            GestureType.entries.drop(2).forEachIndexed { index, gesture ->
                if (index > 0) DotapDivider(Modifier.padding(horizontal = 16.dp))
                GuideShortcut(state, settings, gesture)
            }
        }
    }
}

@Composable
private fun GuideShortcut(state: GuideUiState, settings: DotSettings, gesture: GestureType) {
    val action = settings.actionFor(gesture)
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val icon = if (action == ActionType.OPEN_PANEL) R.drawable.ic_settings_panel else action.iconRes()
        Box(modifier = Modifier.size(24.dp)) {
            if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        Column(
            modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(gesture.guideLabel()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(action.labelRes()), style = MaterialTheme.typography.titleMedium)
            GuideActionHint(state, action, settings.appPackageFor(gesture))
        }
    }
}

@Composable
private fun GuideActionHint(state: GuideUiState, action: ActionType, appPackage: String?) {
    val hint = when (action) {
        ActionType.OPEN_PANEL -> stringResource(R.string.guide_panel_hint)
        ActionType.SCREENSHOT -> stringResource(screenshotHint())
        ActionType.LAUNCH_APP -> guideAppTarget(state, appPackage)
        else -> null
    }
    if (hint != null) {
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun guideAppTarget(state: GuideUiState, packageName: String?): String? {
    if (packageName != null && state.appsCatalog.isLoading) return null
    val label = packageName?.let(state.appsCatalog.labels::get)
    return if (label == null) {
        stringResource(R.string.guide_missing_app)
    } else {
        stringResource(R.string.gesture_target_app_label, label)
    }
}

private fun screenshotHint(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
    R.string.guide_screenshot_hint
} else {
    R.string.guide_screenshot_unsupported
}

private fun GestureType.guideLabel(): Int = when (this) {
    GestureType.SINGLE_TAP -> R.string.gesture_single_tap_label
    GestureType.DOUBLE_TAP -> R.string.gesture_double_tap_label
    GestureType.LONG_PRESS -> R.string.gesture_long_press_label
    GestureType.SWIPE_UP -> R.string.gesture_swipe_up_label
    GestureType.SWIPE_DOWN -> R.string.gesture_swipe_down_label
    GestureType.SWIPE_LEFT -> R.string.gesture_swipe_left_label
    GestureType.SWIPE_RIGHT -> R.string.gesture_swipe_right_label
}
