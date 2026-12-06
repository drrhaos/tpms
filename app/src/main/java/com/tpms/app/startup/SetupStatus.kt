package com.tpms.app.startup

import android.content.Context
import com.tpms.app.data.settings.SettingsStore
import com.tpms.app.data.settings.TeyesChecklist
import com.tpms.app.domain.AlertSoundRoute
import com.tpms.app.service.AlertSoundPlayer
import com.tpms.app.service.NotificationHelper
import com.tpms.app.service.ServiceRunningChecker
import com.tpms.app.service.TpmsMonitorService
import com.tpms.app.ui.widget.TpmsWidgetUpdater
import javax.inject.Inject
import javax.inject.Singleton

data class SetupStatus(
    /** A Teyes: FrontApp for Teyes is how TPMS gets onto its launcher. */
    val isTeyesDevice: Boolean,
    /**
     * Something closes background apps in sleep (a recognised head unit platform or DuraSpeed): its
     * own steps ([HeadUnitSteps]) are shown and count as a problem until all are ticked.
     */
    val headUnitSteps: Boolean = isTeyesDevice,
    val checklist: TeyesChecklist,
    val checklistComplete: Boolean,
    val batteryUnrestricted: Boolean,
    val notificationsEnabled: Boolean,
    /** The tyre alert channel is on and may pop up (importance HIGH or more). */
    val alertChannelLoud: Boolean,
    /** "Display over other apps": the red alert window can be drawn (wayfinder alerts 03). */
    val alertWindowAllowed: Boolean = true,
    /**
     * Android 14+ lets the app show a full-screen alert: the fallback when the red window cannot be
     * drawn. Store installs have it revoked by default.
     */
    val fullScreenAllowed: Boolean = true,
    /** The stream that carries the alert signal ([alertSoundRoute]) is not at zero (wayfinder alerts 04). */
    val alarmVolumeOn: Boolean = true,
    val alertSoundRoute: AlertSoundRoute = AlertSoundRoute.ALARM,
    val serviceRunning: Boolean,
    val widgetActive: Boolean
) {
    /** Only matters while the red window cannot be drawn: then the full-screen alert is the fallback. */
    val fullScreenFallbackOk: Boolean = alertWindowAllowed || fullScreenAllowed

    val needsAttention: Boolean =
        !serviceRunning ||
            !batteryUnrestricted ||
            !notificationsEnabled ||
            !alertChannelLoud ||
            !alertWindowAllowed ||
            !fullScreenFallbackOk ||
            !alarmVolumeOn ||
            (headUnitSteps && !checklistComplete)

    val showFrontAppHint: Boolean = isTeyesDevice && !checklist.frontAppHome
}

@Singleton
class SetupStatusProvider @Inject constructor(
    private val settingsStore: SettingsStore,
    private val headUnitSupport: HeadUnitSupport
) {
    fun current(context: Context): SetupStatus {
        val checklist = settingsStore.teyesChecklist.value
        val profile = headUnitSupport.profile
        val route = AlertSoundRoute.effective(settingsStore.alertSoundRoute.value, profile.prefersMediaStream)
        return SetupStatus(
            isTeyesDevice = profile.usesFrontApp,
            headUnitSteps = profile.hasHeadUnitSteps,
            checklist = checklist,
            checklistComplete = HeadUnitSteps.isComplete(profile, settingsStore.headUnitStepsDone.value),
            batteryUnrestricted = isBatteryUnrestricted(context),
            notificationsEnabled = areNotificationsEnabled(context),
            alertChannelLoud = NotificationHelper.isAlertChannelLoud(context),
            alertWindowAllowed = android.provider.Settings.canDrawOverlays(context),
            fullScreenAllowed = canUseFullScreenIntent(context),
            alarmVolumeOn = isAlertVolumeOn(context, route),
            alertSoundRoute = route,
            serviceRunning = ServiceRunningChecker.isRunning(context, TpmsMonitorService::class.java),
            widgetActive = TpmsWidgetUpdater.hasAnyActiveWidget(context)
        )
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true
        val manager = context.getSystemService(android.app.NotificationManager::class.java) ?: return true
        return manager.canUseFullScreenIntent()
    }

    fun isAlertVolumeOn(context: Context, route: AlertSoundRoute): Boolean {
        val audio = context.getSystemService(android.media.AudioManager::class.java) ?: return true
        return audio.getStreamVolume(AlertSoundPlayer.stream(route)) > 0
    }

    fun isBatteryUnrestricted(context: Context): Boolean {
        val pm = context.getSystemService(android.os.PowerManager::class.java) ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun areNotificationsEnabled(context: Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) return true
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        val manager = context.getSystemService(android.app.NotificationManager::class.java)
        return manager.areNotificationsEnabled()
    }
}
