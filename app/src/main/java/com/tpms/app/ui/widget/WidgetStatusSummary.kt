package com.tpms.app.ui.widget

/**
 * What the 1×1 status tile shows: the [worst] wheel (alert over warning over normal; among equals
 * the first in slot order) and its [status]; [WidgetTireStatus.EMPTY] and no wheel without data.
 */
internal data class WidgetStatusSummary(
    val worst: WidgetTireSlot?,
    val status: WidgetTireStatus
) {
    companion object {
        fun of(tires: List<WidgetTireSlot>): WidgetStatusSummary {
            val worst = tires
                .filter { it.displayStatus != WidgetTireStatus.EMPTY }
                .maxByOrNull { rank(it.displayStatus) }
            return WidgetStatusSummary(worst, worst?.displayStatus ?: WidgetTireStatus.EMPTY)
        }

        private fun rank(status: WidgetTireStatus): Int = when (status) {
            WidgetTireStatus.ALERT -> 3
            WidgetTireStatus.WARNING -> 2
            WidgetTireStatus.OK -> 1
            WidgetTireStatus.EMPTY -> 0
        }
    }
}
