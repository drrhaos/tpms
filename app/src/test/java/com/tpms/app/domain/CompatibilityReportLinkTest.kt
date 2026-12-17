package com.tpms.app.domain

import com.tpms.app.domain.CompatibilityReportLink.Fields
import com.tpms.app.domain.model.DongleProtocol
import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CompatibilityReportLinkTest {

    private val form = "https://docs.google.com/forms/d/e/1FAIpQLSenCBW48IBoT8Btg9mXImk0aPJg2nGYt0CYs9o2nG1766PJuA/viewform"

    private fun query(link: String): Map<String, String> =
        link.substringAfter('?').split('&').associate { pair ->
            pair.substringBefore('=') to URLDecoder.decode(pair.substringAfter('='), "UTF-8")
        }

    @Test
    fun everyAnswerGoesToItsQuestion() {
        val link = CompatibilityReportLink.build(
            Fields(
                unit = "Teyes CC3",
                android = "10 (API 29)",
                appVersion = "1.1.7a4",
                techInfo = "Head unit: FYT",
                dongle = "TPMS (1A86:7523)",
                protocol = "Serial 0x55AA"
            )
        )
        assertTrue(link, link.startsWith("$form?usp=pp_url&"))
        assertEquals(
            mapOf(
                "usp" to "pp_url",
                "entry.771347316" to "Teyes CC3",
                "entry.1342681525" to "10 (API 29)",
                "entry.211479530" to "1.1.7a4",
                "entry.1447218519" to "Head unit: FYT",
                "entry.755382394" to "TPMS (1A86:7523)",
                "entry.1777674639" to "Serial 0x55AA"
            ),
            query(link)
        )
    }

    @Test
    fun githubLinkUsesTheIssueFormIds() {
        val link = CompatibilityReportLink.build(
            Fields(
                unit = "Teyes CC3",
                android = "10 (API 29)",
                appVersion = "1.1.7a4",
                techInfo = "Head unit: FYT",
                dongle = "TPMS (1A86:7523)",
                protocol = "Serial 0x55AA"
            ),
            CompatibilityReportLink.Target.GITHUB
        )
        assertTrue(link, link.startsWith("https://github.com/drrhaos/tpms/issues/new?template=head_unit_report.yml&"))
        assertEquals(
            mapOf(
                "template" to "head_unit_report.yml",
                "title" to "Compatibility: Teyes CC3",
                "unit" to "Teyes CC3",
                "android" to "10 (API 29)",
                "app" to "1.1.7a4",
                "dongle" to "TPMS (1A86:7523), Serial 0x55AA",
                "headunit-line" to "Head unit: FYT"
            ),
            query(link)
        )
    }

    @Test
    fun githubLinkWithoutAnswersStillHasATitle() {
        val link = CompatibilityReportLink.build(Fields(), CompatibilityReportLink.Target.GITHUB)
        assertEquals(mapOf("template" to "head_unit_report.yml", "title" to "Compatibility report"), query(link))
        val protocolOnly = CompatibilityReportLink.build(Fields(protocol = "USB HID"), CompatibilityReportLink.Target.GITHUB)
        assertEquals("USB HID", query(protocolOnly)["dongle"])
    }

    @Test
    fun githubLinkIsCutToTheCapTechInfoFirst() {
        val longInfo = "Head unit: платформа FYT ".repeat(200)
        val link = CompatibilityReportLink.build(
            Fields(unit = "Teyes CC3", dongle = "TPMS (1A86:7523)", techInfo = longInfo),
            CompatibilityReportLink.Target.GITHUB
        )
        assertTrue(link.length <= CompatibilityReportLink.MAX_URL_LENGTH)
        assertTrue(link.length > CompatibilityReportLink.MAX_URL_LENGTH - 20)
        val decoded = query(link)
        assertEquals("Teyes CC3", decoded["unit"])
        assertEquals("TPMS (1A86:7523)", decoded["dongle"])
        assertTrue(decoded.getValue("headunit-line").endsWith(CompatibilityReportLink.TRUNCATED_MARK))
    }

    @Test
    fun protocolChoicesMatchTheFormVerbatim() {
        assertEquals("USB HID", CompatibilityReportLink.protocolChoice(DongleProtocol.HID_GENERIC))
        assertEquals("Serial 0x55AA", CompatibilityReportLink.protocolChoice(DongleProtocol.SERIAL_AA55))
        assertEquals("Deelife", CompatibilityReportLink.protocolChoice(DongleProtocol.DEELIFE))
        assertNull(CompatibilityReportLink.protocolChoice(null))
    }

    @Test
    fun spacesAreEncodedAsPercent20NotPlus() {
        val link = CompatibilityReportLink.build(Fields(unit = "Joying 10.1 UIS7862"))
        assertTrue(link, link.endsWith("&entry.771347316=Joying%2010.1%20UIS7862"))
        assertFalse(link.contains('+'))
    }

    @Test
    fun specialCharactersCannotBreakTheQuery() {
        val value = "A&B #1 + 50%\nвторая строка = «да»?"
        val link = CompatibilityReportLink.build(Fields(techInfo = value))
        val raw = link.substringAfter("entry.1447218519=")
        listOf('&', '#', ' ', '\n', '=', '?', '+').forEach { assertFalse("$it in $raw", raw.contains(it)) }
        assertTrue(raw.contains("%D0%B2%D1%82%D0%BE%D1%80%D0%B0%D1%8F")) // "вторая" in UTF-8
        assertTrue(raw.contains("%0A"))
        assertEquals(value, query(link)["entry.1447218519"])
    }

    @Test
    fun blankAndUnknownAnswersAreLeftOut() {
        val link = CompatibilityReportLink.build(
            Fields(unit = "  ", android = "", appVersion = "1.0", techInfo = "\n", dongle = "1A86:7523", protocol = null)
        )
        assertEquals(setOf("usp", "entry.211479530", "entry.755382394"), query(link).keys)
    }

    @Test
    fun valuesAreTrimmed() {
        val link = CompatibilityReportLink.build(Fields(android = "  14 (API 34)\n"))
        assertEquals("14 (API 34)", query(link)["entry.1342681525"])
    }

    @Test
    fun longTechInfoIsCutFirstKeepingTheOtherAnswers() {
        val longInfo = "Head unit: платформа FYT ".repeat(200)
        val fields = Fields(unit = "Teyes CC3", android = "10 (API 29)", dongle = "TPMS (1A86:7523)", protocol = "USB HID", techInfo = longInfo)
        val link = CompatibilityReportLink.build(fields)
        assertTrue(link.length <= CompatibilityReportLink.MAX_URL_LENGTH)
        assertTrue(link.length > CompatibilityReportLink.MAX_URL_LENGTH - 20)
        val decoded = query(link)
        assertEquals("Teyes CC3", decoded["entry.771347316"])
        assertEquals("TPMS (1A86:7523)", decoded["entry.755382394"])
        assertEquals("USB HID", decoded["entry.1777674639"])
        val cut = decoded.getValue("entry.1447218519")
        assertTrue(cut.endsWith(CompatibilityReportLink.TRUNCATED_MARK))
        assertTrue(longInfo.startsWith(cut.removeSuffix(CompatibilityReportLink.TRUNCATED_MARK)))
    }

    @Test
    fun aCutInputAnswerGetsNoNewlineAndTheChoiceStaysWhole() {
        val longUnit = "Head unit model ".repeat(100)
        val link = CompatibilityReportLink.build(Fields(unit = longUnit, protocol = "Deelife"), maxLength = 400)
        assertTrue(link.length <= 400)
        val decoded = query(link)
        val cut = decoded.getValue("entry.771347316")
        assertTrue(cut, cut.endsWith(CompatibilityReportLink.INPUT_TRUNCATED_MARK))
        assertFalse(cut.contains('\n'))
        assertTrue(longUnit.startsWith(cut.removeSuffix(CompatibilityReportLink.INPUT_TRUNCATED_MARK)))
        assertEquals("Deelife", decoded["entry.1777674639"])
    }

    @Test
    fun cuttingNeverSplitsASurrogatePair() {
        val link = CompatibilityReportLink.build(Fields(techInfo = "😀".repeat(1000)), maxLength = 500)
        assertTrue(link.length <= 500)
        val cut = query(link).getValue("entry.1447218519").removeSuffix(CompatibilityReportLink.TRUNCATED_MARK)
        assertTrue(cut.isNotEmpty())
        assertEquals(cut.length / 2, cut.codePointCount(0, cut.length))
    }

    @Test
    fun aLimitBelowTheBareFormDropsAllAnswers() {
        val link = CompatibilityReportLink.build(Fields(unit = "U", techInfo = "line", protocol = "USB HID"), maxLength = 10)
        assertEquals(CompatibilityReportLink.FORM_URL, link)
    }

    @Test
    fun deviceNameNamesTheMakerOnce() {
        assertEquals("alps UIS7862", CompatibilityReportLink.deviceName("alps", "UIS7862"))
        assertEquals("Teyes CC3", CompatibilityReportLink.deviceName("teyes", "Teyes CC3"))
        assertEquals("QCM", CompatibilityReportLink.deviceName(" ", "QCM"))
        assertEquals("alps", CompatibilityReportLink.deviceName("alps", ""))
        assertEquals("", CompatibilityReportLink.deviceName("", " "))
    }
}
