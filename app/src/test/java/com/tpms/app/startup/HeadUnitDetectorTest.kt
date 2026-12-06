package com.tpms.app.startup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadUnitDetectorTest {

    private fun detect(signals: HeadUnitSignals) = HeadUnitDetector.detect(signals)

    @Test
    fun teyesByPackage_isTeyesOnFyt() {
        val profile = detect(HeadUnitSignals(packages = setOf("com.syu.ms", "com.teyes.settings")))
        assertEquals(HeadUnitPlatform.FYT, profile.platform)
        assertTrue(profile.isTeyes)
        assertTrue(profile.usesFrontApp)
        assertTrue(profile.hasHeadUnitSteps)
    }

    @Test
    fun teyesByModel_withoutVisiblePackages() {
        // Android 11+ without <queries> answers: only the build strings are left.
        val profile = detect(HeadUnitSignals(manufacturer = "alps", model = "CC3"))
        assertTrue(profile.isTeyes)
        assertTrue(profile.isFyt)
    }

    @Test
    fun kingbeatsRunsTheTeyesFirmware() {
        assertTrue(detect(HeadUnitSignals(brand = "Kingbeats", model = "K2+")).isTeyes)
    }

    @Test
    fun joyingWithFytProperty_isFytButNotTeyes() {
        val profile = detect(HeadUnitSignals(brand = "JOYING", model = "UIS7862", fytManufacturer = "1"))
        assertEquals(HeadUnitPlatform.FYT, profile.platform)
        assertFalse(profile.isTeyes)
        assertFalse("FrontApp for Teyes needs the Teyes launcher", profile.usesFrontApp)
        assertTrue(profile.hasHeadUnitSteps)
        assertTrue(profile.prefersMediaStream)
    }

    @Test
    fun mekedeBySettingsPackage_isFyt() {
        val profile = detect(HeadUnitSignals(brand = "MEKEDE", packages = setOf("com.syu.ms")))
        assertTrue(profile.isFyt)
        assertFalse(profile.isTeyes)
    }

    @Test
    fun olderFirmwareKeepAliveList_isFyt() {
        assertTrue(detect(HeadUnitSignals(files = setOf(HeadUnitDetector.FYT_KEEP_ALIVE_LIST))).isFyt)
    }

    @Test
    fun topwayOnTheSameChip_isNotFyt() {
        // UIS7862 is under FYT and Topway alike: the chip alone says nothing about the firmware.
        val profile = detect(HeadUnitSignals(model = "TS10 UIS7862", boardPlatform = "ums512"))
        assertEquals(HeadUnitPlatform.OTHER, profile.platform)
        assertFalse(profile.hasHeadUnitSteps)
    }

    @Test
    fun teyesModelNameOnlyAsAWholeWord() {
        assertFalse(detect(HeadUnitSignals(model = "ABCC3X")).isTeyes)
    }

    @Test
    fun phone_isGeneric() {
        val profile = detect(HeadUnitSignals(manufacturer = "Google", brand = "google", model = "Pixel 8"))
        assertEquals(HeadUnitProfile.GENERIC, profile)
        assertFalse(profile.prefersMediaStream)
    }

    @Test
    fun describeNamesTheSignals() {
        val signals = HeadUnitSignals(packages = setOf("com.syu.ms"), fytManufacturer = "116", boardPlatform = "ums512")
        val line = HeadUnitDetector.describe(signals, detect(signals), homePackage = "com.android.launcher3")
        assertEquals(
            "Head unit: platform=FYT, fytmanufacturer=116, board.platform=ums512, display=-, files=-, " +
                "packages=com.syu.ms, home=com.android.launcher3",
            line
        )
    }

    @Test
    fun reglinkWhitelist_isMediatek() {
        val profile = detect(
            HeadUnitSignals(boardPlatform = "mt6765", files = setOf("/system/etc/suspend_kill_whitelist.txt"))
        )
        assertEquals(HeadUnitPlatform.MEDIATEK, profile.platform)
        assertTrue(profile.hasHeadUnitSteps)
        assertFalse(profile.prefersMediaStream)
    }

    @Test
    fun autochipsBoard_isMediatek() {
        assertEquals(HeadUnitPlatform.MEDIATEK, detect(HeadUnitSignals(boardPlatform = "ac8257")).platform)
    }

    @Test
    fun mediatekPhone_isNotAHeadUnit_butDuraSpeedStillCounts() {
        // A phone SoC (mt67xx) alone is no head unit; DuraSpeed kills background apps there too.
        val profile = detect(HeadUnitSignals(boardPlatform = "mt6765", duraSpeed = true))
        assertEquals(HeadUnitPlatform.OTHER, profile.platform)
        assertTrue(profile.hasDuraSpeed)
        assertTrue(profile.hasHeadUnitSteps)
    }

    @Test
    fun hctServiceOnQualcomm_isHct() {
        val profile = detect(HeadUnitSignals(boardPlatform = "qcm6125", files = setOf(HeadUnitDetector.HCT_MANAGER)))
        assertEquals(HeadUnitPlatform.HCT, profile.platform)
    }

    @Test
    fun hctServiceOnRockchip_isMtcd() {
        val profile = detect(HeadUnitSignals(boardPlatform = "rk3368", files = setOf(HeadUnitDetector.HCT_MANAGER)))
        assertEquals(HeadUnitPlatform.MTCD, profile.platform)
    }

    @Test
    fun mtcManager_isMtcd() {
        assertEquals(HeadUnitPlatform.MTCD, detect(HeadUnitSignals(files = setOf(HeadUnitDetector.MTC_MANAGER))).platform)
    }

    @Test
    fun allwinnerKernel_isAllwinner() {
        val profile = detect(HeadUnitSignals(procVersion = "Linux version 4.9.170 (sun8iw11p1) #1 SMP PREEMPT"))
        assertEquals(HeadUnitPlatform.ALLWINNER, profile.platform)
    }

    @Test
    fun fytWinsOverOtherMarkers() {
        val profile = detect(HeadUnitSignals(packages = setOf("com.syu.ms"), files = setOf(HeadUnitDetector.HCT_MANAGER)))
        assertEquals(HeadUnitPlatform.FYT, profile.platform)
    }

    @Test
    fun atotoByBrand() {
        val profile = detect(HeadUnitSignals(brand = "ATOTO", model = "S8G2"))
        assertTrue(profile.isAtoto)
        assertEquals(HeadUnitPlatform.OTHER, profile.platform)
        assertTrue(profile.hasHeadUnitSteps)
    }

    @Test
    fun duduLauncherOnFyt() {
        val profile = detect(HeadUnitSignals(packages = setOf("com.syu.ms", "com.dudu.autoui")))
        assertEquals(HeadUnitPlatform.FYT, profile.platform)
        assertTrue(profile.hasDuduLauncher)
        assertFalse(profile.isPlainFyt)
    }

    @Test
    fun topwayBySystemVersion() {
        val profile = detect(HeadUnitSignals(boardPlatform = "ums512", display = "TS10.2.2_20231207.185924_THEME1"))
        assertEquals(HeadUnitPlatform.TOPWAY, profile.platform)
        assertTrue(profile.hasHeadUnitSteps)
        assertFalse("not FYT: FYT menus and the media default do not apply", profile.prefersMediaStream)
    }

    @Test
    fun topwayByUiPackage() {
        assertEquals(HeadUnitPlatform.TOPWAY, detect(HeadUnitSignals(packages = setOf("com.ts.MainUI"))).platform)
    }

    @Test
    fun ts10OnlyInTheModelName_isNoVerdict() {
        // Sellers put "TS10" in model names of other units too; only the firmware's version counts.
        assertEquals(HeadUnitPlatform.OTHER, detect(HeadUnitSignals(model = "TS10 UIS7862")).platform)
    }
}
