package com.tpms.app.ui.widget

/** One row: the four pressures side by side (bottom bars, wide 1920×720 screens). */
class TpmsWidgetCompact : BaseTpmsWidget(WidgetLayoutKind.COMPACT)

/** A narrow column: the four wheels one under another (side panels of car launchers, portrait screens). */
class TpmsWidgetColumn : BaseTpmsWidget(WidgetLayoutKind.COLUMN)

/** A 1×1 tile: the worst wheel's state, and its pressure when it deviates. */
class TpmsWidgetStatus : BaseTpmsWidget(WidgetLayoutKind.STATUS)
