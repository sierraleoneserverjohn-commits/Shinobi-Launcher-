package com.shinobi.launcher.core.model

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Represents a real launchable Android application discovered via PackageManager.
 * No fake or placeholder applications are ever added to this model.
 */
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean = false
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}
