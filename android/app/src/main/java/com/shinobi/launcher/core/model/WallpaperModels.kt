package com.shinobi.launcher.core.model

/**
 * Type of wallpaper entry in the central Wallpaper Center registry.
 */
enum class WallpaperType(val label: String) {
    STATIC("Static"),
    LIVE("Live")
}

/**
 * Orientation/aspect profile of the verified source artwork.
 */
enum class WallpaperAspect(val label: String) {
    PORTRAIT("Portrait"),
    WIDESCREEN("Widescreen")
}

/**
 * Honest implementation status so in-app animated launcher backdrops are never
 * mislabeled as installable Android system WallpaperService live wallpapers.
 */
enum class WallpaperImplementationStatus(val label: String) {
    BUNDLED_STATIC("Static Wallpaper"),
    IN_APP_ANIMATED_BACKDROP("In-App Animated Backdrop"),
    SYSTEM_LIVE_WALLPAPER("System Live Wallpaper")
}

/**
 * Supported Android application targets for static wallpapers.
 */
enum class WallpaperTarget(val label: String, val description: String) {
    HOME("Home Screen", "Apply to your launcher home screen"),
    LOCK("Lock Screen", "Apply to your device lock screen"),
    BOTH("Both Screens", "Apply to Home and Lock screens together")
}

/**
 * Browsing filter categories shown in the Wallpaper Center.
 */
enum class WallpaperCategory(val id: String, val label: String) {
    ALL("all", "All Wallpapers"),
    STATIC("static", "Static"),
    LIVE("live", "Live"),
    FEATURED("featured", "Featured"),
    RECENTLY_ADDED("recent_added", "Recently Added"),
    FAVOURITES("favourites", "Favourites"),
    RECENTLY_VIEWED("recent_viewed", "Recently Viewed"),
    NARUTO("naruto", "Naruto"),
    ITACHI("itachi", "Itachi"),
    MINATO("minato", "Minato"),
    SASUKE("sasuke", "Sasuke"),
    JIRAIYA("jiraiya", "Jiraiya"),
    KAKASHI("kakashi", "Kakashi")
}

/**
 * Central metadata record for a verified wallpaper asset in Shinobi Launcher.
 * Only genuine wallpapers and real system live wallpaper services are registered here;
 * decorative VFX overlays, transparent cutouts, and icon emblems are excluded.
 */
data class WallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val characterKey: String,
    val characterName: String,
    val transformation: String = "",
    val collectionId: String,
    val themeId: String,
    val type: WallpaperType,
    val aspect: WallpaperAspect,
    val assetPath: String,
    val previewAssetPath: String,
    val dimensionsLabel: String,
    val implementationStatus: WallpaperImplementationStatus,
    val supportedTargets: Set<WallpaperTarget>,
    val isFeatured: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val liveServiceClassName: String? = null,
    val motionSummary: String? = null,
    val accentHex: Long = 0xFFE85A24
) {
    val isSystemLiveWallpaper: Boolean
        get() = implementationStatus == WallpaperImplementationStatus.SYSTEM_LIVE_WALLPAPER &&
            !liveServiceClassName.isNullOrBlank()

    val canApplyStaticImage: Boolean
        get() = supportedTargets.isNotEmpty()
}

/**
 * Result of attempting to apply a wallpaper via Android WallpaperManager.
 * Never reports success before the platform operation actually completes.
 */
sealed class WallpaperApplyResult {
    data class Success(
        val wallpaperId: String,
        val wallpaperTitle: String,
        val target: WallpaperTarget,
        val message: String
    ) : WallpaperApplyResult()

    data class Failure(
        val wallpaperId: String,
        val target: WallpaperTarget,
        val message: String
    ) : WallpaperApplyResult()
}
