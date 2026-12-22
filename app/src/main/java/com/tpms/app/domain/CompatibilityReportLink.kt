package com.tpms.app.domain

import com.tpms.app.domain.model.DongleProtocol
import java.net.URLEncoder

/**
 * Links to the compatibility report forms, pre-filled with what the app knows about this device:
 * the Google Form (no account needed) and the GitHub issue form (a GitHub account needed). Nothing
 * is sent: the user reads the form, answers the rest (sensors, result, sleep...) and submits it.
 */
object CompatibilityReportLink {

    /** Where the report goes. */
    enum class Target { GOOGLE_FORM, GITHUB }

    /** Google Forms fills a question from the `entry.<id>` query parameter of its pre-fill link. */
    const val FORM_URL =
        "https://docs.google.com/forms/d/e/1FAIpQLSenCBW48IBoT8Btg9mXImk0aPJg2nGYt0CYs9o2nG1766PJuA/viewform?usp=pp_url"

    // Question ids of the Google Form's pre-fill link; only the questions the app answers.
    const val ENTRY_UNIT = "entry.771347316"
    const val ENTRY_ANDROID = "entry.1342681525"
    const val ENTRY_APP_VERSION = "entry.211479530"
    const val ENTRY_TECH_INFO = "entry.1447218519"
    const val ENTRY_DONGLE = "entry.755382394"
    const val ENTRY_PROTOCOL = "entry.1777674639"

    /** GitHub fills an issue form's input and textarea fields from query parameters named by the field id. */
    const val GITHUB_URL = "https://github.com/drrhaos/tpms/issues/new?template=head_unit_report.yml"

    // Field ids of `.github/ISSUE_TEMPLATE/head_unit_report.yml`, plus the issue title.
    const val GITHUB_TITLE = "title"
    const val GITHUB_UNIT = "unit"
    const val GITHUB_ANDROID = "android"
    const val GITHUB_APP = "app"
    const val GITHUB_DONGLE = "dongle"
    const val GITHUB_TECH_INFO = "headunit-line"

    /**
     * The link is shown as a QR code: up to 1200 characters it stays at version 25 or below (117
     * modules), still scannable from a head unit screen.
     */
    const val MAX_URL_LENGTH = 1200

    /** Appended to the multi-line tech info when it is cut to keep the link under [MAX_URL_LENGTH]. */
    const val TRUNCATED_MARK = "\n…"

    /** Appended to a one-line answer when it is cut: a short-answer field would show a newline as a stray character. */
    const val INPUT_TRUNCATED_MARK = " …"

    /** Answers; a blank one is left out of the link, so the form shows its empty question. */
    data class Fields(
        val unit: String = "",
        val android: String = "",
        val appVersion: String = "",
        val techInfo: String = "",
        val dongle: String = "",
        /** One of the Google Form's protocol choices ([protocolChoice]), or null when unknown. */
        val protocol: String? = null
    )

    /**
     * The Google Form's multiple-choice option for [protocol], verbatim: Google Forms ignores a
     * pre-filled value that is not exactly one of the options. Null when the protocol is unknown.
     */
    fun protocolChoice(protocol: DongleProtocol?): String? = when (protocol) {
        DongleProtocol.HID_GENERIC -> "USB HID"
        DongleProtocol.SERIAL_AA55 -> "Serial 0x55AA"
        DongleProtocol.DEELIFE -> "Deelife"
        null -> null
    }

    /** "<manufacturer> <model>" as the device reports itself, the manufacturer once when the model repeats it. */
    fun deviceName(manufacturer: String, model: String): String {
        val maker = manufacturer.trim()
        val name = model.trim()
        return when {
            maker.isEmpty() || name.startsWith(maker, ignoreCase = true) -> name
            name.isEmpty() -> maker
            else -> "$maker $name"
        }
    }

    /** How a parameter may be shortened: the tech info is cut first, a choice never (a partial one would not match). */
    private enum class Kind { MULTILINE, INPUT, CHOICE }

    private class Param(val key: String, val value: String, val kind: Kind)

    fun build(fields: Fields, target: Target = Target.GOOGLE_FORM, maxLength: Int = MAX_URL_LENGTH): String =
        when (target) {
            Target.GOOGLE_FORM -> build(
                FORM_URL,
                listOf(
                    Param(ENTRY_UNIT, fields.unit, Kind.INPUT),
                    Param(ENTRY_ANDROID, fields.android, Kind.INPUT),
                    Param(ENTRY_APP_VERSION, fields.appVersion, Kind.INPUT),
                    Param(ENTRY_DONGLE, fields.dongle, Kind.INPUT),
                    Param(ENTRY_PROTOCOL, fields.protocol.orEmpty(), Kind.CHOICE),
                    Param(ENTRY_TECH_INFO, fields.techInfo, Kind.MULTILINE)
                ),
                maxLength
            )
            Target.GITHUB -> build(
                GITHUB_URL,
                listOf(
                    Param(GITHUB_TITLE, githubTitle(fields.unit), Kind.INPUT),
                    Param(GITHUB_UNIT, fields.unit, Kind.INPUT),
                    Param(GITHUB_ANDROID, fields.android, Kind.INPUT),
                    Param(GITHUB_APP, fields.appVersion, Kind.INPUT),
                    // The GitHub form asks for the dongle and its protocol in one field.
                    Param(GITHUB_DONGLE, dongleWithProtocol(fields), Kind.INPUT),
                    Param(GITHUB_TECH_INFO, fields.techInfo, Kind.MULTILINE)
                ),
                maxLength
            )
        }

    private fun dongleWithProtocol(fields: Fields): String =
        listOf(fields.dongle.trim(), fields.protocol.orEmpty()).filter(String::isNotBlank).joinToString(", ")

    private fun githubTitle(unit: String): String =
        if (unit.isBlank()) "Compatibility report" else "Compatibility: ${unit.trim()}"

    private fun build(base: String, all: List<Param>, maxLength: Int): String {
        val params = all.filter { it.value.isNotBlank() }
            .map { Param(it.key, it.value.trim(), it.kind) }
            .toMutableList()

        fun url() = base + params.joinToString("") { "&${it.key}=${encode(it.value)}" }

        // Cut the tech info first, then the longest answer, then drop a choice. Each pass shortens or
        // drops one parameter, so this ends.
        var link = url()
        while (link.length > maxLength) {
            val index = params.indexOfFirst { it.kind == Kind.MULTILINE }.takeIf { it >= 0 }
                ?: params.indices.filter { params[it].kind == Kind.INPUT }
                    .maxByOrNull { encode(params[it].value).length }
                ?: params.indices.lastOrNull()
                ?: break
            val param = params[index]
            val mark = if (param.kind == Kind.MULTILINE) TRUNCATED_MARK else INPUT_TRUNCATED_MARK
            val budget = encode(param.value).length - (link.length - maxLength) - encode(mark).length
            val cut = if (param.kind == Kind.CHOICE) "" else prefixWithin(param.value, budget).trimEnd()
            if (cut.isEmpty()) params.removeAt(index) else params[index] = Param(param.key, cut + mark, param.kind)
            link = url()
        }
        return link
    }

    /** UTF-8 query encoding with spaces as `%20`, which every decoder reads as a space (`+` only form decoders do). */
    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    /** The longest prefix of [value] whose encoded length is at most [budget], never splitting a code point. */
    private fun prefixWithin(value: String, budget: Int): String {
        if (budget <= 0) return ""
        var used = 0
        var end = 0
        while (end < value.length) {
            val next = value.offsetByCodePoints(end, 1)
            val cost = encode(value.substring(end, next)).length
            if (used + cost > budget) break
            used += cost
            end = next
        }
        return value.substring(0, end)
    }
}
