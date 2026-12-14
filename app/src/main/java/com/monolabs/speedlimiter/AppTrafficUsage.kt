package com.monolabs.speedlimiter

import com.alphynia.pakomo.forwarding.FlowUsageTotal

internal data class AppTrafficUsage(
    val packageName: String,
    val appLabel: String,
    val downloadBytes: Long,
    val uploadBytes: Long,
) {
    val totalBytes: Long
        get() = downloadBytes + uploadBytes
}

internal fun summarizeAppTraffic(
    totals: List<FlowUsageTotal>,
    labelsByPackage: Map<String, String>,
): List<AppTrafficUsage> =
    totals.asSequence()
        .filter { it.packageName.isNotBlank() }
        .map { total ->
            AppTrafficUsage(
                packageName = total.packageName,
                appLabel = labelsByPackage[total.packageName] ?: total.packageName,
                downloadBytes = total.downloadBytes.coerceAtLeast(0L),
                uploadBytes = total.uploadBytes.coerceAtLeast(0L),
            )
        }
        .filter { it.totalBytes > 0L }
        .sortedByDescending(AppTrafficUsage::totalBytes)
        .toList()
