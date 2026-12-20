package com.shinobi.launcher.core.model

/**
 * A user-pinned installed-app shortcut placed on a specific home screen page.
 * Pure Kotlin model (zero Android imports) so persistence and layout rules are JVM-testable.
 */
data class HomePageShortcut(
    val packageName: String,
    val activityName: String,
    val label: String
) {
    val uniqueKey: String
        get() = "$packageName/$activityName"
}

/**
 * Represents one swipeable page on the native Shinobi Launcher Home Screen.
 */
data class HomePageData(
    val id: String,
    val title: String,
    val shortcuts: List<HomePageShortcut> = emptyList()
)

/**
 * Selectable horizontal swipe animation for multi-page home screen transitions.
 */
enum class PageTransitionStyle(
    val displayName: String,
    val description: String
) {
    SMOOTH_SLIDE("Smooth Slide", "Natural horizontal glide across home pages"),
    DEPTH_FADE("Depth Fade", "Subtle scale and fade as pages transition"),
    PARALLAX_DRIFT("Parallax Drift", "Gentle layered drift matching Sage Mode motion"),
    SNAP_CLEAN("Clean Snap", "Instant low-motion transition for battery savings")
}

/**
 * Result wrapper returned by pure layout operations in HomeLayoutLogic.
 */
data class HomeLayoutMutationResult(
    val pages: List<HomePageData>,
    val defaultPageIndex: Int,
    val changed: Boolean,
    val message: String
)
