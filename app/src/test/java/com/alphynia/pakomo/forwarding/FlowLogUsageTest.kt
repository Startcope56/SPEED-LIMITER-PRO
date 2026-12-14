package com.alphynia.pakomo.forwarding

import org.junit.Assert.assertEquals
import org.junit.Test

class FlowLogUsageTest {
    @Test
    fun keepsSessionTotalsWhenOldFlowsRollOutOfTheDisplayRing() {
        FlowLog.clear()
        try {
            val first = FlowLog.open(
                protocol = "TCP",
                host = "example.com",
                port = 443,
                pkg = "com.example.app",
            )
            first.up.addAndGet(100L)
            first.down.addAndGet(200L)
            FlowLog.pulse()

            repeat(400) {
                FlowLog.open(
                    protocol = "TCP",
                    host = "other.example",
                    port = 443,
                    pkg = "com.example.app",
                )
            }

            val total = FlowLog.usage.value.single()
            assertEquals(100L, total.uploadBytes)
            assertEquals(200L, total.downloadBytes)
        } finally {
            FlowLog.clear()
        }
    }
}
