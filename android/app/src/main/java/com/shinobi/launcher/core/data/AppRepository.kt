package com.shinobi.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.shinobi.launcher.core.domain.LaunchableActivityCandidate
import com.shinobi.launcher.core.domain.MusicAppCandidate
import com.shinobi.launcher.core.domain.ShinobiDomainLogic
import com.shinobi.launcher.core.model.AppCategory
import com.shinobi.launcher.core.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers normally enabled, launchable applications installed on the Android device
 * using standard PackageManager queries, excluding disabled/frozen/suspended apps and
 * deduplicating packages with multiple launcher activity aliases. Never fabricates fake
 * entries or re-adds QUERY_ALL_PACKAGES.
 *
 * For modern Android Adaptive Icons (API 26+), extracts the real foreground glyph
 * layer directly so logos like YouTube, WhatsApp, Instagram, TikTok, Chrome, and
 * Play Store float cleanly inside the Sage Mode obsidian surface without harsh
 * white OEM background squares — while preserving 100% of each app's recognizable
 * identity and aspect ratio.
 */
class AppRepository(private val context: Context) {

    private data class CachedAppIcon(
        val bitmap: ImageBitmap,
        val isIsolatedGlyph: Boolean
    )

    private val packageManager: PackageManager = context.packageManager

    // Cache decoded app icons (conservative LRU cap suited for TECNO Spark 20).
    private val iconCache = object : LruCache<String, CachedAppIcon>(120) {}

    suspend fun loadInstalledApps(includeSystemApps: Boolean = true): List<AppEntry> =
        withContext(Dispatchers.IO) {
            val musicCapabilitySignals = queryMusicCapabilityPackages()
            val resolveInfos = queryLauncherActivities()

            val selfPackage = context.packageName
            val primaryLaunchActivities = mutableMapOf<String, String?>()

            data class ResolvedCandidate(
                val candidate: LaunchableActivityCandidate,
                val resolveInfo: ResolveInfo,
                val isSelfHub: Boolean,
                val isSystemApp: Boolean,
                val appInfo: ApplicationInfo
            )

            val rawCandidates = resolveInfos.mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName ?: return@mapNotNull null
                val activity = activityInfo.name ?: return@mapNotNull null
                val isSelfHub = pkg == selfPackage
                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (!isSelfHub && !includeSystemApps && isSystem) return@mapNotNull null

                val appEnabledSetting = runCatching {
                    packageManager.getApplicationEnabledSetting(pkg)
                }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)

                val componentEnabledSetting = runCatching {
                    packageManager.getComponentEnabledSetting(ComponentName(pkg, activity))
                }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)

                val appDisabled = !appInfo.enabled ||
                    appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                    appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                    appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED

                val componentDisabled =
                    componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                        componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                        componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED ||
                        (componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && !activityInfo.enabled)

                val isSuspended = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                    (appInfo.flags and ApplicationInfo.FLAG_SUSPENDED) != 0

                val primaryActivity = primaryLaunchActivities.getOrPut(pkg) {
                    runCatching {
                        packageManager.getLaunchIntentForPackage(pkg)?.component?.className
                    }.getOrNull()
                }

                ResolvedCandidate(
                    candidate = LaunchableActivityCandidate(
                        packageName = pkg,
                        activityName = activity,
                        isSelfHub = isSelfHub,
                        isAppEnabled = !appDisabled,
                        isActivityEnabled = !componentDisabled,
                        isSuspended = isSuspended,
                        isPrimaryLaunchActivity = primaryActivity == activity,
                        isExplicitlyEnabledComponent = componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        isActivityAlias = activityInfo.targetActivity != null,
                        isDefaultMatch = info.isDefault,
                        priority = info.priority
                    ),
                    resolveInfo = info,
                    isSelfHub = isSelfHub,
                    isSystemApp = isSystem,
                    appInfo = appInfo
                )
            }

            val selectedKeys = ShinobiDomainLogic
                .selectLaunchableCandidates(rawCandidates.map { it.candidate })
                .map { "${it.packageName}/${it.activityName}" }
                .toHashSet()

            rawCandidates
                .asSequence()
                .filter { "${it.candidate.packageName}/${it.candidate.activityName}" in selectedKeys }
                .distinctBy { it.candidate.packageName }
                .map { resolved ->
                    val pkg = resolved.candidate.packageName
                    val activity = resolved.candidate.activityName
                    val label = if (resolved.isSelfHub) {
                        "Shinobi Hub"
                    } else {
                        resolved.resolveInfo.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                            .ifEmpty { pkg }
                    }

                    val cacheKey = "$pkg/$activity"
                    val cachedIcon = iconCache.get(cacheKey) ?: run {
                        val drawable = runCatching { resolved.resolveInfo.loadIcon(packageManager) }.getOrNull()
                        val processed = drawable?.let { extractSageModeIcon(it, targetSizePx = 144) }
                        if (processed != null) iconCache.put(cacheKey, processed)
                        processed
                    }

                    val isMusicPlayer = resolved.appInfo.category == ApplicationInfo.CATEGORY_AUDIO ||
                        pkg in musicCapabilitySignals.musicCategoryPackages ||
                        pkg in musicCapabilitySignals.musicPlayerActionPackages

                    AppEntry(
                        packageName = pkg,
                        activityName = activity,
                        label = label,
                        icon = cachedIcon?.bitmap,
                        isSystemApp = resolved.isSystemApp,
                        category = classifyApp(resolved.appInfo, pkg, label),
                        iconIsIsolatedGlyph = cachedIcon?.isIsolatedGlyph ?: false,
                        isFrozen = false,
                        isMusicPlayer = isMusicPlayer
                    )
                }
                .sortedBy { it.label.lowercase() }
                .toList()
        }

    /**
     * Dynamically discovers enabled launchable applications that can function as music players
     * (including preinstalled system music players even if system apps are hidden from Drawer).
     */
    suspend fun loadMusicPlayerApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val signals = queryMusicCapabilityPackages()
        val resolveInfos = queryLauncherActivities()
        val selfPackage = context.packageName
        val primaryLaunchActivities = mutableMapOf<String, String?>()

        data class RawMusicEntry(
            val candidate: MusicAppCandidate,
            val resolveInfo: ResolveInfo,
            val isSystemApp: Boolean,
            val appInfo: ApplicationInfo
        )

        val rawCandidates = resolveInfos.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName ?: return@mapNotNull null
            val activity = activityInfo.name ?: return@mapNotNull null
            val isSelfHub = pkg == selfPackage
            val appInfo = activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

            val appEnabledSetting = runCatching {
                packageManager.getApplicationEnabledSetting(pkg)
            }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            val componentEnabledSetting = runCatching {
                packageManager.getComponentEnabledSetting(ComponentName(pkg, activity))
            }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)

            val appDisabled = !appInfo.enabled ||
                appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                appEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED

            val componentDisabled =
                componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                    componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
                    componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED ||
                    (componentEnabledSetting == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && !activityInfo.enabled)

            val isSuspended = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                (appInfo.flags and ApplicationInfo.FLAG_SUSPENDED) != 0

            val primaryActivity = primaryLaunchActivities.getOrPut(pkg) {
                runCatching {
                    packageManager.getLaunchIntentForPackage(pkg)?.component?.className
                }.getOrNull()
            }
            if (primaryActivity != null && primaryActivity != activity) {
                return@mapNotNull null
            }

            val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            RawMusicEntry(
                candidate = MusicAppCandidate(
                    packageName = pkg,
                    activityName = activity,
                    label = label,
                    isSelfHub = isSelfHub,
                    isAppEnabled = !appDisabled,
                    isActivityEnabled = !componentDisabled,
                    isSuspended = isSuspended,
                    hasMusicCategoryIntent = pkg in signals.musicCategoryPackages,
                    hasMusicPlayerAction = pkg in signals.musicPlayerActionPackages,
                    hasAudioAppCategory = appInfo.category == ApplicationInfo.CATEGORY_AUDIO,
                    handlesAudioView = pkg in signals.audioViewPackages
                ),
                resolveInfo = info,
                isSystemApp = isSystem,
                appInfo = appInfo
            )
        }

        val selectedPackages = ShinobiDomainLogic
            .selectMusicPlayerCandidates(rawCandidates.map { it.candidate })
            .associateBy { it.packageName }

        rawCandidates
            .asSequence()
            .filter { it.candidate.packageName in selectedPackages }
            .distinctBy { it.candidate.packageName }
            .map { raw ->
                val pkg = raw.candidate.packageName
                val activity = raw.candidate.activityName
                val cacheKey = "$pkg/$activity"
                val cachedIcon = iconCache.get(cacheKey) ?: run {
                    val drawable = runCatching { raw.resolveInfo.loadIcon(packageManager) }.getOrNull()
                    val processed = drawable?.let { extractSageModeIcon(it, targetSizePx = 144) }
                    if (processed != null) iconCache.put(cacheKey, processed)
                    processed
                }
                AppEntry(
                    packageName = pkg,
                    activityName = activity,
                    label = raw.candidate.label,
                    icon = cachedIcon?.bitmap,
                    isSystemApp = raw.isSystemApp,
                    category = classifyApp(raw.appInfo, pkg, raw.candidate.label),
                    iconIsIsolatedGlyph = cachedIcon?.isIsolatedGlyph ?: false,
                    isFrozen = false,
                    isMusicPlayer = true
                )
            }
            .sortedWith(
                compareByDescending<AppEntry> {
                    selectedPackages[it.packageName]?.isDedicatedMusicSignal == true
                }.thenBy { it.label.lowercase() }
            )
            .toList()
    }

    private data class MusicCapabilitySignals(
        val musicCategoryPackages: Set<String>,
        val musicPlayerActionPackages: Set<String>,
        val audioViewPackages: Set<String>
    )

    private fun queryLauncherActivities(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return queryIntentActivitiesCompat(intent)
    }

    private fun queryMusicCapabilityPackages(): MusicCapabilitySignals {
        val musicCatIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
        }
        @Suppress("DEPRECATION")
        val musicActionIntent = Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER)
        val audioViewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse("content://shinobi/sample.mp3"), "audio/*")
        }
        val audioViewTypeOnlyIntent = Intent(Intent.ACTION_VIEW).setType("audio/*")

        fun extractPackages(intent: Intent): Set<String> =
            queryIntentActivitiesCompat(intent)
                .mapNotNull { it.activityInfo?.packageName }
                .toSet()

        return MusicCapabilitySignals(
            musicCategoryPackages = extractPackages(musicCatIntent),
            musicPlayerActionPackages = extractPackages(musicActionIntent),
            audioViewPackages = extractPackages(audioViewIntent) + extractPackages(audioViewTypeOnlyIntent)
        )
    }

    private fun queryIntentActivitiesCompat(intent: Intent): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

    fun launchApp(entry: AppEntry): Boolean {
        if (entry.isFrozen) {
            // Do not blindly launch disabled/frozen/suspended packages.
            return false
        }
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

    /**
     * Opens Android's standard App Info screen so the user can inspect or manually
     * re-enable a frozen/disabled application without relying on privileged APIs.
     */
    fun openAppInfo(packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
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

    /**
     * Extracts the real application glyph whenever an AdaptiveIconDrawable provides a
     * genuinely transparent foreground layer, tightly trimming excess transparent margins
     * while strictly preserving original aspect ratio and recognizable brand colors.
     *
     * Purely dark monochrome foreground glyphs are gently illuminated to warm ivory so
     * they remain legible on obsidian Sage Mode surfaces.
     */
    private fun extractSageModeIcon(drawable: Drawable, targetSizePx: Int): CachedAppIcon? {
        return runCatching {
            if (drawable is AdaptiveIconDrawable) {
                val fg = drawable.foreground
                if (fg != null) {
                    val rawFg = renderDrawableFitCenter(fg, targetSizePx)
                    if (hasTransparentOuterRim(rawFg)) {
                        val trimmed = trimTransparentMarginSquare(rawFg, targetSizePx, marginFraction = 0.04f)
                        val lifted = liftNearBlackMonochromeGlyph(trimmed)
                        return@runCatching CachedAppIcon(lifted.asImageBitmap(), isIsolatedGlyph = true)
                    }
                    rawFg.recycle()
                }
            }

            // Legacy non-adaptive icons or opaque foregrounds: preserve full identity fit-centered.
            val fullBmp = renderDrawableFitCenter(drawable, targetSizePx)
            CachedAppIcon(fullBmp.asImageBitmap(), isIsolatedGlyph = false)
        }.getOrNull()
    }

    private fun renderDrawableFitCenter(drawable: Drawable, targetSizePx: Int): Bitmap {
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
        return output
    }

    private fun hasTransparentOuterRim(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        if (w < 8 || h < 8) return false

        val sampleStep = (w / 12).coerceAtLeast(1)
        var totalSamples = 0
        var transparentSamples = 0
        var opaqueInnerSamples = 0

        // Check outer 10% border ring for genuine transparency.
        val rim = (w * 0.10f).toInt().coerceAtLeast(2)
        var x = 0
        while (x < w) {
            val topAlpha = Color.alpha(bitmap.getPixel(x, rim / 2))
            val bottomAlpha = Color.alpha(bitmap.getPixel(x, h - 1 - rim / 2))
            if (topAlpha < 40) transparentSamples++
            if (bottomAlpha < 40) transparentSamples++
            totalSamples += 2
            x += sampleStep
        }
        var y = 0
        while (y < h) {
            val leftAlpha = Color.alpha(bitmap.getPixel(rim / 2, y))
            val rightAlpha = Color.alpha(bitmap.getPixel(w - 1 - rim / 2, y))
            if (leftAlpha < 40) transparentSamples++
            if (rightAlpha < 40) transparentSamples++
            totalSamples += 2
            y += sampleStep
        }

        // Confirm the icon actually contains visible foreground pixels near the center.
        val cStartX = (w * 0.25f).toInt()
        val cEndX = (w * 0.75f).toInt()
        val cStartY = (h * 0.25f).toInt()
        val cEndY = (h * 0.75f).toInt()
        y = cStartY
        while (y < cEndY) {
            x = cStartX
            while (x < cEndX) {
                if (Color.alpha(bitmap.getPixel(x, y)) > 120) opaqueInnerSamples++
                x += sampleStep
            }
            y += sampleStep
        }

        val rimTransparentRatio = transparentSamples.toFloat() / totalSamples.coerceAtLeast(1)
        return rimTransparentRatio >= 0.72f && opaqueInnerSamples >= 3
    }

    private fun trimTransparentMarginSquare(
        source: Bitmap,
        targetSizePx: Int,
        marginFraction: Float
    ): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                if (Color.alpha(pixels[rowOffset + x]) > 24) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX <= minX || maxY <= minY) return source

        val contentW = maxX - minX + 1
        val contentH = maxY - minY + 1
        val longestSide = maxOf(contentW, contentH)
        val innerTarget = (targetSizePx * (1f - marginFraction * 2f)).toInt().coerceAtLeast(1)
        val scale = innerTarget.toFloat() / longestSide
        val drawW = (contentW * scale).toInt().coerceIn(1, targetSizePx)
        val drawH = (contentH * scale).toInt().coerceIn(1, targetSizePx)
        val left = (targetSizePx - drawW) / 2
        val top = (targetSizePx - drawH) / 2

        val result = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val srcRect = Rect(minX, minY, maxX + 1, maxY + 1)
        val dstRect = Rect(left, top, left + drawW, top + drawH)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, srcRect, dstRect, paint)
        source.recycle()
        return result
    }

    /**
     * Lifts purely dark, low-saturation monochrome glyphs (e.g., flat black line icons)
     * to warm Sage Mode ivory so they stay crisp over obsidian backgrounds.
     * Colored brand glyphs (YouTube, Chrome, Play Store, WhatsApp, Instagram, TikTok)
     * are left completely untouched so their authentic identity never shifts.
     */
    private fun liftNearBlackMonochromeGlyph(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val step = (w / 18).coerceAtLeast(1)
        val hsv = FloatArray(3)
        var count = 0
        var lumSum = 0f
        var satSum = 0f

        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val px = source.getPixel(x, y)
                if (Color.alpha(px) > 150) {
                    Color.colorToHSV(px, hsv)
                    lumSum += hsv[2]
                    satSum += hsv[1]
                    count++
                }
                x += step
            }
            y += step
        }

        if (count < 5) return source
        val avgLum = lumSum / count
        val avgSat = satSum / count
        if (avgLum >= 0.25f || avgSat >= 0.14f) return source

        val lifted = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(lifted)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(Color.parseColor("#F5EFE3"), PorterDuff.Mode.SRC_IN)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        source.recycle()
        return lifted
    }
}
