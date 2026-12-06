package com.tpms.app.ui.widget

import com.tpms.app.R
import org.junit.Assert.assertEquals
import org.junit.Test

class CarLauncherTest {

    @Test
    fun knownLaunchersByPackage() {
        assertEquals(CarLauncher.AGAMA, CarLauncher.of("altergames.carlauncher"))
        assertEquals(CarLauncher.CARWEBGURU, CarLauncher.of("com.softartstudio.carwebguru"))
        assertEquals(CarLauncher.OTHER, CarLauncher.of("com.android.launcher3"))
        assertEquals(CarLauncher.OTHER, CarLauncher.of(null))
    }

    @Test
    fun agama_getsTheMiniPanelHint() {
        assertEquals(R.string.widget_hint_agama, TpmsWidgetHelper.manualHint(CarLauncher.AGAMA))
        assertEquals(R.string.widget_hint_carwebguru, TpmsWidgetHelper.manualHint(CarLauncher.CARWEBGURU))
        assertEquals(R.string.widget_pin_manual_hint, TpmsWidgetHelper.manualHint(CarLauncher.OTHER))
    }
}
