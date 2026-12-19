package com.shinobi.launcher.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.ResolvedShortcut

/**
 * Resolves the 7 core home-screen shortcuts to real installed Android apps
 * using standard implicit intents (works across TECNO HiOS, Samsung One UI, Pixel, etc.).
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
            val resolved = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            if (resolved?.activityInfo != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return ResolvedShortcut(
                    type = type,
                    label = type.defaultLabel,
                    launchIntent = intent,
                    resolvedPackageName = resolved.activityInfo.packageName,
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

    fun launch(shortcut: ResolvedShortcut): Boolean {
        val intent = shortcut.launchIntent ?: return false
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
