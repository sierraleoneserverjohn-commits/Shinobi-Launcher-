package com.shinobi.launcher.core.system

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.shinobi.launcher.core.model.WallpaperItem

/**
 * Launches the native Android system Live Wallpaper preview / chooser for a real
 * registered [android.service.wallpaper.WallpaperService].
 *
 * Uses [WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER] directly for the selected component
 * and falls back cleanly to [WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER] on OEM builds
 * that restrict direct live wallpaper preview intents.
 */
object LiveWallpaperLauncher {

    sealed class LaunchResult {
        data class Opened(val message: String) : LaunchResult()
        data class Unavailable(val message: String) : LaunchResult()
    }

    fun isDeviceSupported(context: Context): Boolean {
        val pm = context.packageManager ?: return false
        return pm.hasSystemFeature(PackageManager.FEATURE_LIVE_WALLPAPER)
    }

    fun openLiveWallpaperPreview(context: Context, item: WallpaperItem): LaunchResult {
        val serviceClass = item.liveServiceClassName
        if (!item.isSystemLiveWallpaper || serviceClass.isNullOrBlank()) {
            return LaunchResult.Unavailable(
                "\"${item.title}\" does not have a registered Android WallpaperService."
            )
        }
        if (!isDeviceSupported(context)) {
            return LaunchResult.Unavailable(
                "This device does not support Android live wallpapers. You can still set its base image as a static wallpaper."
            )
        }

        val component = ComponentName(context.packageName, serviceClass)
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(directIntent)
            return LaunchResult.Opened("Opened Android Live Wallpaper preview for \"${item.title}\".")
        } catch (_: ActivityNotFoundException) {
            // Fall through to generic chooser.
        } catch (_: SecurityException) {
            // Fall through to generic chooser.
        } catch (_: Exception) {
            // Fall through to generic chooser.
        }

        val chooserIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chooserIntent)
            LaunchResult.Opened("Opened Android Live Wallpaper chooser. Select \"${item.title}\".")
        } catch (_: Exception) {
            LaunchResult.Unavailable(
                "Could not open Android's live wallpaper chooser on this device. You can set the base image instead."
            )
        }
    }
}
