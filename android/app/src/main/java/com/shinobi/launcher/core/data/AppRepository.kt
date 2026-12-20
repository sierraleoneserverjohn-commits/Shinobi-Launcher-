package com.shinobi.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.shinobi.launcher.core.model.AppCategory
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
                        isSystemApp = isSystem,
                        category = classifyApp(appInfo, pkg, label)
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

    private fun classifyApp(
        appInfo: ApplicationInfo,
        packageName: String,
        label: String
    ): AppCategory {
        // Primary signal: official Android manifest category (API 26+).
        if (appInfo.category == ApplicationInfo.CATEGORY_GAME) {
            return AppCategory.GAMES
        }
        @Suppress("DEPRECATION")
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            return AppCategory.GAMES
        }
        if (appInfo.category == ApplicationInfo.CATEGORY_PRODUCTIVITY) {
            return AppCategory.TOOLS
        }

        val lowerPkg = packageName.lowercase()
        val lowerLabel = label.lowercase()
        val toolKeywords = listOf(
            "settings", "calculator", "calc", "clock", "alarm", "calendar",
            "files", "filemanager", "documentsui", "compass", "recorder",
            "soundrecorder", "notes", "keep", "flashlight", "torch",
            "devicemanager", "phonemanager", "cleaner", "weather", "tools",
            "translate", "scanner", "qr"
        )
        if (toolKeywords.any { lowerPkg.contains(it) || lowerLabel == it }) {
            return AppCategory.TOOLS
        }
        return AppCategory.APPS
    }

    private fun drawableToImageBitmap(drawable: Drawable, targetSizePx: Int): ImageBitmap? {
        return runCatching {
            val output = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)

            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val src = drawable.bitmap
                val srcW = src.width.coerceAtLeast(1)
                val srcH = src.height.coerceAtLeast(1)
                val scale = minOf(targetSizePx.toFloat() / srcW, targetSizePx.toFloat() / srcH)
                val drawW = (srcW * scale).toInt().coerceIn(1, targetSizePx)
                val drawH = (srcH * scale).toInt().coerceIn(1, targetSizePx)
                val left = (targetSizePx - drawW) / 2
                val top = (targetSizePx - drawH) / 2
                val dstRect = Rect(left, top, left + drawW, top + drawH)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(src, null, dstRect, paint)
            } else {
                val intrinsicW = drawable.intrinsicWidth
                val intrinsicH = drawable.intrinsicHeight
                val (drawW, drawH) = if (intrinsicW > 0 && intrinsicH > 0) {
                    val scale = minOf(
                        targetSizePx.toFloat() / intrinsicW,
                        targetSizePx.toFloat() / intrinsicH
                    )
                    (intrinsicW * scale).toInt().coerceIn(1, targetSizePx) to
                        (intrinsicH * scale).toInt().coerceIn(1, targetSizePx)
                } else {
                    targetSizePx to targetSizePx
                }
                val left = (targetSizePx - drawW) / 2
                val top = (targetSizePx - drawH) / 2
                drawable.setBounds(left, top, left + drawW, top + drawH)
                drawable.draw(canvas)
            }
            output.asImageBitmap()
        }.getOrNull()
    }
}
