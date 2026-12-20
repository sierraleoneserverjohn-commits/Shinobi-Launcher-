package com.shinobi.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.ResolvedShortcut

/**
 * Resolves the 7 core home-screen shortcuts to real installed Android apps
 * using standard implicit intents plus queryIntentActivities fallback for OEM skins
 * such as TECNO HiOS where no default handler may be pre-assigned.
 *
 * For [HomeShortcutType.MUSIC], respects the user's selected Default Music App package
 * when still installed and enabled, and falls back gracefully otherwise.
 */
class ShortcutResolver(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun resolveAllShortcuts(preferredMusicPackage: String? = null): List<ResolvedShortcut> =
        HomeShortcutType.entries.map { resolveShortcut(it, preferredMusicPackage) }

    fun resolveShortcut(
        type: HomeShortcutType,
        preferredMusicPackage: String? = null
    ): ResolvedShortcut {
        if (type == HomeShortcutType.MUSIC && !preferredMusicPackage.isNullOrBlank()) {
            resolveExplicitMusicApp(preferredMusicPackage)?.let { return it }
        }

        val candidateIntents = when (type) {
            HomeShortcutType.PHONE -> listOf(
                Intent(Intent.ACTION_DIAL)
            )
            HomeShortcutType.MESSAGES -> listOf(
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)
            )
            HomeShortcutType.CAMERA -> listOf(
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            )
            HomeShortcutType.GALLERY -> listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY),
                Intent(Intent.ACTION_VIEW).setType("image/*")
            )
            HomeShortcutType.MUSIC -> listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC),
                @Suppress("DEPRECATION")
                Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER),
                Intent(Intent.ACTION_VIEW).setType("audio/*")
            )
            HomeShortcutType.BROWSER -> listOf(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")),
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER)
            )
            HomeShortcutType.SETTINGS -> listOf(
                Intent(Settings.ACTION_SETTINGS)
            )
        }

        for (intent in candidateIntents) {
            val defaultResolved = resolveActivityCompat(intent)
            if (defaultResolved?.activityInfo != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return ResolvedShortcut(
                    type = type,
                    label = type.defaultLabel,
                    launchIntent = intent,
                    resolvedPackageName = defaultResolved.activityInfo.packageName,
                    isAvailable = true
                )
            }

            // Fallback when OEM ROM has multiple candidates with no default assigned.
            val candidates = queryActivitiesCompat(intent)
            val firstValid = candidates.firstOrNull { it.activityInfo != null }
            if (firstValid != null) {
                val explicit = Intent(intent).apply {
                    component = ComponentName(
                        firstValid.activityInfo.packageName,
                        firstValid.activityInfo.name
                    )
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                return ResolvedShortcut(
                    type = type,
                    label = type.defaultLabel,
                    launchIntent = explicit,
                    resolvedPackageName = firstValid.activityInfo.packageName,
                    isAvailable = true
                )
            }
        }

        // Extra capability fallback for OEM audio apps declaring android:appCategory="audio"
        if (type == HomeShortcutType.MUSIC) {
            resolveAudioCategoryFallback()?.let { return it }
        }

        return ResolvedShortcut(
            type = type,
            label = type.defaultLabel,
            launchIntent = null,
            resolvedPackageName = null,
            isAvailable = false
        )
    }

    private fun resolveExplicitMusicApp(packageName: String): ResolvedShortcut? {
        val cleanPkg = packageName.trim()
        if (cleanPkg.isEmpty()) return null
        val appInfo = getApplicationInfoCompat(cleanPkg) ?: return null
        val enabledState = runCatching {
            packageManager.getApplicationEnabledSetting(cleanPkg)
        }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val isDisabled = !appInfo.enabled ||
            enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
            enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
            enabledState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
        val isSuspended = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            (appInfo.flags and ApplicationInfo.FLAG_SUSPENDED) != 0
        if (isDisabled || isSuspended) return null

        val launchIntent = packageManager.getLaunchIntentForPackage(cleanPkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        } ?: return null

        val label = runCatching {
            packageManager.getApplicationLabel(appInfo).toString().trim()
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: HomeShortcutType.MUSIC.defaultLabel

        return ResolvedShortcut(
            type = HomeShortcutType.MUSIC,
            label = label,
            launchIntent = launchIntent,
            resolvedPackageName = cleanPkg,
            isAvailable = true
        )
    }

    private fun resolveAudioCategoryFallback(): ResolvedShortcut? {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = queryActivitiesCompat(launcherIntent, flags = 0L)
        val match = resolved.firstOrNull { info ->
            val appInfo = info.activityInfo?.applicationInfo ?: return@firstOrNull false
            appInfo.enabled && appInfo.category == ApplicationInfo.CATEGORY_AUDIO
        } ?: return null
        val activityInfo = match.activityInfo ?: return null
        val launchIntent = packageManager.getLaunchIntentForPackage(activityInfo.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        } ?: Intent(launcherIntent).apply {
            component = ComponentName(activityInfo.packageName, activityInfo.name)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return ResolvedShortcut(
            type = HomeShortcutType.MUSIC,
            label = HomeShortcutType.MUSIC.defaultLabel,
            launchIntent = launchIntent,
            resolvedPackageName = activityInfo.packageName,
            isAvailable = true
        )
    }

    private fun getApplicationInfoCompat(packageName: String): ApplicationInfo? =
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(
                    packageName,
                    PackageManager.ApplicationInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(packageName, 0)
            }
        }.getOrNull()

    private fun resolveActivityCompat(intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }

    private fun queryActivitiesCompat(
        intent: Intent,
        flags: Long = PackageManager.MATCH_DEFAULT_ONLY.toLong()
    ) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(flags)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, flags.toInt())
        }

    fun launch(shortcut: ResolvedShortcut): Boolean {
        val intent = shortcut.launchIntent ?: return false
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
