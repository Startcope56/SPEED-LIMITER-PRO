package com.monolabs.speedlimiter

import com.alphynia.pakomo.forwarding.FlowUsageTotal
import org.junit.Assert.assertEquals
import org.junit.Test

class AppTrafficUsageTest {
    @Test
    fun aggregatesUploadAndDownloadByPackageAndSortsByTraffic() {
        val result = summarizeAppTraffic(
            totals = listOf(
                FlowUsageTotal("browser", uploadBytes = 30, downloadBytes = 130),
                FlowUsageTotal("social", uploadBytes = 5, downloadBytes = 10),
            ),
            labelsByPackage = mapOf("browser" to "Browser", "social" to "Social"),
        )

        assertEquals(listOf("browser", "social"), result.map(AppTrafficUsage::packageName))
        assertEquals(130L, result.first().downloadBytes)
        assertEquals(30L, result.first().uploadBytes)
        assertEquals("Browser", result.first().appLabel)
    }

    @Test
    fun excludesUnattributedAndEmptyFlows() {
        val result = summarizeAppTraffic(
            totals = listOf(
                FlowUsageTotal("", uploadBytes = 0, downloadBytes = 500),
                FlowUsageTotal("empty", uploadBytes = 0, downloadBytes = 0),
            ),
            labelsByPackage = emptyMap(),
        )

        assertEquals(emptyList<AppTrafficUsage>(), result)
    }
}
