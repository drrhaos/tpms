package com.tpms.app.startup

/**
 * A step the user does by hand in the head unit's own settings (the app cannot read them). [key] is
 * what is stored once ticked: the FYT steps keep the old `teyes_*` preferences ([fytFlag]), the
 * others share one set (`head_unit_steps_done`).
 */
enum class HeadUnitStep(val key: String, val fytFlag: Boolean = false) {
    FYT_AUTO_START("auto_start", fytFlag = true),
    FYT_AUTO_RUN_AWAKE("auto_run_awake", fytFlag = true),
    FYT_BATTERY("battery", fytFlag = true),
    FYT_LOCK("lock", fytFlag = true),
    FYT_BOOT("boot", fytFlag = true),

    /** MediaTek: Quick Boot off → a real boot after the ignition, with `BOOT_COMPLETED`. */
    QUICK_BOOT_OFF("quick_boot_off"),

    /** Topway: GENERAL → SLEEP → «No sleep»: every start is a real boot with `BOOT_COMPLETED`. */
    TOPWAY_NO_SLEEP("topway_no_sleep"),

    /** MediaTek: «Whitelist of programs to run after sleep», on the firmwares that have it. */
    SLEEP_WHITELIST("sleep_whitelist"),

    /** HCT: the Malaysk firmware's whitelist (stock HCT has none). */
    HCT_WHITELIST("hct_whitelist"),

    /** MTCD: Microntek's BootControl app. */
    BOOT_CONTROL("boot_control"),

    /** ATOTO: «Shutdown» instead of «Sleep» → a real boot after the ignition. */
    ATOTO_SHUTDOWN("atoto_shutdown"),

    /** ATOTO: the factory «auto start navigation» set to TPMS (only one app auto starts there). */
    ATOTO_NAV_AUTOSTART("atoto_nav_autostart"),

    /** DUDU OS: «auto start» with the first and the second launch allowed. */
    DUDU_AUTOSTART("dudu_autostart"),

    /** DUDU launcher: the list of apps it must not unload from memory. */
    DUDU_KEEP_IN_MEMORY("dudu_keep_in_memory"),

    /** MediaTek DuraSpeed: allow the app or turn it off. */
    DURASPEED("duraspeed"),

    /** A car launcher (FCC, CarWebGuru, AGAMA) starts the app at start-up. */
    LAUNCHER_AUTOSTART("launcher_autostart"),

    /**
     * USB "use by default" ticked: the system then opens the app by itself when the dongle comes back
     * after sleep — the one way up after a force-stop.
     */
    USB_DEFAULT("usb_default");

    companion object {
        fun fromKey(key: String): HeadUnitStep? = entries.firstOrNull { it.key == key }
    }
}

/** Pure: which steps a head unit asks for, and whether they are done. */
object HeadUnitSteps {

    fun forProfile(profile: HeadUnitProfile): List<HeadUnitStep> {
        val platformSteps = when (profile.platform) {
            HeadUnitPlatform.FYT -> listOf(
                HeadUnitStep.FYT_AUTO_START,
                HeadUnitStep.FYT_AUTO_RUN_AWAKE,
                HeadUnitStep.FYT_BATTERY,
                HeadUnitStep.FYT_LOCK,
                HeadUnitStep.FYT_BOOT
            )
            HeadUnitPlatform.MEDIATEK -> listOf(
                HeadUnitStep.QUICK_BOOT_OFF,
                HeadUnitStep.SLEEP_WHITELIST,
                HeadUnitStep.USB_DEFAULT
            )
            HeadUnitPlatform.TOPWAY -> listOf(
                HeadUnitStep.TOPWAY_NO_SLEEP,
                HeadUnitStep.LAUNCHER_AUTOSTART,
                HeadUnitStep.USB_DEFAULT
            )
            HeadUnitPlatform.HCT -> listOf(
                HeadUnitStep.HCT_WHITELIST,
                HeadUnitStep.LAUNCHER_AUTOSTART,
                HeadUnitStep.USB_DEFAULT
            )
            HeadUnitPlatform.MTCD -> listOf(
                HeadUnitStep.BOOT_CONTROL,
                HeadUnitStep.LAUNCHER_AUTOSTART,
                HeadUnitStep.USB_DEFAULT
            )
            HeadUnitPlatform.ALLWINNER -> listOf(
                HeadUnitStep.LAUNCHER_AUTOSTART,
                HeadUnitStep.USB_DEFAULT
            )
            HeadUnitPlatform.OTHER -> emptyList()
        }
        // The brand's own layer comes first: it decides whether the app survives sleep at all.
        val shellSteps = buildList {
            if (profile.hasDuduLauncher) {
                add(HeadUnitStep.DUDU_AUTOSTART)
                add(HeadUnitStep.DUDU_KEEP_IN_MEMORY)
            }
            if (profile.isAtoto) {
                add(HeadUnitStep.ATOTO_SHUTDOWN)
                add(HeadUnitStep.ATOTO_NAV_AUTOSTART)
            }
        }
        val duraSpeed = if (profile.hasDuraSpeed) listOf(HeadUnitStep.DURASPEED) else emptyList()
        return shellSteps + platformSteps + duraSpeed
    }

    /**
     * The steps shown in onboarding: on FYT the auto start ones (the two FYT options — which one keeps
     * apps alive in sleep depends on the firmware — and a brand layer's own); the battery, lock and boot
     * steps wait for the system check. Elsewhere all of them.
     */
    fun forOnboarding(profile: HeadUnitProfile): List<HeadUnitStep> =
        if (profile.isFyt) {
            forProfile(profile).filter { it !in FYT_LATER }
        } else {
            forProfile(profile)
        }

    /** FYT steps left for the system check: onboarding asks only for the auto start ones. */
    private val FYT_LATER = setOf(HeadUnitStep.FYT_BATTERY, HeadUnitStep.FYT_LOCK, HeadUnitStep.FYT_BOOT)

    fun isComplete(profile: HeadUnitProfile, done: Set<String>): Boolean =
        forProfile(profile).all { it.key in done }
}
