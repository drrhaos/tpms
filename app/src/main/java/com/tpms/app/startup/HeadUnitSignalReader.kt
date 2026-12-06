package com.tpms.app.startup

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

/**
 * Reads [HeadUnitSignals] from the device. On Android 11+ only packages declared in the manifest's
 * `<queries>` are visible by name, so [HeadUnitDetector.KNOWN_PACKAGES] are asked for one by one and
 * the prefix scan only adds what happens to be visible (everything on Android 10 and older).
 */
object HeadUnitSignalReader {

    fun read(context: Context): HeadUnitSignals = HeadUnitSignals(
        manufacturer = Build.MANUFACTURER.orEmpty(),
        brand = Build.BRAND.orEmpty(),
        model = Build.MODEL.orEmpty(),
        product = Build.PRODUCT.orEmpty(),
        device = Build.DEVICE.orEmpty(),
        display = Build.DISPLAY.orEmpty(),
        packages = packages(context.packageManager),
        fytManufacturer = systemProperty("ro.build.fytmanufacturer"),
        boardPlatform = systemProperty("ro.board.platform"),
        files = HeadUnitDetector.MARKER_FILES.filter { exists(it) }.toSet(),
        procVersion = runCatching { File("/proc/version").readText().take(PROC_VERSION_MAX) }.getOrDefault(""),
        duraSpeed = systemProperty("persist.duraspeed.support") == "1" ||
            systemProperty("ro.mtk_bg_power_saving_support") == "1"
    )

    private const val PROC_VERSION_MAX = 512

    private fun exists(path: String): Boolean = runCatching { File(path).exists() }.getOrDefault(false)

    /** Package of the current home screen (launcher), or null if none is set as default. */
    fun homePackage(context: Context): String? = runCatching {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
            ?.takeIf { it != "android" } // "android" = the chooser: no default home
    }.getOrNull()

    private fun packages(pm: PackageManager): Set<String> {
        val byName = HeadUnitDetector.KNOWN_PACKAGES.filter { isInstalled(pm, it) }
        val byPrefix = runCatching {
            pm.getInstalledPackages(0)
                .map { it.packageName }
                .filter { name -> HeadUnitDetector.PACKAGE_PREFIXES.any { name.startsWith(it) } }
        }.getOrDefault(emptyList())
        return (byName + byPrefix).toSortedSet()
    }

    private fun isInstalled(pm: PackageManager, packageName: String): Boolean = runCatching {
        pm.getPackageInfo(packageName, 0)
        true
    }.getOrDefault(false)

    /** `android.os.SystemProperties.get`, hidden but readable by reflection; null if blank or refused. */
    @SuppressLint("PrivateApi")
    private fun systemProperty(name: String): String? = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        clazz.getMethod("get", String::class.java).invoke(null, name) as String
    }.getOrNull()?.takeIf { it.isNotBlank() }
}

/**
 * The head unit profile of this device, detected once per process. For code without injection
 * ([com.tpms.app.ui.settings.TeyesPermissionHelper]); injected code uses [HeadUnitSupport].
 */
object HeadUnitDetection {
    @Volatile
    private var cached: HeadUnitProfile? = null

    fun profile(context: Context): HeadUnitProfile =
        cached ?: HeadUnitDetector.detect(HeadUnitSignalReader.read(context.applicationContext)).also { cached = it }
}
