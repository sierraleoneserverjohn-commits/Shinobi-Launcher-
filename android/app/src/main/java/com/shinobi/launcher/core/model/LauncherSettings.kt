package com.shinobi.launcher.core.model

import com.shinobi.launcher.core.domain.HomeLayoutLogic

/**
 * User-configurable launcher and hub preferences persisted via Jetpack DataStore.
 */
data class LauncherSettings(
    val onboardingCompleted: Boolean = false,
    val activeThemeId: String = "naruto_sage_mode",
    val customWallpaperUri: String? = null,
    val clockStyle: ClockStyle = ClockStyle.EDITORIAL_STACK,
    val use24HourClock: Boolean = false,
    val showDateWidget: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showBatteryWidget: Boolean = true,
    val showMusicWidget: Boolean = true,
    val showGreeting: Boolean = true,
    val defaultMusicAppPackage: String? = null,
    val iconSizeScale: IconSizeScale = IconSizeScale.STANDARD,
    val gridSpacingScale: GridSpacingScale = GridSpacingScale.STANDARD,
    val dockStyle: DockStyle = DockStyle.GLASS_GOLD,
    val drawerColumns: Int = 4,
    val drawerAppearance: DrawerAppearance = DrawerAppearance.DARK_GLASS,
    val showDrawerLabels: Boolean = true,
    val showSystemAppsInDrawer: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val performanceMode: PerformanceMode = PerformanceMode.STANDARD,
    // Multi-page home screen layout state
    val homePages: List<HomePageData> = HomeLayoutLogic.defaultPages(),
    val defaultHomePageIndex: Int = 0,
    val homeGridColumns: Int = 4,
    val homeGridRows: Int = 4,
    val showPageIndicator: Boolean = true,
    val pageTransitionStyle: PageTransitionStyle = PageTransitionStyle.SMOOTH_SLIDE,
    val homeCardSlots: List<HomeCardSlotConfig> = HomeLayoutLogic.defaultCardSlots(),
    // Independent Kurama Edition Chakra Orbit shortcuts & per-theme saved snapshots
    val kuramaOrbitSlots: List<OrbitSlotConfig> = HomeLayoutLogic.defaultOrbitSlots(),
    val themeConfigSnapshots: Map<String, ThemePreferencesSnapshot> = emptyMap(),
    // Independent Itachi Uchiha Edition customization (never alters global/other-theme behavior)
    val itachiSharinganIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val itachiCrowsEnabled: Boolean = true,
    val itachiChakraEffectsEnabled: Boolean = true,
    val itachiSusanooEnabled: Boolean = true,
    val itachiHapticFeedbackEnabled: Boolean = true,
    val itachiSoundEffectsEnabled: Boolean = false,
    val itachiReducedMotion: Boolean = false,
    // Independent Minato Namikaze Edition customization (isolated from Sage Mode, Kurama, and Itachi)
    val minatoEffectIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val minatoTeleportEnabled: Boolean = true,
    val minatoRaijinSealsEnabled: Boolean = true,
    val minatoRasenganEnabled: Boolean = true,
    val minatoParticlesEnabled: Boolean = true,
    val minatoHapticFeedbackEnabled: Boolean = true,
    val minatoReducedMotion: Boolean = false,
    // Independent Sasuke Uchiha Edition customization (isolated from all other themes)
    val sasukeEffectIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val sasukeMangekyoEnabled: Boolean = true,
    val sasukeRinneganEnabled: Boolean = true,
    val sasukeSusanooEnabled: Boolean = true,
    val sasukeChidoriEnabled: Boolean = true,
    val sasukeParticlesEnabled: Boolean = true,
    val sasukeHapticFeedbackEnabled: Boolean = true,
    val sasukeReducedMotion: Boolean = false,
    // Independent Jiraiya Edition customization (isolated from all other themes)
    val jiraiyaEffectIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val jiraiyaSageModeEnabled: Boolean = true,
    val jiraiyaToadSagesEnabled: Boolean = true,
    val jiraiyaRasenganEnabled: Boolean = true,
    val jiraiyaSummoningEnabled: Boolean = true,
    val jiraiyaParticlesEnabled: Boolean = true,
    val jiraiyaHapticFeedbackEnabled: Boolean = true,
    val jiraiyaReducedMotion: Boolean = false,
    // Independent Kakashi Hatake Edition customization (isolated from all other themes)
    val kakashiEffectIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val kakashiSharinganEnabled: Boolean = true,
    val kakashiRaikiriEnabled: Boolean = true,
    val kakashiKamuiEnabled: Boolean = true,
    val kakashiSusanooEnabled: Boolean = true,
    val kakashiParticlesEnabled: Boolean = true,
    val kakashiHapticFeedbackEnabled: Boolean = true,
    val kakashiReducedMotion: Boolean = false,
    // Hub collection & preference state
    val savedThemeIds: Set<String> = emptySet(),
    val recentlyViewedThemeIds: List<String> = emptyList(),
    val favoriteWallpaperIds: Set<String> = emptySet(),
    val recentlyViewedWallpaperIds: List<String> = emptyList(),
    val wifiOnlyDownloads: Boolean = true,
    val autoCheckUpdates: Boolean = false,
    val notifyNewPacks: Boolean = true
)

enum class ClockStyle(val displayName: String, val description: String) {
    EDITORIAL_STACK("Stacked Sage", "Large centered hours above warm gold minutes"),
    CLASSIC_INLINE("Inline Digital", "Clean single-line clock with balanced spacing"),
    MINIMAL_COMPACT("Compact Bar", "Smaller clock giving maximum space to wallpaper")
}

enum class IconSizeScale(val displayName: String, val dpValue: Float) {
    COMPACT("Compact", 44f),
    STANDARD("Standard", 52f),
    LARGE("Large", 60f)
}

enum class GridSpacingScale(
    val displayName: String,
    val horizontalDp: Float,
    val verticalDp: Float
) {
    COMPACT("Compact", 6f, 10f),
    STANDARD("Balanced", 10f, 14f),
    SPACIOUS("Spacious", 14f, 18f)
}

enum class DockStyle(val displayName: String, val description: String) {
    GLASS_GOLD("Sage Gold", "Dark translucent glass with golden-orange rim"),
    OBSIDIAN_MINIMAL("Obsidian", "Ultra-dark minimal bar with subtle border"),
    SAGE_AURA("Sage Mist", "Deep sage green tinted translucent bar")
}

enum class DrawerAppearance(val displayName: String, val backdropAlpha: Float, val tintWarmth: Float) {
    DARK_GLASS("Dark Glass", 0.84f, 0.0f),
    TRANSLUCENT_SAGE("Translucent Sage", 0.72f, 0.14f),
    HIGH_CONTRAST("Solid Obsidian", 0.96f, 0.0f)
}

enum class AnimationIntensity(val displayName: String, val particleCount: Int, val motionMultiplier: Float) {
    OFF("Off", 0, 0f),
    SUBTLE("Subtle", 10, 0.5f),
    BALANCED("Balanced", 18, 1.0f),
    CINEMATIC("Cinematic", 28, 1.25f)
}

enum class PerformanceMode(val displayName: String, val allowGlassBlur: Boolean, val allowAmbientParticles: Boolean) {
    BATTERY_SAVER("Battery Saver", false, false),
    STANDARD("Balanced", true, true)
}
