package com.tpms.app.startup

import com.tpms.app.data.settings.TeyesChecklist
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupStatusTest {

    @Test
    fun needsAttention_whenServiceStoppedOnAnyDevice() {
        val status = SetupStatus(
            isTeyesDevice = false,
            checklist = TeyesChecklist(),
            checklistComplete = true,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            serviceRunning = false,
            widgetActive = true
        )
        assertTrue(status.needsAttention)
    }

    @Test
    fun needsAttention_whenServiceStoppedOnTeyes() {
        val status = SetupStatus(
            isTeyesDevice = true,
            checklist = TeyesChecklist(
                autoStart = true,
                batteryUnrestricted = true,
                lockInRecents = true,
                bootCompleted = true,
                autoRunAwake = true,
                frontAppHome = true
            ),
            checklistComplete = true,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            serviceRunning = false,
            widgetActive = true
        )
        assertTrue(status.needsAttention)
    }

    @Test
    fun needsAttention_falseWhenOnlyTeyesChecklistIncompleteOnNonTeyes() {
        val status = SetupStatus(
            isTeyesDevice = false,
            checklist = TeyesChecklist(),
            checklistComplete = false,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            serviceRunning = true,
            widgetActive = false
        )
        assertFalse(status.needsAttention)
    }

    @Test
    fun showFrontAppHint_whenNotAddedViaFrontAppOnTeyes() {
        val status = SetupStatus(
            isTeyesDevice = true,
            checklist = TeyesChecklist(
                autoStart = true,
                batteryUnrestricted = true,
                lockInRecents = true,
                bootCompleted = true,
                autoRunAwake = true,
                frontAppHome = false
            ),
            checklistComplete = true,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            serviceRunning = true,
            widgetActive = false
        )
        assertTrue(status.showFrontAppHint)
        assertFalse(status.needsAttention)
    }

    @Test
    fun fytWithoutTeyes_needsItsStepsButNoFrontApp() {
        val status = SetupStatus(
            isTeyesDevice = false,
            headUnitSteps = true,
            checklist = TeyesChecklist(),
            checklistComplete = false,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            serviceRunning = true,
            widgetActive = false
        )
        assertTrue("FYT closes apps in sleep: its auto start steps count", status.needsAttention)
        assertFalse("FrontApp for Teyes is no use on another launcher", status.showFrontAppHint)
    }

    @Test
    fun fullScreenRefused_onlyMattersWithoutTheRedWindow() {
        val base = SetupStatus(
            isTeyesDevice = false,
            checklist = TeyesChecklist(),
            checklistComplete = true,
            batteryUnrestricted = true,
            notificationsEnabled = true,
            alertChannelLoud = true,
            fullScreenAllowed = false,
            serviceRunning = true,
            widgetActive = true
        )
        assertTrue("the red window draws: no fallback needed", base.fullScreenFallbackOk)
        assertFalse(base.needsAttention)

        val noWindow = base.copy(alertWindowAllowed = false)
        assertFalse(noWindow.fullScreenFallbackOk)
        assertTrue(noWindow.needsAttention)
    }
}
