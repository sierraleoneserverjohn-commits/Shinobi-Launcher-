package com.shinobi.launcher.core.model

/**
 * Snapshot of real device status displayed in the top bar widget row.
 * Weather stays intentionally honest ("Tap to connect" / unconfigured) in V1
 * until a user configures a real weather provider — no fabricated temperature data.
 */
data class DeviceStatus(
    val batteryPercent: Int = -1,
    val isCharging: Boolean = false,
    val weatherStatusText: String = "Weather unlinked",
    val weatherIsLive: Boolean = false
)
