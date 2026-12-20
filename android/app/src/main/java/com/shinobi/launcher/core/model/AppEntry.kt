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
 */
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.APPS
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}
