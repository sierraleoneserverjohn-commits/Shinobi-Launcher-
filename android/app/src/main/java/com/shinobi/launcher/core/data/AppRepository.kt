package com.shinobi.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.shinobi.launcher.core.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers real launchable applications installed on the Android device.
 * Uses an in-memory LRU icon cache sized conservatively for budget/mid-range phones
 * such as the TECNO Spark 20 (6.6" 720x1612 HD+).
 */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    // Cache decoded app icons (approx max 80 KB * 120 icons ~ 9.6 MB cap).
    private val iconCache = object : LruCache<String, ImageBitmap>(120) {}

    suspend fun loadInstalledApps(includeSystemApps: Boolean = true): List<AppEntry> =
        withContext(Dispatchers.IO) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }

            val selfPackage = context.packageName

            resolveInfos
                .asSequence()
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    val activity = info.activityInfo?.name ?: return@mapNotNull null
                    // Avoid listing ourselves inside our own app drawer.
                    if (pkg == selfPackage) return@mapNotNull null

                    val appInfo = info.activityInfo.applicationInfo
                    val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    if (!includeSystemApps && isSystem) return@mapNotNull null

                    val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                        .ifEmpty { pkg }

                    val cacheKey = "$pkg/$activity"
                    val cachedIcon = iconCache.get(cacheKey) ?: run {
                        val drawable = runCatching { info.loadIcon(packageManager) }.getOrNull()
                        val bmp = drawable?.let { drawableToImageBitmap(it, targetSizePx = 128) }
                        if (bmp != null) iconCache.put(cacheKey, bmp)
                        bmp
                    }

                    AppEntry(
                        packageName = pkg,
                        activityName = activity,
                        label = label,
                        icon = cachedIcon,
                        isSystemApp = isSystem
                    )
                }
                .distinctBy { it.uniqueKey }
                .sortedBy { it.label.lowercase() }
                .toList()
        }

    fun launchApp(entry: AppEntry): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(entry.packageName, entry.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            val fallback = packageManager.getLaunchIntentForPackage(entry.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(fallback) }.isSuccess
            } else {
                false
            }
        }
    }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    private fun drawableToImageBitmap(drawable: Drawable, targetSizePx: Int): ImageBitmap? {
        return runCatching {
            val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val src = drawable.bitmap
                if (src.width > targetSizePx || src.height > targetSizePx) {
                    Bitmap.createScaledBitmap(src, targetSizePx, targetSizePx, true)
                } else {
                    src
                }
            } else {
                val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
                val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp
            }
            bitmap.asImageBitmap()
        }.getOrNull()
    }
}
