package com.tpms.app.startup

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The head unit this app runs on ([HeadUnitProfile]), detected once. */
@Singleton
class HeadUnitSupport @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val profile: HeadUnitProfile get() = HeadUnitDetection.profile(context)

    /** A Teyes: FrontApp for Teyes is how TPMS gets onto its launcher. */
    fun isTeyesHeadUnit(): Boolean = profile.isTeyes
}
