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
import com.tpms.app.startup.HeadUnitSteps

/**
 * Everything monitoring needs from the system: checks the app can read (service, battery,
 * notifications) and, on a recognised head unit, its own steps the user confirms by hand
 * ([HeadUnitSteps]; FrontApp on a Teyes).
 */
@Composable
fun SystemCheckScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val setupStatus by viewModel.setupStatus.collectAsState()
    val checklist by viewModel.teyesChecklist.collectAsState()
    val stepsDone by viewModel.headUnitStepsDone.collectAsState()
    val killedInSleep by viewModel.killedInSleep.collectAsState()

    RefreshSetupStatusOnResume(viewModel)

    SettingsPage(title = stringResource(R.string.settings_system_check), onBack = onBack) {
        settingsSection(
            title = null,
            footer = R.string.settings_system_footer
        ) {
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_service),
                description = stringResource(
                    if (setupStatus.serviceRunning) R.string.settings_check_service_ok
                    else R.string.settings_check_service_bad
                ),
                ok = setupStatus.serviceRunning,
                onClick = viewModel::openAppDetails
            )
            SettingsGroupDivider()
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_battery),
                description = stringResource(
                    if (setupStatus.batteryUnrestricted) R.string.settings_check_battery_ok
                    else R.string.settings_check_battery_bad
                ),
                ok = setupStatus.batteryUnrestricted,
                onClick = viewModel::openBatterySettings
            )
            SettingsGroupDivider()
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_notifications),
                description = stringResource(
                    if (setupStatus.notificationsEnabled) R.string.settings_check_notifications_ok
                    else R.string.settings_check_notifications_bad
                ),
                ok = setupStatus.notificationsEnabled,
                onClick = viewModel::openNotificationSettings
            )
            SettingsGroupDivider()
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_alert_channel),
                description = stringResource(
                    if (setupStatus.alertChannelLoud) R.string.settings_check_alert_channel_ok
                    else R.string.settings_check_alert_channel_bad
                ),
                ok = setupStatus.alertChannelLoud,
                onClick = viewModel::openAlertChannelSettings
            )
            SettingsGroupDivider()
            SettingsStatusRow(
                label = stringResource(R.string.settings_check_alert_window),
                description = stringResource(
                    if (setupStatus.alertWindowAllowed) R.string.settings_check_alert_window_ok
                    else R.string.settings_check_alert_window_bad
                ),
                ok = setupStatus.alertWindowAllowed,
                onClick = viewModel::openOverlaySettings
            )
            // The fallback of the red window: shown only when it is needed and refused (Android 14+).
            if (!setupStatus.fullScreenFallbackOk) {
                SettingsGroupDivider()
                SettingsStatusRow(
                    label = stringResource(R.string.settings_check_full_screen),
                    description = stringResource(R.string.settings_check_full_screen_bad),
                    ok = false,
                    onClick = viewModel::openFullScreenIntentSettings
                )
            }
            SettingsGroupDivider()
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
        }

        if (setupStatus.headUnitSteps) {
            val profile = viewModel.headUnitProfile
            settingsSection(
                title = profile.stepsTitleRes(),
                footer = R.string.settings_teyes_auto_run_hint
            ) {
                SettingsNavigationRow(
                    label = stringResource(profile.openSettingsRes()),
                    description = stringResource(
                        if (profile.isFyt) R.string.settings_teyes_checklist_hint else R.string.head_unit_steps_hint
                    ),
                    onClick = viewModel::openHeadUnitSettings
                )
                if (killedInSleep) {
                    Text(
                        text = stringResource(
                            when {
                                !profile.isPlainFyt -> R.string.head_unit_killed_in_sleep
                                checklist.autoRunAwake -> R.string.settings_teyes_killed_in_sleep
                                else -> R.string.settings_teyes_killed_in_sleep_auto_run
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                SettingsGroupDivider()
                HeadUnitSteps.forProfile(profile).forEachIndexed { index, step ->
                    SettingsCheckRow(
                        label = stringResource(R.string.head_unit_step_number, index + 1, stringResource(step.titleRes())),
                        description = stringResource(step.hintRes()),
                        checked = step.key in stepsDone,
                        onCheckedChange = { viewModel.setHeadUnitStep(step, it) }
                    )
                }
            }
        }

        // FrontApp for Teyes only works with the Teyes launcher: other FYT units pin the widget themselves.
        if (setupStatus.isTeyesDevice) {
            settingsSection(
                title = R.string.settings_teyes_home_title,
                footer = R.string.settings_teyes_frontapp_hint
            ) {
                SettingsNavigationRow(
                    label = stringResource(R.string.settings_open_frontapp),
                    onClick = viewModel::openFrontAppStore
                )
                SettingsGroupDivider()
                SettingsCheckRow(
                    label = stringResource(R.string.settings_teyes_frontapp_done),
                    checked = checklist.frontAppHome,
                    onCheckedChange = { viewModel.setTeyesChecklistItem("frontapp_home", it) }
                )
            }
        }
    }
}
