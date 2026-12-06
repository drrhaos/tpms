package com.tpms.app.ui.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetStatusSummaryTest {

    private fun tire(label: String, status: WidgetTireStatus, muted: Boolean = false) =
        WidgetTireSlot(label = label, pressureText = "2.3", status = status, muted = muted)

    @Test
    fun alertWinsOverWarningAndNormal() {
        val summary = WidgetStatusSummary.of(
            listOf(
                tire("FL", WidgetTireStatus.OK),
                tire("FR", WidgetTireStatus.WARNING),
                tire("RL", WidgetTireStatus.ALERT),
                tire("RR", WidgetTireStatus.OK)
            )
        )
        assertEquals("RL", summary.worst?.label)
        assertEquals(WidgetTireStatus.ALERT, summary.status)
    }

    @Test
    fun amongEqualsTheFirstSlot() {
        val summary = WidgetStatusSummary.of(
            listOf(tire("FL", WidgetTireStatus.WARNING), tire("FR", WidgetTireStatus.WARNING))
        )
        assertEquals("FL", summary.worst?.label)
    }

    @Test
    fun allNormal_isNormal() {
        val summary = WidgetStatusSummary.of(listOf(tire("FL", WidgetTireStatus.OK), tire("FR", WidgetTireStatus.OK)))
        assertEquals(WidgetTireStatus.OK, summary.status)
    }

    @Test
    fun noData_isEmpty() {
        val summary = WidgetStatusSummary.of(
            listOf(tire("FL", WidgetTireStatus.EMPTY), tire("FR", WidgetTireStatus.EMPTY))
        )
        assertNull(summary.worst)
        assertEquals(WidgetTireStatus.EMPTY, summary.status)
    }

    @Test
    fun staleMutedWheel_countsAsNoData() {
        // A muted (stale, no alert) wheel looks like an empty slot everywhere: the tile follows.
        val summary = WidgetStatusSummary.of(
            listOf(tire("FL", WidgetTireStatus.WARNING, muted = true), tire("FR", WidgetTireStatus.OK))
        )
        assertEquals("FR", summary.worst?.label)
        assertEquals(WidgetTireStatus.OK, summary.status)
    }
}
