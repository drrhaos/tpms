package com.tpms.app.ui.widget

import android.content.Context

/** The car scene: road, x-ray car, a reading on each axle's line. */
class TpmsWidget : BaseTpmsWidget(WidgetLayoutKind.CAR) {
    companion object {
        fun pushUpdate(context: Context, snapshot: WidgetSnapshot) {
            TpmsWidgetUpdater.pushUpdateAll(context, snapshot)
        }
    }
}
