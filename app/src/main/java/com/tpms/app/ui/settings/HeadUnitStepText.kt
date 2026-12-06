package com.tpms.app.ui.settings

import androidx.annotation.StringRes
import com.tpms.app.R
import com.tpms.app.startup.HeadUnitPlatform
import com.tpms.app.startup.HeadUnitProfile
import com.tpms.app.startup.HeadUnitStep

/** Title and menu path of each head unit step (numbered by the screen, not by the text). */
@StringRes
internal fun HeadUnitStep.titleRes(): Int = when (this) {
    HeadUnitStep.FYT_AUTO_START -> R.string.settings_teyes_auto_start
    HeadUnitStep.FYT_AUTO_RUN_AWAKE -> R.string.settings_teyes_auto_run_awake
    HeadUnitStep.FYT_BATTERY -> R.string.settings_teyes_battery
    HeadUnitStep.FYT_LOCK -> R.string.settings_teyes_lock
    HeadUnitStep.FYT_BOOT -> R.string.settings_teyes_boot
    HeadUnitStep.QUICK_BOOT_OFF -> R.string.head_unit_step_quick_boot_off
    HeadUnitStep.TOPWAY_NO_SLEEP -> R.string.head_unit_step_topway_no_sleep
    HeadUnitStep.SLEEP_WHITELIST -> R.string.head_unit_step_sleep_whitelist
    HeadUnitStep.HCT_WHITELIST -> R.string.head_unit_step_hct_whitelist
    HeadUnitStep.BOOT_CONTROL -> R.string.head_unit_step_boot_control
    HeadUnitStep.DURASPEED -> R.string.head_unit_step_duraspeed
    HeadUnitStep.LAUNCHER_AUTOSTART -> R.string.head_unit_step_launcher_autostart
    HeadUnitStep.USB_DEFAULT -> R.string.head_unit_step_usb_default
    HeadUnitStep.ATOTO_SHUTDOWN -> R.string.head_unit_step_atoto_shutdown
    HeadUnitStep.ATOTO_NAV_AUTOSTART -> R.string.head_unit_step_atoto_nav_autostart
    HeadUnitStep.DUDU_AUTOSTART -> R.string.head_unit_step_dudu_autostart
    HeadUnitStep.DUDU_KEEP_IN_MEMORY -> R.string.head_unit_step_dudu_keep_in_memory
}

@StringRes
internal fun HeadUnitStep.hintRes(): Int = when (this) {
    HeadUnitStep.FYT_AUTO_START -> R.string.settings_teyes_auto_start_hint
    HeadUnitStep.FYT_AUTO_RUN_AWAKE -> R.string.settings_teyes_auto_run_awake_hint
    HeadUnitStep.FYT_BATTERY -> R.string.settings_teyes_battery_hint
    HeadUnitStep.FYT_LOCK -> R.string.settings_teyes_lock_hint
    HeadUnitStep.FYT_BOOT -> R.string.settings_teyes_boot_hint
    HeadUnitStep.QUICK_BOOT_OFF -> R.string.head_unit_step_quick_boot_off_hint
    HeadUnitStep.TOPWAY_NO_SLEEP -> R.string.head_unit_step_topway_no_sleep_hint
    HeadUnitStep.SLEEP_WHITELIST -> R.string.head_unit_step_sleep_whitelist_hint
    HeadUnitStep.HCT_WHITELIST -> R.string.head_unit_step_hct_whitelist_hint
    HeadUnitStep.BOOT_CONTROL -> R.string.head_unit_step_boot_control_hint
    HeadUnitStep.DURASPEED -> R.string.head_unit_step_duraspeed_hint
    HeadUnitStep.LAUNCHER_AUTOSTART -> R.string.head_unit_step_launcher_autostart_hint
    HeadUnitStep.USB_DEFAULT -> R.string.head_unit_step_usb_default_hint
    HeadUnitStep.ATOTO_SHUTDOWN -> R.string.head_unit_step_atoto_shutdown_hint
    HeadUnitStep.ATOTO_NAV_AUTOSTART -> R.string.head_unit_step_atoto_nav_autostart_hint
    HeadUnitStep.DUDU_AUTOSTART -> R.string.head_unit_step_dudu_autostart_hint
    HeadUnitStep.DUDU_KEEP_IN_MEMORY -> R.string.head_unit_step_dudu_keep_in_memory_hint
}

/** Section title of the head unit's steps in the system check. */
@StringRes
internal fun HeadUnitProfile.stepsTitleRes(): Int = when {
    isTeyes -> R.string.settings_teyes_permissions
    hasDuduLauncher -> R.string.head_unit_title_dudu
    isAtoto -> R.string.head_unit_title_atoto
    else -> when (platform) {
        HeadUnitPlatform.FYT -> R.string.settings_fyt_head_unit
        HeadUnitPlatform.MEDIATEK -> R.string.head_unit_title_mediatek
        HeadUnitPlatform.TOPWAY -> R.string.head_unit_title_topway
        HeadUnitPlatform.HCT -> R.string.head_unit_title_hct
        HeadUnitPlatform.MTCD -> R.string.head_unit_title_mtcd
        HeadUnitPlatform.ALLWINNER -> R.string.head_unit_title_allwinner
        HeadUnitPlatform.OTHER -> R.string.head_unit_title_background
    }
}

/** Label of the button that opens the settings the steps live in. */
@StringRes
internal fun HeadUnitProfile.openSettingsRes(): Int =
    if (isTeyes) R.string.settings_open_teyes_settings else R.string.open_head_unit_settings
