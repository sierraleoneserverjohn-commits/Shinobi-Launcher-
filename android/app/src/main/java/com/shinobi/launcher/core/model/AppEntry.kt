package com.shinobi.launcher.core.model

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Real application categories derived from Android ApplicationInfo metadata.
 */
enum class AppCategory(val displayName: String) {
    ALL("All"),
    APPS("Apps"),
    GAMES("Games"),
    TOOLS("Tools")
}

/**
 * Represents a real launchable Android application discovered via PackageManager.
 * No fake or placeholder applications are ever added to this model.
 *
 * @property iconIsIsolatedGlyph True when [icon] was extracted from an AdaptiveIconDrawable
 * foreground layer with genuine surrounding transparency, allowing it to float cleanly
 * inside the dimensional obsidian Sage Mode icon surface without its OEM white box.
 */
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.APPS,
    val iconIsIsolatedGlyph: Boolean = false,
    val isFrozen: Boolean = false,
    val isMusicPlayer: Boolean = false
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}
