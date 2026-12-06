package com.tpms.app.ui.widget

/**
 * Car launchers that need their own widget hint, by the package of the
 * default home screen; anything else gets the generic hint.
 */
enum class CarLauncher {
    /** AGAMA Car Launcher: only its own built-in widgets, no third-party ones. */
    AGAMA,

    /** CarWebGuru: places standard Android widgets on its desktops through its own editor. */
    CARWEBGURU,

    OTHER;

    companion object {
        const val AGAMA_PACKAGE = "altergames.carlauncher"
        const val CARWEBGURU_PACKAGE = "com.softartstudio.carwebguru"

        fun of(homePackage: String?): CarLauncher = when (homePackage) {
            AGAMA_PACKAGE -> AGAMA
            CARWEBGURU_PACKAGE -> CARWEBGURU
            else -> OTHER
        }
    }
}
