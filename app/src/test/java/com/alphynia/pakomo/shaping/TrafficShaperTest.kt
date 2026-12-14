package com.alphynia.pakomo.shaping

import com.alphynia.pakomo.core.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Test

class TrafficShaperTest {
    @Test
    fun selectedAppsGetIndependentDownloadAndUploadBuckets() {
        val shaper = TrafficShaper(
            NetworkRule(
                id = "test",
                name = "test",
                latencyMs = 0,
                jitterMs = 0,
                packetLossPercent = 0,
                downloadKbps = 8,
                uploadKbps = 8,
            ),
        )

        assertEquals(
            0L,
            shaper.decide(
                TrafficDirection.DOWNLOAD,
                1_000,
                isDatagram = false,
                bandwidthKey = "app.facebook",
                nowNanos = 0L,
            ).waitNanos,
        )
        assertEquals(
            0L,
            shaper.decide(
                TrafficDirection.DOWNLOAD,
                1_000,
                isDatagram = false,
                bandwidthKey = "app.browser",
                nowNanos = 0L,
            ).waitNanos,
        )
        assertEquals(
            1_000_000_000L,
            shaper.decide(
                TrafficDirection.DOWNLOAD,
                1_000,
                isDatagram = false,
                bandwidthKey = "app.facebook",
                nowNanos = 0L,
            ).waitNanos,
        )
        assertEquals(
            0L,
            shaper.decide(
                TrafficDirection.UPLOAD,
                1_000,
                isDatagram = false,
                bandwidthKey = "app.facebook",
                nowNanos = 0L,
            ).waitNanos,
        )
    }
}
