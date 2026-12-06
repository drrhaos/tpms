package com.tpms.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import com.tpms.app.TpmsApplication
import com.tpms.app.data.settings.AppLanguage
import com.tpms.app.data.settings.AppLocale
import com.tpms.app.service.TpmsMonitorService

/**
 * Switches the app to [language] (Settings and onboarding alike). Android 13+ re-localizes the whole
 * process and recreates the activity itself; below that the notification channels, the activity and
 * (via a service wake) the widgets are refreshed here.
 */
fun changeAppLanguage(appContext: Context, language: AppLanguage, activityContext: Context) {
    AppLocale.set(appContext, language)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        (appContext as? TpmsApplication)?.refreshNotificationChannels()
        activityContext.findActivity()?.recreate()
    }
    TpmsMonitorService.wake(appContext)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
