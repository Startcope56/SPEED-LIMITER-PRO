package com.monolabs.speedlimiter

import kotlin.math.roundToInt

internal fun speedLimitKbps(value: String, unit: String): Int? {
    val amount = value.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
    val kbps = if (unit == "Mb/s") amount * 1_000.0 else amount
    if (kbps > Int.MAX_VALUE) return null
    return kbps.roundToInt().coerceAtLeast(1)
}
