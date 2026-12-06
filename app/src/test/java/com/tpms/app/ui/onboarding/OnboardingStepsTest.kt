package com.tpms.app.ui.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingStepsTest {

    @Test
    fun teyes_endsWithFrontApp() {
        assertEquals(OnboardingSteps.TEYES_WIDGET, OnboardingSteps.lastStep(headUnitSteps = true, frontApp = true))
    }

    @Test
    fun fytWithoutTeyes_endsWithAutoStart() {
        assertEquals(OnboardingSteps.TEYES_PERMISSIONS, OnboardingSteps.lastStep(headUnitSteps = true, frontApp = false))
    }

    @Test
    fun otherDevices_endWithPermissions() {
        assertEquals(OnboardingSteps.PERMISSIONS, OnboardingSteps.lastStep(headUnitSteps = false, frontApp = false))
    }
}
