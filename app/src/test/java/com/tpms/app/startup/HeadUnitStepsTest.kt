package com.tpms.app.startup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadUnitStepsTest {

    private fun profile(platform: HeadUnitPlatform, duraSpeed: Boolean = false) =
        HeadUnitProfile(platform, isTeyes = false, hasDuraSpeed = duraSpeed)

    @Test
    fun fyt_keepsItsFiveStepsInOrder() {
        assertEquals(
            listOf(
                HeadUnitStep.FYT_AUTO_START,
                HeadUnitStep.FYT_AUTO_RUN_AWAKE,
                HeadUnitStep.FYT_BATTERY,
                HeadUnitStep.FYT_LOCK,
                HeadUnitStep.FYT_BOOT
            ),
            HeadUnitSteps.forProfile(profile(HeadUnitPlatform.FYT))
        )
    }

    @Test
    fun fytOnboarding_asksOnlyForAutoStart() {
        assertEquals(
            listOf(HeadUnitStep.FYT_AUTO_START, HeadUnitStep.FYT_AUTO_RUN_AWAKE),
            HeadUnitSteps.forOnboarding(profile(HeadUnitPlatform.FYT))
        )
    }

    @Test
    fun otherPlatforms_endWithUsbDefault_andShowAllInOnboarding() {
        listOf(
            HeadUnitPlatform.MEDIATEK,
            HeadUnitPlatform.TOPWAY,
            HeadUnitPlatform.HCT,
            HeadUnitPlatform.MTCD,
            HeadUnitPlatform.ALLWINNER
        )
            .forEach { platform ->
                val steps = HeadUnitSteps.forProfile(profile(platform))
                assertEquals(platform.name, HeadUnitStep.USB_DEFAULT, steps.last())
                assertEquals(platform.name, steps, HeadUnitSteps.forOnboarding(profile(platform)))
            }
    }

    @Test
    fun mediatek_turnsQuickBootOffFirst() {
        assertEquals(HeadUnitStep.QUICK_BOOT_OFF, HeadUnitSteps.forProfile(profile(HeadUnitPlatform.MEDIATEK)).first())
    }

    @Test
    fun duraSpeed_addsItsStepAnywhere() {
        assertEquals(listOf(HeadUnitStep.DURASPEED), HeadUnitSteps.forProfile(profile(HeadUnitPlatform.OTHER, duraSpeed = true)))
        assertTrue(HeadUnitStep.DURASPEED in HeadUnitSteps.forProfile(profile(HeadUnitPlatform.MEDIATEK, duraSpeed = true)))
    }

    @Test
    fun plainDevice_hasNoSteps() {
        assertTrue(HeadUnitSteps.forProfile(HeadUnitProfile.GENERIC).isEmpty())
        assertTrue("nothing to do is done", HeadUnitSteps.isComplete(HeadUnitProfile.GENERIC, emptySet()))
    }

    @Test
    fun complete_onlyWhenEveryStepIsTicked() {
        val mtcd = profile(HeadUnitPlatform.MTCD)
        val keys = HeadUnitSteps.forProfile(mtcd).map { it.key }.toSet()
        assertTrue(HeadUnitSteps.isComplete(mtcd, keys))
        assertFalse(HeadUnitSteps.isComplete(mtcd, keys - HeadUnitStep.USB_DEFAULT.key))
    }

    @Test
    fun keysAreUniqueAndRoundTrip() {
        val keys = HeadUnitStep.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        HeadUnitStep.entries.forEach { assertEquals(it, HeadUnitStep.fromKey(it.key)) }
    }

    @Test
    fun fytStepsKeepTheOldChecklistKeys() {
        // Stored in the teyes_* preferences via SettingsStore.setTeyesChecklistItem: same keys as before.
        assertEquals(
            setOf("auto_start", "auto_run_awake", "battery", "lock", "boot"),
            HeadUnitStep.entries.filter { it.fytFlag }.map { it.key }.toSet()
        )
    }

    @Test
    fun duduOnFyt_putsItsOwnStepsFirst_andAsksForThemInOnboarding() {
        val profile = HeadUnitProfile(HeadUnitPlatform.FYT, isTeyes = false, hasDuduLauncher = true)
        val steps = HeadUnitSteps.forProfile(profile)
        assertEquals(listOf(HeadUnitStep.DUDU_AUTOSTART, HeadUnitStep.DUDU_KEEP_IN_MEMORY), steps.take(2))
        assertEquals(
            listOf(
                HeadUnitStep.DUDU_AUTOSTART,
                HeadUnitStep.DUDU_KEEP_IN_MEMORY,
                HeadUnitStep.FYT_AUTO_START,
                HeadUnitStep.FYT_AUTO_RUN_AWAKE
            ),
            HeadUnitSteps.forOnboarding(profile)
        )
        assertFalse(profile.isPlainFyt)
    }

    @Test
    fun atotoOnQualcomm_addsShutdownAndAutostartBeforeThePlatform() {
        val profile = HeadUnitProfile(HeadUnitPlatform.HCT, isTeyes = false, isAtoto = true)
        val steps = HeadUnitSteps.forProfile(profile)
        assertEquals(listOf(HeadUnitStep.ATOTO_SHUTDOWN, HeadUnitStep.ATOTO_NAV_AUTOSTART), steps.take(2))
        assertEquals(HeadUnitStep.USB_DEFAULT, steps.last())
    }

    @Test
    fun atotoOnUnknownPlatform_stillHasSteps() {
        val profile = HeadUnitProfile(HeadUnitPlatform.OTHER, isTeyes = false, isAtoto = true)
        assertTrue(profile.hasHeadUnitSteps)
        assertEquals(listOf(HeadUnitStep.ATOTO_SHUTDOWN, HeadUnitStep.ATOTO_NAV_AUTOSTART), HeadUnitSteps.forProfile(profile))
    }
}
