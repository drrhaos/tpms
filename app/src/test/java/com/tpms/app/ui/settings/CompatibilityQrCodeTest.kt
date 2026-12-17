package com.tpms.app.ui.settings

import com.tpms.app.domain.CompatibilityReportLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompatibilityQrCodeTest {

    private val zone = CompatibilityQrCode.QUIET_ZONE

    @Test
    fun theCodeHasAWhiteQuietZoneOfFourModules() {
        val modules = CompatibilityQrCode.modules("https://example.com/form?a=1")
        val size = modules.size
        modules.forEach { assertEquals(size, it.size) }
        for (y in 0 until size) for (x in 0 until size) {
            val inBorder = x < zone || y < zone || x >= size - zone || y >= size - zone
            if (inBorder) assertFalse("($x, $y)", modules[y][x])
        }
    }

    @Test
    fun finderPatternsSitInsideTheQuietZone() {
        val modules = CompatibilityQrCode.modules("https://example.com/form?a=1")
        val last = modules.size - zone - 1
        // Outer corners of the three finder patterns are dark.
        assertTrue(modules[zone][zone])
        assertTrue(modules[zone][last])
        assertTrue(modules[last][zone])
        // Each finder is a dark ring, a light ring and a dark 3×3 centre (top-left one checked).
        assertFalse(modules[zone + 1][zone + 1])
        assertTrue(modules[zone + 3][zone + 3])
        assertTrue(modules[zone + 6][zone + 6])
    }

    @Test
    fun aLinkAtTheLengthCapStaysAtVersion25OrBelow() {
        val longInfo = "Head unit: платформа FYT, signals=… ".repeat(200)
        val fields = CompatibilityReportLink.Fields(
            unit = "Teyes CC3 2K",
            android = "13 (API 33)",
            appVersion = "1.1.7a4",
            dongle = "QinHeng Electronics USB Serial (1A86:7523)",
            protocol = "Serial 0x55AA",
            techInfo = longInfo
        )
        val link = CompatibilityReportLink.build(fields)
        assertTrue(link.length <= CompatibilityReportLink.MAX_URL_LENGTH)
        assertTrue(link.length > CompatibilityReportLink.MAX_URL_LENGTH - 20)
        val github = CompatibilityReportLink.build(fields, CompatibilityReportLink.Target.GITHUB)
        assertTrue(github.length > CompatibilityReportLink.MAX_URL_LENGTH - 20)
        for (each in listOf(link, github)) {
            val modules = CompatibilityQrCode.modules(each)
            // Version v is 17 + 4v modules: version 25 is 117.
            assertTrue("size ${modules.size}", modules.size - 2 * zone <= 117)
        }
    }
}
