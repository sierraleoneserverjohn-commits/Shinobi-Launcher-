package com.shinobi.launcher.core.model

import android.content.Intent

/**
 * Core home-screen shortcuts resolved dynamically to the user's real installed apps.
 * Each slot maps to its own distinct artwork/emblem slot defined by the active ShinobiThemePack.
 */
enum class HomeShortcutType(
    val defaultLabel: String,
    val slotKey: String,
    val artworkAssetKey: String,
    val isDockDefault: Boolean
) {
    PHONE("Phone", "shortcut_phone", "shortcut_art_phone", true),
    MESSAGES("Messages", "shortcut_messages", "shortcut_art_messages", true),
    CAMERA("Camera", "shortcut_camera", "shortcut_art_camera", true),
    GALLERY("Gallery", "shortcut_gallery", "shortcut_art_gallery", false),
    MUSIC("Music", "shortcut_music", "shortcut_art_music", false),
    BROWSER("Browser", "shortcut_browser", "shortcut_art_browser", true),
    SETTINGS("Settings", "shortcut_settings", "shortcut_art_settings", false)
}

data class ResolvedShortcut(
    val type: HomeShortcutType,
    val label: String,
    val launchIntent: Intent?,
    val resolvedPackageName: String?,
    val isAvailable: Boolean
)
