package com.tpms.app.service

import android.view.Gravity
import com.tpms.app.domain.model.OverlayPosition
import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayPositionTest {

    @Test
    fun unknownOrMissing_isTopCentreAsBefore() {
        assertEquals(OverlayPosition.TOP_CENTER, OverlayPosition.fromName(null))
        assertEquals(OverlayPosition.TOP_CENTER, OverlayPosition.fromName("MIDDLE"))
        assertEquals(OverlayPosition.BOTTOM_RIGHT, OverlayPosition.fromName("BOTTOM_RIGHT"))
    }

    @Test
    fun topCentre_keepsTheOldPlace() {
        val layout = FloatingOverlayController.layoutFor(OverlayPosition.TOP_CENTER)
        assertEquals(Gravity.TOP or Gravity.CENTER_HORIZONTAL, layout.gravity)
        assertEquals(0, layout.marginXDp)
        assertEquals(24, layout.marginYDp)
    }

    @Test
    fun corners_sitAtTheirEdges() {
        assertEquals(Gravity.TOP or Gravity.START, FloatingOverlayController.layoutFor(OverlayPosition.TOP_LEFT).gravity)
        assertEquals(Gravity.TOP or Gravity.END, FloatingOverlayController.layoutFor(OverlayPosition.TOP_RIGHT).gravity)
        assertEquals(Gravity.BOTTOM or Gravity.START, FloatingOverlayController.layoutFor(OverlayPosition.BOTTOM_LEFT).gravity)
        assertEquals(Gravity.BOTTOM or Gravity.END, FloatingOverlayController.layoutFor(OverlayPosition.BOTTOM_RIGHT).gravity)
    }
}
