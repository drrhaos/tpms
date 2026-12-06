package com.tpms.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tpms.app.R
import com.tpms.app.data.settings.AppLanguage
import com.tpms.app.startup.HeadUnitStep
import com.tpms.app.ui.settings.SettingsRadioRow
import com.tpms.app.ui.settings.hintRes
import com.tpms.app.ui.settings.titleRes

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val step by viewModel.step.collectAsState()
    val showHeadUnitSteps = viewModel.showHeadUnitSteps
    val isTeyes = viewModel.isTeyes

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(
                    when {
                        isTeyes -> R.string.onboarding_title_teyes
                        showHeadUnitSteps -> R.string.onboarding_title_head_unit
                        else -> R.string.onboarding_title
                    }
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when (step) {
                    OnboardingSteps.LANGUAGE -> stringResource(R.string.onboarding_step_language)
                    OnboardingSteps.USB -> stringResource(R.string.onboarding_step_usb)
                    OnboardingSteps.PERMISSIONS -> stringResource(R.string.onboarding_step_notifications)
                    OnboardingSteps.TEYES_PERMISSIONS -> stringResource(
                        if (isTeyes) R.string.onboarding_step_teyes else R.string.onboarding_step_head_unit
                    )
                    else -> stringResource(R.string.onboarding_step_widget)
                },
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            when (step) {
                OnboardingSteps.LANGUAGE -> {
                    val language by viewModel.language.collectAsState()
                    val context = LocalContext.current
                    LanguageChoice(
                        selected = language,
                        onSelect = { viewModel.setLanguage(it, context) }
                    )
                    OnboardingPrimaryAction(
                        label = stringResource(R.string.onboarding_next),
                        onClick = { viewModel.nextStep() }
                    )
                }
                OnboardingSteps.USB -> {
                    Text(
                        text = stringResource(R.string.onboarding_usb_default_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OnboardingPrimaryAction(
                        label = stringResource(R.string.onboarding_grant_usb),
                        onClick = { viewModel.requestUsbPermission() }
                    )
                }
                OnboardingSteps.PERMISSIONS -> {
                    Text(
                        text = stringResource(R.string.onboarding_alert_window_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OnboardingPrimaryAction(
                        label = stringResource(R.string.onboarding_allow_alert_window),
                        onClick = { viewModel.openOverlaySettings() }
                    )
                    OnboardingStepActions(
                    primaryLabel = stringResource(R.string.onboarding_open_notifications),
                    onPrimary = { viewModel.openNotifications() },
                    secondaryLabel = stringResource(
                        if (showHeadUnitSteps) R.string.onboarding_next else R.string.onboarding_finish
                    ),
                    onSecondary = {
                        if (showHeadUnitSteps) viewModel.nextStep() else viewModel.complete(onComplete)
                    }
                )
                }
                OnboardingSteps.TEYES_PERMISSIONS -> {
                    val done by viewModel.headUnitStepsDone.collectAsState()
                    AutoStartAfterSleepCard(
                        explanation = stringResource(
                            if (viewModel.isPlainFyt) R.string.onboarding_autostart_explanation
                            else R.string.onboarding_autostart_explanation_generic
                        ),
                        steps = viewModel.headUnitSteps,
                        done = done,
                        openSettingsLabel = stringResource(
                            if (isTeyes) R.string.onboarding_open_teyes_settings else R.string.open_head_unit_settings
                        ),
                        onOpenSettings = { viewModel.openHeadUnitSettings() },
                        onStepChange = { step, checked -> viewModel.setHeadUnitStep(step, checked) }
                    )
                    // On FYT the card asks only for auto start; the other steps wait for the system check.
                    if (viewModel.isFyt) {
                        Text(
                            text = stringResource(R.string.onboarding_teyes_more),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Without FrontApp (a FYT that is not a Teyes) this is the last step.
                    val last = viewModel.isLastStep(step)
                    OnboardingPrimaryAction(
                        label = stringResource(if (last) R.string.onboarding_finish else R.string.onboarding_next),
                        onClick = { if (last) viewModel.complete(onComplete) else viewModel.nextStep() }
                    )
                }
                else -> OnboardingStepActions(
                    primaryLabel = stringResource(R.string.onboarding_open_frontapp),
                    onPrimary = { viewModel.openFrontApp() },
                    secondaryLabel = stringResource(R.string.onboarding_finish),
                    onSecondary = { viewModel.complete(onComplete) }
                )
            }
            TextButton(
                onClick = { viewModel.complete(onComplete) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.onboarding_skip))
            }
        }
    }
}

/**
 * First and highlighted head unit item: the firmware closes the app in sleep unless these steps are
 * done. On FYT the two auto start options (which one works depends on the firmware), elsewhere all of
 * the platform's steps ([com.tpms.app.startup.HeadUnitSteps.forOnboarding]).
 */
@Composable
private fun AutoStartAfterSleepCard(
    explanation: String,
    steps: List<HeadUnitStep>,
    done: Set<String>,
    openSettingsLabel: String,
    onOpenSettings: () -> Unit,
    onStepChange: (HeadUnitStep, Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.onboarding_autostart_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text(openSettingsLabel)
            }
            steps.forEachIndexed { index, step ->
                ManualCheckRow(
                    label = stringResource(R.string.head_unit_step_number, index + 1, stringResource(step.titleRes())),
                    checked = step.key in done,
                    onCheckedChange = { onStepChange(step, it) },
                    description = stringResource(step.hintRes())
                )
            }
        }
    }
}

/**
 * The languages as radio lines, each under its own name so it can be found whatever the screen shows;
 * "System" first and preselected until another is picked.
 */
@Composable
private fun LanguageChoice(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            AppLanguage.entries.forEach { language ->
                SettingsRadioRow(
                    label = if (language == AppLanguage.SYSTEM) {
                        stringResource(R.string.settings_language_system)
                    } else {
                        language.nativeName
                    },
                    selected = language == selected,
                    onClick = { onSelect(language) }
                )
            }
        }
    }
}

@Composable
private fun ManualCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun OnboardingPrimaryAction(
    label: String,
    onClick: () -> Unit
) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label)
    }
}

@Composable
private fun OnboardingStepActions(
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit
) {
    Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth()) {
        Text(primaryLabel)
    }
    OutlinedButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth()) {
        Text(secondaryLabel)
    }
}
