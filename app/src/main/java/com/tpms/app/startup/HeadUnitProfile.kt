package com.tpms.app.startup

/**
 * The firmware family of the head unit. What matters for a background app is
 * the platform, not the brand on the box: FYT is under Teyes, Joying, Mekede, FunRover, Ekiy, Isudar,
 * NaviFly, KLD and some ATOTO units alike.
 */
enum class HeadUnitPlatform {
    /** FYT (`com.syu.ms`): closes background apps in sleep unless auto start is set in its own menu. */
    FYT,

    /** MediaTek / Autochips with the Reglink firmware: force-stops third-party apps ~22 s after ACC off. */
    MEDIATEK,

    /**
     * Topway TS9/TS10/TS18 (Ownice and many AliExpress units): system version «TS10.x.x_...»; on the
     * same Unisoc chips as FYT, but another firmware — FYT apps do not run there.
     */
    TOPWAY,

    /** Qualcomm (QCM6125, SD665) with `HCTManagerService`: newer Dasaita, ATOTO, Eonon. */
    HCT,

    /** Rockchip PX3/PX5/PX6 with Microntek's `MTCManager` (or `HCTManagerService` on Android 10). */
    MTCD,

    /** Allwinner T3/T5/T7/T8: plain suspend-to-RAM, no known keep-alive list. */
    ALLWINNER,

    /** Anything not recognised: a plain Android device as far as the app knows. */
    OTHER
}

/**
 * What the app needs to know about the head unit: its [platform], whether it is a Teyes (the Teyes
 * launcher only takes apps through FrontApp for Teyes) and whether MediaTek's DuraSpeed is on (it
 * kills background apps on any MediaTek device, head unit or phone).
 */
data class HeadUnitProfile(
    val platform: HeadUnitPlatform,
    val isTeyes: Boolean,
    val hasDuraSpeed: Boolean = false,
    /** ATOTO's own firmware layer (on FYT or Qualcomm): sleep/shutdown switch, one autostart app. */
    val isAtoto: Boolean = false,
    /** DUDU OS launcher (`com.dudu.autoui`, e.g. DUDU7 on FYT): its own autostart and keep-in-memory list. */
    val hasDuduLauncher: Boolean = false
) {
    val isFyt: Boolean get() = platform == HeadUnitPlatform.FYT

    /** FYT with nothing of a brand's own on top: its steps are numbered as on Teyes ("check step 1"). */
    val isPlainFyt: Boolean get() = isFyt && !isAtoto && !hasDuduLauncher

    /** Something closes background apps: onboarding and the system check show its own steps ([HeadUnitSteps]). */
    val hasHeadUnitSteps: Boolean get() =
        platform != HeadUnitPlatform.OTHER || hasDuraSpeed || isAtoto || hasDuduLauncher

    /** FrontApp for Teyes puts apps on the Teyes launcher; on other launchers it is no use. */
    val usesFrontApp: Boolean get() = isTeyes

    /** The FYT MCU mixer may never play the alarm stream: alerts default to the media stream there. */
    val prefersMediaStream: Boolean get() = isFyt

    companion object {
        val GENERIC = HeadUnitProfile(HeadUnitPlatform.OTHER, isTeyes = false)
    }
}

/**
 * What the device tells about itself, read once ([HeadUnitSignalReader]) and judged by the pure
 * [HeadUnitDetector]. Blank, null or empty when unknown.
 */
data class HeadUnitSignals(
    val manufacturer: String = "",
    val brand: String = "",
    val model: String = "",
    val product: String = "",
    val device: String = "",
    /** `Build.DISPLAY` (`ro.build.display.id`): Topway writes «TS10.2.2_20231207...» there. */
    val display: String = "",
    /** Installed packages among the ones the detector asks about (or visible with their prefixes). */
    val packages: Set<String> = emptySet(),
    /** `ro.build.fytmanufacturer`: set by every FYT firmware (1 = universal, 116 = Mekede, ...). */
    val fytManufacturer: String? = null,
    /** `ro.board.platform`: the SoC family (UIS7862 is FYT and Topway alike, so never a verdict alone). */
    val boardPlatform: String? = null,
    /** Which of [HeadUnitDetector.MARKER_FILES] exist. */
    val files: Set<String> = emptySet(),
    /** `/proc/version`: names the Allwinner kernels (`sun8iw`, `sun50iw`). */
    val procVersion: String = "",
    /** `persist.duraspeed.support` or `ro.mtk_bg_power_saving_support` is 1. */
    val duraSpeed: Boolean = false
)

/** Pure: signals in, profile out. */
object HeadUnitDetector {

    const val FYT_MS_PACKAGE = "com.syu.ms"
    const val MICRONTEK_BOOT_CONTROL = "com.microntek.bootcontrol"
    const val DUDU_LAUNCHER = "com.dudu.autoui"

    /** Packages worth asking the package manager about by name (they are also declared in `<queries>`). */
    val KNOWN_PACKAGES = listOf(
        FYT_MS_PACKAGE, "com.syu.canbus", "com.teyes.settings", "ru.fytmods.frontapp", MICRONTEK_BOOT_CONTROL,
        DUDU_LAUNCHER
    )

    const val FYT_KEEP_ALIVE_LIST = "/oem/app/pwctl_config.xml"
    const val MTC_MANAGER = "/system/priv-app/MTCManager"
    const val HCT_MANAGER = "/system/priv-app/HCTManagerService"
    private val REGLINK_LISTS = listOf(
        "/system/etc/reglink_autorun_whitelist.txt",
        "/system/etc/reglink_background_app_whitelist.txt",
        "/system/etc/suspend_kill_whitelist.txt"
    )

    /** Files whose presence names a platform (HeadUnit Revived guide). */
    val MARKER_FILES: List<String> = listOf(FYT_KEEP_ALIVE_LIST, MTC_MANAGER, HCT_MANAGER) + REGLINK_LISTS

    private val FYT_PACKAGE_PREFIXES = listOf("com.syu.", "com.fyt")
    private val TEYES_PACKAGE_PREFIXES = listOf("com.teyes", "ru.teyes")

    /** Kingbeats K2+ runs the Teyes firmware (one 4PDA thread for SPRO+/CC2+/CC3 and K2+). */
    private val TEYES_NAME_HINTS = listOf("teyes", "kingbeats")

    /** Teyes models, as whole words of the build strings ("cc3", not any "...cc3..." inside a word). */
    private val TEYES_MODELS = setOf("cc2", "cc2l", "cc3", "spro", "tpro", "tpro2")

    private val FYT_NAME_HINTS = listOf("fyt")

    /** HCT on Qualcomm; the same service on a Rockchip board is MTCD on Android 10. */
    private val QUALCOMM_BOARDS = listOf("qcm6125", "msm8953", "sm6125", "trinket")

    /** Autochips (AC8227L/AC8257): car chips only, unlike MediaTek's phone SoCs (mt67xx). */
    private val AUTOCHIPS_BOARD_PREFIX = "ac82"

    private val ALLWINNER_HINTS = listOf("allwinner", "sun8iw", "sun50iw")

    /** Topway system versions («TS10.2.2_...») and its UI package (`com.ts.MainUI`, case varies). */
    private val TOPWAY_DISPLAY = Regex("^ts(9|10|18)[._]", RegexOption.IGNORE_CASE)
    private const val TOPWAY_UI_PACKAGE = "com.ts.mainui"

    fun detect(signals: HeadUnitSignals): HeadUnitProfile {
        val names = listOf(signals.manufacturer, signals.brand, signals.model, signals.product, signals.device)
            .joinToString(" ")
            .lowercase()
        val words = names.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.toSet()
        val board = signals.boardPlatform.orEmpty().lowercase()

        val teyes = signals.packages.any { pkg -> TEYES_PACKAGE_PREFIXES.any { pkg.startsWith(it) } } ||
            TEYES_NAME_HINTS.any { names.contains(it) } ||
            words.any { it in TEYES_MODELS }

        val fyt = teyes ||
            !signals.fytManufacturer.isNullOrBlank() ||
            FYT_KEEP_ALIVE_LIST in signals.files ||
            signals.packages.any { pkg -> FYT_PACKAGE_PREFIXES.any { pkg.startsWith(it) } } ||
            FYT_NAME_HINTS.any { names.contains(it) }

        val hctService = HCT_MANAGER in signals.files
        val topway = TOPWAY_DISPLAY.containsMatchIn(signals.display.trim()) ||
            signals.packages.any { it.lowercase().startsWith(TOPWAY_UI_PACKAGE) }
        val platform = when {
            fyt -> HeadUnitPlatform.FYT
            topway -> HeadUnitPlatform.TOPWAY
            hctService && QUALCOMM_BOARDS.any { board.startsWith(it) } -> HeadUnitPlatform.HCT
            MTC_MANAGER in signals.files || hctService || MICRONTEK_BOOT_CONTROL in signals.packages ->
                HeadUnitPlatform.MTCD
            REGLINK_LISTS.any { it in signals.files } || board.startsWith(AUTOCHIPS_BOARD_PREFIX) ->
                HeadUnitPlatform.MEDIATEK
            board.startsWith("sun") || ALLWINNER_HINTS.any { signals.procVersion.lowercase().contains(it) } ->
                HeadUnitPlatform.ALLWINNER
            else -> HeadUnitPlatform.OTHER
        }

        return HeadUnitProfile(
            platform = platform,
            isTeyes = teyes,
            hasDuraSpeed = signals.duraSpeed,
            isAtoto = names.contains("atoto"),
            hasDuduLauncher = signals.packages.any { it.startsWith("com.dudu.") }
        )
    }

    /**
     * One diagnostic line: what was detected and from what, so a report from an unknown head unit
     * shows which signals to add.
     */
    fun describe(signals: HeadUnitSignals, profile: HeadUnitProfile, homePackage: String?): String =
        "Head unit: platform=${profile.platform}" +
            (if (profile.isTeyes) " (Teyes)" else "") +
            (if (profile.hasDuraSpeed) " +DuraSpeed" else "") +
            (if (profile.isAtoto) " +ATOTO" else "") +
            (if (profile.hasDuduLauncher) " +DUDU" else "") +
            ", fytmanufacturer=${signals.fytManufacturer ?: "-"}" +
            ", board.platform=${signals.boardPlatform ?: "-"}" +
            ", display=${signals.display.ifBlank { "-" }}" +
            ", files=${signals.files.sorted().joinToString().ifEmpty { "-" }}" +
            ", packages=${signals.packages.sorted().joinToString().ifEmpty { "-" }}" +
            ", home=${homePackage ?: "-"}"

    /** Prefixes the reader keeps from the visible installed packages. */
    val PACKAGE_PREFIXES: List<String> =
        FYT_PACKAGE_PREFIXES + TEYES_PACKAGE_PREFIXES + listOf("ru.fytmods.", "com.microntek.", "com.dudu.", "com.ts.")
}
