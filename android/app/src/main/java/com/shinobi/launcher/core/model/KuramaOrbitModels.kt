package com.shinobi.launcher.core.model

/**
 * Independent shortcut slot identifiers for the Kurama Edition Chakra Orbit layout.
 *
 * Completely separate from Sage Mode's 4 permanent cards ([HomeCardSlotId]) so
 * customizations on Kurama never overwrite Sage Mode and vice versa.
 */
enum class OrbitSlotId(
    val defaultTitle: String,
    val fallbackShortcutType: HomeShortcutType
) {
    ORBIT_1("Phone", HomeShortcutType.PHONE),
    ORBIT_2("Messages", HomeShortcutType.MESSAGES),
    ORBIT_3("Camera", HomeShortcutType.CAMERA),
    ORBIT_4("Gallery", HomeShortcutType.GALLERY),
    ORBIT_5("Music", HomeShortcutType.MUSIC),
    ORBIT_6("Browser", HomeShortcutType.BROWSER)
}

/**
 * Persistent assignment record for a single Chakra Orbit circular shortcut position.
 */
data class OrbitSlotConfig(
    val slotId: OrbitSlotId,
    val assignedPackageName: String? = null,
    val assignedActivityName: String? = null,
    val assignedLabel: String? = null
) {
    val isCustomAssigned: Boolean
        get() = !assignedPackageName.isNullOrBlank()

    val displayTitle: String
        get() = assignedLabel?.trim()?.takeIf { it.isNotEmpty() } ?: slotId.defaultTitle
}

/**
 * Independent per-theme preference snapshot persisted inside DataStore.
 * Switching between Sage Mode and Kurama Edition saves the outgoing theme's snapshot
 * and restores the incoming theme's snapshot without overwriting customizations.
 */
data class ThemePreferencesSnapshot(
    val customWallpaperUri: String? = null,
    val clockStyle: ClockStyle = ClockStyle.EDITORIAL_STACK,
    val use24HourClock: Boolean = false,
    val showDateWidget: Boolean = true,
    val showBatteryWidget: Boolean = true,
    val showMusicWidget: Boolean = true,
    val showGreeting: Boolean = true,
    val iconSizeScale: IconSizeScale = IconSizeScale.STANDARD,
    val dockStyle: DockStyle = DockStyle.GLASS_GOLD,
    val drawerColumns: Int = 4,
    val drawerAppearance: DrawerAppearance = DrawerAppearance.DARK_GLASS,
    val showDrawerLabels: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val performanceMode: PerformanceMode = PerformanceMode.STANDARD
)
