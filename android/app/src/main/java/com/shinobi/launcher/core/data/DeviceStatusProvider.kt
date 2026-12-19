package com.shinobi.launcher.core.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.shinobi.launcher.core.model.DeviceStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Observes real Android battery state with zero background polling.
 * Unregisters cleanly whenever the UI leaves composition/lifecycle.
 */
class DeviceStatusProvider(private val context: Context) {

    fun observeDeviceStatus(): Flow<DeviceStatus> = callbackFlow {
        val readBattery = { intent: Intent? ->
            if (intent == null) {
                DeviceStatus()
            } else {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                DeviceStatus(
                    batteryPercent = percent,
                    isCharging = charging,
                    weatherStatusText = "Weather unlinked",
                    weatherIsLive = false
                )
            }
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readBattery(intent))
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = context.registerReceiver(receiver, filter)
        trySend(readBattery(sticky))

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }.distinctUntilChanged()
}
