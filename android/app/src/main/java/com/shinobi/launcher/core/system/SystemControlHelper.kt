package com.shinobi.launcher.core.system

import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

/**
 * Snapshot of real Android device settings & hardware toggles displayed in the
 * in-launcher Sage Mode Quick Control Centre.
 *
 * All values come directly from Android system APIs — never fabricated.
 */
data class SystemControlSnapshot(
    val wifiConnected: Boolean = false,
    val mobileDataConnected: Boolean = false,
    val bluetoothEnabled: Boolean? = null,
    val airplaneModeOn: Boolean = false,
    val batterySaverOn: Boolean = false,
    val dndEnabled: Boolean = false,
    val hasDndPolicyAccess: Boolean = false,
    val autoRotateEnabled: Boolean = false,
    val hasTorchHardware: Boolean = false,
    val torchEnabled: Boolean = false,
    val canWriteSystemSettings: Boolean = false,
    val brightnessFraction: Float = 0.5f
)

/**
 * Honest bridge between the third-party Shinobi Launcher Quick Control Centre
 * and supported Android 8.0–15 (API 26–35) system APIs & Settings panels.
 *
 * Respects Android security boundaries: protected toggles (Wi-Fi, mobile data,
 * Bluetooth, airplane mode, battery saver) launch native Android panels/settings
 * instead of pretending to toggle them directly.
 */
object SystemControlHelper {

    fun readSnapshot(context: Context, currentTorchEnabled: Boolean = false): SystemControlSnapshot {
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val capabilities = connectivity?.activeNetwork?.let { network ->
            runCatching { connectivity.getNetworkCapabilities(network) }.getOrNull()
        }
        val wifiConnected = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobileConnected = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val bluetoothEnabled = runCatching {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            btManager?.adapter?.isEnabled
        }.getOrNull()

        val airplaneOn = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batterySaverOn = powerManager?.isPowerSaveMode == true

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val hasDndAccess = notificationManager?.isNotificationPolicyAccessGranted == true
        val dndEnabled = if (notificationManager != null) {
            notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            false
        }

        val autoRotate = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) != 0
        }.getOrDefault(false)

        val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        val canWrite = Settings.System.canWrite(context)
        val brightnessRaw = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128)

        return SystemControlSnapshot(
            wifiConnected = wifiConnected,
            mobileDataConnected = mobileConnected,
            bluetoothEnabled = bluetoothEnabled,
            airplaneModeOn = airplaneOn,
            batterySaverOn = batterySaverOn,
            dndEnabled = dndEnabled,
            hasDndPolicyAccess = hasDndAccess,
            autoRotateEnabled = autoRotate,
            hasTorchHardware = hasFlash,
            torchEnabled = currentTorchEnabled,
            canWriteSystemSettings = canWrite,
            brightnessFraction = (brightnessRaw / 255f).coerceIn(0f, 1f)
        )
    }

    fun findTorchCameraId(context: Context): String? {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
        return runCatching {
            manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun setTorchEnabled(context: Context, enabled: Boolean): Boolean {
        val cameraId = findTorchCameraId(context) ?: return false
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        return runCatching {
            manager.setTorchMode(cameraId, enabled)
            true
        }.getOrDefault(false)
    }

    fun setSystemBrightness(context: Context, fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val value = (fraction.coerceIn(0.02f, 1f) * 255f).toInt().coerceIn(5, 255)
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value
            )
            true
        }.getOrDefault(false)
    }

    fun toggleAutoRotate(context: Context, targetEnabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) {
            return startSafe(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (targetEnabled) 1 else 0
            )
            true
        }.getOrDefault(false)
    }

    fun toggleDoNotDisturb(context: Context, targetEnabled: Boolean): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        if (!manager.isNotificationPolicyAccessGranted) {
            return startSafe(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
        return runCatching {
            manager.setInterruptionFilter(
                if (targetEnabled) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
            true
        }.getOrDefault(false)
    }

    fun openWifiPanel(context: Context): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        return startSafe(context, intent) || startSafe(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openInternetPanel(context: Context): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        return startSafe(context, intent) || startSafe(context, Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))
    }

    fun openBluetoothSettings(context: Context): Boolean =
        startSafe(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

    fun openAirplaneSettings(context: Context): Boolean =
        startSafe(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))

    fun openBatterySaverSettings(context: Context): Boolean =
        startSafe(context, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))

    fun openNotificationSettings(context: Context): Boolean {
        val appIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        return startSafe(context, appIntent) ||
            startSafe(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openModifySettingsPermission(context: Context): Boolean {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
        return startSafe(context, intent) || startSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    private fun startSafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
