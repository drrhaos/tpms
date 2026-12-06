package com.tpms.app.ui.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import com.tpms.app.service.TpmsMonitorService

/**
 * One home screen widget kind ([kind]): redrawn on update and on resize (the launcher reports the new
 * size), and starts monitoring when the first one is placed.
 */
abstract class BaseTpmsWidget(private val kind: WidgetLayoutKind) : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context, appWidgetManager, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        TpmsMonitorService.start(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        refresh(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    private fun refresh(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        TpmsWidgetUpdater.refreshWidgets(
            context = context,
            providerClass = javaClass,
            layoutKind = kind,
            appWidgetManager = appWidgetManager,
            appWidgetIds = appWidgetIds,
            preferPersisted = true,
            onComplete = pending?.let { { it.finish() } }
        )
    }
}
