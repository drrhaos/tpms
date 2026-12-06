package com.tpms.app.domain.model

/**
 * Where the floating mini panel sits on the screen (it must not cover the
 * widgets of a car launcher such as AGAMA). [TOP_CENTER] is where it always was.
 */
enum class OverlayPosition {
    TOP_CENTER, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

    companion object {
        val DEFAULT = TOP_CENTER

        fun fromName(name: String?): OverlayPosition = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
