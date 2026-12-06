package com.tpms.app.ui.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tpms.app.data.settings.AppLanguage
import com.tpms.app.data.settings.AppLocale
import com.tpms.app.data.settings.SettingsStore
import com.tpms.app.service.TpmsMonitorService
import com.tpms.app.service.UsbPermissionRequester
import com.tpms.app.startup.HeadUnitStep
import com.tpms.app.startup.HeadUnitSteps
import com.tpms.app.startup.HeadUnitSupport
import com.tpms.app.ui.changeAppLanguage
import com.tpms.app.ui.settings.TeyesPermissionHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object OnboardingSteps {
    /** First: the app's language, the system's preselected (wording on the later steps follows it). */
    const val LANGUAGE = 0
    const val USB = 1
    const val PERMISSIONS = 2
    const val TEYES_PERMISSIONS = 3
    const val TEYES_WIDGET = 4

    /**
     * The head unit's steps (auto start after sleep) on any FYT; the FrontApp step only on a Teyes,
     * whose launcher takes apps through FrontApp for Teyes alone.
     */
    fun lastStep(headUnitSteps: Boolean, frontApp: Boolean): Int = when {
        headUnitSteps && frontApp -> TEYES_WIDGET
        headUnitSteps -> TEYES_PERMISSIONS
        else -> PERMISSIONS
    }
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsStore: SettingsStore,
    private val usbPermissionRequester: UsbPermissionRequester,
    headUnitSupport: HeadUnitSupport
) : ViewModel() {

    private val profile = headUnitSupport.profile

    /** Steps of a head unit (or DuraSpeed) that closes apps in sleep. */
    val showHeadUnitSteps: Boolean = profile.hasHeadUnitSteps

    /** A Teyes: its own wording, and the FrontApp step at the end. */
    val isTeyes: Boolean = profile.isTeyes

    /** On FYT the hint about the steps left for the system check (battery, lock, boot). */
    val isFyt: Boolean = profile.isFyt

    /** Plain FYT: the explanation about its two auto start options; with a brand layer, the generic one. */
    val isPlainFyt: Boolean = profile.isPlainFyt

    /** The head unit steps asked for in onboarding ([HeadUnitSteps.forOnboarding]). */
    val headUnitSteps: List<HeadUnitStep> = HeadUnitSteps.forOnboarding(profile)

    private val lastStep: Int = OnboardingSteps.lastStep(showHeadUnitSteps, profile.usesFrontApp)

    /** Whether [step] is the last one: its button finishes the setup. */
    fun isLastStep(step: Int): Boolean = step >= lastStep

    private val _step = MutableStateFlow(OnboardingSteps.LANGUAGE)
    val step: StateFlow<Int> = _step.asStateFlow()

    val headUnitStepsDone: StateFlow<Set<String>> = settingsStore.headUnitStepsDone

    private val _language = MutableStateFlow(AppLocale.current(context))

    /** The app's language: [AppLanguage.SYSTEM] until the user picks one. */
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    /** Switches the language at once; the activity is recreated, this view model and its step stay. */
    fun setLanguage(language: AppLanguage, activityContext: Context) {
        if (language == _language.value) return
        _language.value = language
        changeAppLanguage(context, language, activityContext)
    }

    fun nextStep() {
        _step.value = (_step.value + 1).coerceAtMost(lastStep)
    }

    /** "Grant USB": an explicit request (asks even after a denial), and make sure monitoring runs. */
    fun requestUsbPermission() {
        TpmsMonitorService.start(context, userInitiated = true)
        runCatching { usbPermissionRequester.requestExplicitly() }
        nextStep()
    }

    fun openNotifications() {
        TeyesPermissionHelper.openNotificationSettings(context)
    }

    /** "Display over other apps" for the red alert window. */
    fun openOverlaySettings() {
        TeyesPermissionHelper.openOverlaySettings(context)
    }

    fun openHeadUnitSettings() {
        TeyesPermissionHelper.openHeadUnitSettings(context, profile)
    }

    fun openFrontApp() {
        TeyesPermissionHelper.openFrontApp(context)
    }

    /** Manual mark: the user confirms a head unit step done in its own settings. */
    fun setHeadUnitStep(step: HeadUnitStep, done: Boolean) {
        viewModelScope.launch {
            settingsStore.setHeadUnitStep(step, done)
        }
    }

    fun complete(onDone: () -> Unit) {
        viewModelScope.launch {
            settingsStore.setOnboardingComplete(true)
            onDone()
        }
    }
}
