package com.monolabs.speedlimiter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedLimitTest {
    @Test
    fun convertsMegabitsAndKilobitsToKilobitsPerSecond() {
        assertEquals(5_000, speedLimitKbps("5", "Mb/s"))
        assertEquals(4, speedLimitKbps("4", "Kb/s"))
        assertEquals(500, speedLimitKbps("0.5", "Mb/s"))
    }

    @Test
    fun rejectsInvalidOrUnrepresentableLimits() {
        assertNull(speedLimitKbps("0", "Mb/s"))
        assertNull(speedLimitKbps("NaN", "Kb/s"))
        assertNull(speedLimitKbps("2147484", "Mb/s"))
    }
}
