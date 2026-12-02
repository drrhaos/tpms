package com.tpms.app.ui.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tpms.app.R
import com.tpms.app.domain.AlertSoundRoute

/**
 * "Can't hear the signal?": pick the sound stream by ear. Each option plays the fault signal on its
 * stream as it is picked ([SettingsViewModel.setAlertSoundRoute]), so the user keeps the one they hear.
 * Below, what else can silence it: the volume of that stream and the system notification settings.
 */
@Composable
fun AlertSoundScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val route by viewModel.alertSoundRoute.collectAsState()
    val setupStatus by viewModel.setupStatus.collectAsState()

    RefreshSetupStatusOnResume(viewModel)

    SettingsPage(title = stringResource(R.string.settings_alert_sound_help), onBack = onBack) {
        settingsSection(title = null) {
            Text(
                text = stringResource(R.string.settings_alert_sound_route_hint),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )
            AlertSoundRoute.entries.forEach { option ->
                SettingsGroupDivider()
                SettingsRadioRow(
                    label = stringResource(alertSoundRouteLabel(option)),
                    description = stringResource(
                        if (option == route) R.string.settings_alert_sound_selected
                        else R.string.settings_alert_sound_try
                    ),
                    selected = option == route,
                    onClick = { viewModel.setAlertSoundRoute(option) }
                )
            }
        }

        settingsSection(title = R.string.settings_alert_sound_more) {
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_alarm_volume),
                description = stringResource(
                    if (setupStatus.alarmVolumeOn) R.string.settings_check_alarm_volume_ok
                    else R.string.settings_check_alarm_volume_bad,
                    stringResource(alertSoundRouteLabel(setupStatus.alertSoundRoute))
                ),
                ok = setupStatus.alarmVolumeOn,
                onClick = viewModel::openSoundSettings
            )
            SettingsGroupDivider()
            SettingsNavigationRow(
                label = stringResource(R.string.settings_alert_sound_configure),
                description = stringResource(R.string.settings_alert_sound_configure_hint),
                onClick = viewModel::openAlertChannelSettings
            )
        }
    }
}
