package com.shinobi.launcher.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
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
 */
class ShortcutResolver(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun resolveAllShortcuts(): List<ResolvedShortcut> =
        HomeShortcutType.entries.map { resolveShortcut(it) }

    fun resolveShortcut(type: HomeShortcutType): ResolvedShortcut {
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
                Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER)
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

        return ResolvedShortcut(
            type = type,
            label = type.defaultLabel,
            launchIntent = null,
            resolvedPackageName = null,
            isAvailable = false
        )
    }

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

    private fun queryActivitiesCompat(intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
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
