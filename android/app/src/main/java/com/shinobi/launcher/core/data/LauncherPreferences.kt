package com.shinobi.launcher.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DockStyle
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.core.model.IconSizeScale
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.PerformanceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shinobiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shinobi_launcher_prefs"
)

/**
 * Local persistent storage backed by Jetpack DataStore.
 * Survives app restarts and device reboots.
 */
class LauncherPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_DATE_WIDGET = booleanPreferencesKey("show_date_widget")
        val SHOW_WEATHER_WIDGET = booleanPreferencesKey("show_weather_widget")
        val SHOW_BATTERY_WIDGET = booleanPreferencesKey("show_battery_widget")
        val SHOW_MUSIC_WIDGET = booleanPreferencesKey("show_music_widget")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val DEFAULT_MUSIC_APP_PACKAGE = stringPreferencesKey("default_music_app_package")
        val ICON_SIZE_SCALE = stringPreferencesKey("icon_size_scale")
        val GRID_SPACING_SCALE = stringPreferencesKey("grid_spacing_scale")
        val DOCK_STYLE = stringPreferencesKey("dock_style")
        val DRAWER_COLUMNS = intPreferencesKey("drawer_columns")
        val DRAWER_APPEARANCE = stringPreferencesKey("drawer_appearance")
        val SHOW_DRAWER_LABELS = booleanPreferencesKey("show_drawer_labels")
        val SHOW_SYSTEM_APPS = booleanPreferencesKey("show_system_apps")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val PERFORMANCE_MODE = stringPreferencesKey("performance_mode")
        val HOME_PAGES_DATA = stringPreferencesKey("home_pages_data")
        val DEFAULT_HOME_PAGE_INDEX = intPreferencesKey("default_home_page_index")
        val HOME_GRID_COLUMNS = intPreferencesKey("home_grid_columns")
        val HOME_GRID_ROWS = intPreferencesKey("home_grid_rows")
        val SHOW_PAGE_INDICATOR = booleanPreferencesKey("show_page_indicator")
        val PAGE_TRANSITION_STYLE = stringPreferencesKey("page_transition_style")
        val HOME_CARD_SLOTS_DATA = stringPreferencesKey("home_card_slots_data")
        val KURAMA_ORBIT_SLOTS_DATA = stringPreferencesKey("kurama_orbit_slots_data")
        val THEME_SNAPSHOTS_DATA = stringPreferencesKey("theme_snapshots_data")
        val ITACHI_SHARINGAN_INTENSITY = stringPreferencesKey("itachi_sharingan_intensity")
        val ITACHI_CROWS_ENABLED = booleanPreferencesKey("itachi_crows_enabled")
        val ITACHI_CHAKRA_EFFECTS_ENABLED = booleanPreferencesKey("itachi_chakra_effects_enabled")
        val ITACHI_SUSANOO_ENABLED = booleanPreferencesKey("itachi_susanoo_enabled")
        val ITACHI_HAPTIC_ENABLED = booleanPreferencesKey("itachi_haptic_enabled")
        val ITACHI_SOUND_ENABLED = booleanPreferencesKey("itachi_sound_enabled")
        val ITACHI_REDUCED_MOTION = booleanPreferencesKey("itachi_reduced_motion")
        val MINATO_EFFECT_INTENSITY = stringPreferencesKey("minato_effect_intensity")
        val MINATO_TELEPORT_ENABLED = booleanPreferencesKey("minato_teleport_enabled")
        val MINATO_RAIJIN_SEALS_ENABLED = booleanPreferencesKey("minato_raijin_seals_enabled")
        val MINATO_RASENGAN_ENABLED = booleanPreferencesKey("minato_rasengan_enabled")
        val MINATO_PARTICLES_ENABLED = booleanPreferencesKey("minato_particles_enabled")
        val MINATO_HAPTIC_ENABLED = booleanPreferencesKey("minato_haptic_enabled")
        val MINATO_REDUCED_MOTION = booleanPreferencesKey("minato_reduced_motion")
        val SASUKE_EFFECT_INTENSITY = stringPreferencesKey("sasuke_effect_intensity")
        val SASUKE_MANGEKYO_ENABLED = booleanPreferencesKey("sasuke_mangekyo_enabled")
        val SASUKE_RINNEGAN_ENABLED = booleanPreferencesKey("sasuke_rinnegan_enabled")
        val SASUKE_SUSANOO_ENABLED = booleanPreferencesKey("sasuke_susanoo_enabled")
        val SASUKE_CHIDORI_ENABLED = booleanPreferencesKey("sasuke_chidori_enabled")
        val SASUKE_PARTICLES_ENABLED = booleanPreferencesKey("sasuke_particles_enabled")
        val SASUKE_HAPTIC_ENABLED = booleanPreferencesKey("sasuke_haptic_enabled")
        val SASUKE_REDUCED_MOTION = booleanPreferencesKey("sasuke_reduced_motion")
        val JIRAIYA_EFFECT_INTENSITY = stringPreferencesKey("jiraiya_effect_intensity")
        val JIRAIYA_SAGE_MODE_ENABLED = booleanPreferencesKey("jiraiya_sage_mode_enabled")
        val JIRAIYA_TOAD_SAGES_ENABLED = booleanPreferencesKey("jiraiya_toad_sages_enabled")
        val JIRAIYA_RASENGAN_ENABLED = booleanPreferencesKey("jiraiya_rasengan_enabled")
        val JIRAIYA_SUMMONING_ENABLED = booleanPreferencesKey("jiraiya_summoning_enabled")
        val JIRAIYA_PARTICLES_ENABLED = booleanPreferencesKey("jiraiya_particles_enabled")
        val JIRAIYA_HAPTIC_ENABLED = booleanPreferencesKey("jiraiya_haptic_enabled")
        val JIRAIYA_REDUCED_MOTION = booleanPreferencesKey("jiraiya_reduced_motion")
        val KAKASHI_EFFECT_INTENSITY = stringPreferencesKey("kakashi_effect_intensity")
        val KAKASHI_SHARINGAN_ENABLED = booleanPreferencesKey("kakashi_sharingan_enabled")
        val KAKASHI_RAIKIRI_ENABLED = booleanPreferencesKey("kakashi_raikiri_enabled")
        val KAKASHI_KAMUI_ENABLED = booleanPreferencesKey("kakashi_kamui_enabled")
        val KAKASHI_SUSANOO_ENABLED = booleanPreferencesKey("kakashi_susanoo_enabled")
        val KAKASHI_PARTICLES_ENABLED = booleanPreferencesKey("kakashi_particles_enabled")
        val KAKASHI_HAPTIC_ENABLED = booleanPreferencesKey("kakashi_haptic_enabled")
        val KAKASHI_REDUCED_MOTION = booleanPreferencesKey("kakashi_reduced_motion")
        val SAVED_THEME_IDS = stringSetPreferencesKey("saved_theme_ids")
        val RECENTLY_VIEWED_CSV = stringPreferencesKey("recently_viewed_csv")
        val FAVORITE_WALLPAPER_IDS = stringSetPreferencesKey("favorite_wallpaper_ids")
        val RECENTLY_VIEWED_WALLPAPERS_CSV = stringPreferencesKey("recently_viewed_wallpapers_csv")
        val WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val NOTIFY_NEW_PACKS = booleanPreferencesKey("notify_new_packs")
    }

    val settingsFlow: Flow<LauncherSettings> = context.shinobiDataStore.data.map { prefs ->
        prefs.toLauncherSettings()
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.shinobiDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setActiveThemeId(themeId: String) {
        updateSettings { current ->
            if (current.activeThemeId == themeId) return@updateSettings current
            // 1. Snapshot outgoing theme customizations
            val outgoingSnapshot = com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                customWallpaperUri = current.customWallpaperUri,
                clockStyle = current.clockStyle,
                use24HourClock = current.use24HourClock,
                showDateWidget = current.showDateWidget,
                showBatteryWidget = current.showBatteryWidget,
                showMusicWidget = current.showMusicWidget,
                showGreeting = current.showGreeting,
                iconSizeScale = current.iconSizeScale,
                dockStyle = current.dockStyle,
                drawerColumns = current.drawerColumns,
                drawerAppearance = current.drawerAppearance,
                showDrawerLabels = current.showDrawerLabels,
                animationIntensity = current.animationIntensity,
                performanceMode = current.performanceMode
            )
            val updatedSnapshots = current.themeConfigSnapshots.toMutableMap()
            updatedSnapshots[current.activeThemeId] = outgoingSnapshot

            // 2. Restore incoming theme snapshot (or theme-appropriate defaults)
            val incoming = updatedSnapshots[themeId] ?: when (themeId) {
                "naruto_kurama" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.CLASSIC_INLINE,
                    dockStyle = DockStyle.OBSIDIAN_MINIMAL,
                    drawerAppearance = DrawerAppearance.HIGH_CONTRAST,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                "itachi_akatsuki" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.EDITORIAL_STACK,
                    dockStyle = DockStyle.OBSIDIAN_MINIMAL,
                    drawerAppearance = DrawerAppearance.HIGH_CONTRAST,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                "minato_yellow_flash" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.EDITORIAL_STACK,
                    dockStyle = DockStyle.OBSIDIAN_MINIMAL,
                    drawerAppearance = DrawerAppearance.DARK_GLASS,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                "sasuke_ultimate_shadow" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.EDITORIAL_STACK,
                    dockStyle = DockStyle.OBSIDIAN_MINIMAL,
                    drawerAppearance = DrawerAppearance.HIGH_CONTRAST,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                "jiraiya_legendary_toad_sage" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.EDITORIAL_STACK,
                    dockStyle = DockStyle.GLASS_GOLD,
                    drawerAppearance = DrawerAppearance.DARK_GLASS,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                "kakashi_copy_ninja" -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot(
                    customWallpaperUri = null,
                    clockStyle = ClockStyle.EDITORIAL_STACK,
                    dockStyle = DockStyle.OBSIDIAN_MINIMAL,
                    drawerAppearance = DrawerAppearance.HIGH_CONTRAST,
                    animationIntensity = AnimationIntensity.BALANCED
                )
                else -> com.shinobi.launcher.core.model.ThemePreferencesSnapshot()
            }

            current.copy(
                activeThemeId = themeId,
                customWallpaperUri = incoming.customWallpaperUri,
                clockStyle = incoming.clockStyle,
                use24HourClock = incoming.use24HourClock,
                showDateWidget = incoming.showDateWidget,
                showBatteryWidget = incoming.showBatteryWidget,
                showMusicWidget = incoming.showMusicWidget,
                showGreeting = incoming.showGreeting,
                iconSizeScale = incoming.iconSizeScale,
                dockStyle = incoming.dockStyle,
                drawerColumns = incoming.drawerColumns,
                drawerAppearance = incoming.drawerAppearance,
                showDrawerLabels = incoming.showDrawerLabels,
                animationIntensity = incoming.animationIntensity,
                performanceMode = incoming.performanceMode,
                themeConfigSnapshots = updatedSnapshots
            )
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.shinobiDataStore.edit { prefs ->
            val next = transform(prefs.toLauncherSettings())
            val (safePages, safeDefaultPage) = HomeLayoutLogic.normalize(
                next.homePages,
                next.defaultHomePageIndex
            )
            prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            prefs[Keys.ACTIVE_THEME_ID] = next.activeThemeId
            if (next.customWallpaperUri.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            } else {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri
            }
            prefs[Keys.CLOCK_STYLE] = next.clockStyle.name
            prefs[Keys.USE_24_HOUR_CLOCK] = next.use24HourClock
            prefs[Keys.SHOW_DATE_WIDGET] = next.showDateWidget
            prefs[Keys.SHOW_WEATHER_WIDGET] = next.showWeatherWidget
            prefs[Keys.SHOW_BATTERY_WIDGET] = next.showBatteryWidget
            prefs[Keys.SHOW_MUSIC_WIDGET] = next.showMusicWidget
            prefs[Keys.SHOW_GREETING] = next.showGreeting
            val cleanMusicPkg = next.defaultMusicAppPackage?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanMusicPkg == null) {
                prefs.remove(Keys.DEFAULT_MUSIC_APP_PACKAGE)
            } else {
                prefs[Keys.DEFAULT_MUSIC_APP_PACKAGE] = cleanMusicPkg
            }
            prefs[Keys.ICON_SIZE_SCALE] = next.iconSizeScale.name
            prefs[Keys.GRID_SPACING_SCALE] = next.gridSpacingScale.name
            prefs[Keys.DOCK_STYLE] = next.dockStyle.name
            prefs[Keys.DRAWER_COLUMNS] = next.drawerColumns.coerceIn(3, 5)
            prefs[Keys.DRAWER_APPEARANCE] = next.drawerAppearance.name
            prefs[Keys.SHOW_DRAWER_LABELS] = next.showDrawerLabels
            prefs[Keys.SHOW_SYSTEM_APPS] = next.showSystemAppsInDrawer
            prefs[Keys.ANIMATION_INTENSITY] = next.animationIntensity.name
            prefs[Keys.PERFORMANCE_MODE] = next.performanceMode.name
            prefs[Keys.HOME_PAGES_DATA] = HomeLayoutLogic.encodePages(safePages)
            prefs[Keys.DEFAULT_HOME_PAGE_INDEX] = safeDefaultPage
            prefs[Keys.HOME_GRID_COLUMNS] = HomeLayoutLogic.clampGridColumns(next.homeGridColumns)
            prefs[Keys.HOME_GRID_ROWS] = HomeLayoutLogic.clampGridRows(next.homeGridRows)
            prefs[Keys.SHOW_PAGE_INDICATOR] = next.showPageIndicator
            prefs[Keys.PAGE_TRANSITION_STYLE] = next.pageTransitionStyle.name
            prefs[Keys.HOME_CARD_SLOTS_DATA] = HomeLayoutLogic.encodeCardSlots(next.homeCardSlots)
            prefs[Keys.KURAMA_ORBIT_SLOTS_DATA] = HomeLayoutLogic.encodeOrbitSlots(next.kuramaOrbitSlots)
            val encodedSnaps = HomeLayoutLogic.encodeThemeSnapshots(next.themeConfigSnapshots)
            if (encodedSnaps.isEmpty()) {
                prefs.remove(Keys.THEME_SNAPSHOTS_DATA)
            } else {
                prefs[Keys.THEME_SNAPSHOTS_DATA] = encodedSnaps
            }
            prefs[Keys.ITACHI_SHARINGAN_INTENSITY] = next.itachiSharinganIntensity.name
            prefs[Keys.ITACHI_CROWS_ENABLED] = next.itachiCrowsEnabled
            prefs[Keys.ITACHI_CHAKRA_EFFECTS_ENABLED] = next.itachiChakraEffectsEnabled
            prefs[Keys.ITACHI_SUSANOO_ENABLED] = next.itachiSusanooEnabled
            prefs[Keys.ITACHI_HAPTIC_ENABLED] = next.itachiHapticFeedbackEnabled
            prefs[Keys.ITACHI_SOUND_ENABLED] = next.itachiSoundEffectsEnabled
            prefs[Keys.ITACHI_REDUCED_MOTION] = next.itachiReducedMotion
            prefs[Keys.MINATO_EFFECT_INTENSITY] = next.minatoEffectIntensity.name
            prefs[Keys.MINATO_TELEPORT_ENABLED] = next.minatoTeleportEnabled
            prefs[Keys.MINATO_RAIJIN_SEALS_ENABLED] = next.minatoRaijinSealsEnabled
            prefs[Keys.MINATO_RASENGAN_ENABLED] = next.minatoRasenganEnabled
            prefs[Keys.MINATO_PARTICLES_ENABLED] = next.minatoParticlesEnabled
            prefs[Keys.MINATO_HAPTIC_ENABLED] = next.minatoHapticFeedbackEnabled
            prefs[Keys.MINATO_REDUCED_MOTION] = next.minatoReducedMotion
            prefs[Keys.SASUKE_EFFECT_INTENSITY] = next.sasukeEffectIntensity.name
            prefs[Keys.SASUKE_MANGEKYO_ENABLED] = next.sasukeMangekyoEnabled
            prefs[Keys.SASUKE_RINNEGAN_ENABLED] = next.sasukeRinneganEnabled
            prefs[Keys.SASUKE_SUSANOO_ENABLED] = next.sasukeSusanooEnabled
            prefs[Keys.SASUKE_CHIDORI_ENABLED] = next.sasukeChidoriEnabled
            prefs[Keys.SASUKE_PARTICLES_ENABLED] = next.sasukeParticlesEnabled
            prefs[Keys.SASUKE_HAPTIC_ENABLED] = next.sasukeHapticFeedbackEnabled
            prefs[Keys.SASUKE_REDUCED_MOTION] = next.sasukeReducedMotion
            prefs[Keys.JIRAIYA_EFFECT_INTENSITY] = next.jiraiyaEffectIntensity.name
            prefs[Keys.JIRAIYA_SAGE_MODE_ENABLED] = next.jiraiyaSageModeEnabled
            prefs[Keys.JIRAIYA_TOAD_SAGES_ENABLED] = next.jiraiyaToadSagesEnabled
            prefs[Keys.JIRAIYA_RASENGAN_ENABLED] = next.jiraiyaRasenganEnabled
            prefs[Keys.JIRAIYA_SUMMONING_ENABLED] = next.jiraiyaSummoningEnabled
            prefs[Keys.JIRAIYA_PARTICLES_ENABLED] = next.jiraiyaParticlesEnabled
            prefs[Keys.JIRAIYA_HAPTIC_ENABLED] = next.jiraiyaHapticFeedbackEnabled
            prefs[Keys.JIRAIYA_REDUCED_MOTION] = next.jiraiyaReducedMotion
            prefs[Keys.KAKASHI_EFFECT_INTENSITY] = next.kakashiEffectIntensity.name
            prefs[Keys.KAKASHI_SHARINGAN_ENABLED] = next.kakashiSharinganEnabled
            prefs[Keys.KAKASHI_RAIKIRI_ENABLED] = next.kakashiRaikiriEnabled
            prefs[Keys.KAKASHI_KAMUI_ENABLED] = next.kakashiKamuiEnabled
            prefs[Keys.KAKASHI_SUSANOO_ENABLED] = next.kakashiSusanooEnabled
            prefs[Keys.KAKASHI_PARTICLES_ENABLED] = next.kakashiParticlesEnabled
            prefs[Keys.KAKASHI_HAPTIC_ENABLED] = next.kakashiHapticFeedbackEnabled
            prefs[Keys.KAKASHI_REDUCED_MOTION] = next.kakashiReducedMotion
            prefs[Keys.SAVED_THEME_IDS] = next.savedThemeIds
            prefs[Keys.RECENTLY_VIEWED_CSV] = next.recentlyViewedThemeIds.take(10).joinToString(",")
            prefs[Keys.FAVORITE_WALLPAPER_IDS] = next.favoriteWallpaperIds
            prefs[Keys.RECENTLY_VIEWED_WALLPAPERS_CSV] = next.recentlyViewedWallpaperIds.take(16).joinToString(",")
            prefs[Keys.WIFI_ONLY_DOWNLOADS] = next.wifiOnlyDownloads
            prefs[Keys.AUTO_CHECK_UPDATES] = next.autoCheckUpdates
            prefs[Keys.NOTIFY_NEW_PACKS] = next.notifyNewPacks
        }
    }

    private fun Preferences.toLauncherSettings(): LauncherSettings {
        val recentRaw = this[Keys.RECENTLY_VIEWED_CSV].orEmpty()
        val recentList = recentRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val decodedPages = HomeLayoutLogic.decodePages(this[Keys.HOME_PAGES_DATA])
        val (safePages, safeDefaultPage) = HomeLayoutLogic.normalize(
            decodedPages,
            this[Keys.DEFAULT_HOME_PAGE_INDEX] ?: 0
        )

        return LauncherSettings(
            onboardingCompleted = this[Keys.ONBOARDING_COMPLETED] ?: false,
            activeThemeId = this[Keys.ACTIVE_THEME_ID] ?: "naruto_sage_mode",
            customWallpaperUri = this[Keys.CUSTOM_WALLPAPER_URI],
            clockStyle = enumOrDefault(this[Keys.CLOCK_STYLE], ClockStyle.EDITORIAL_STACK),
            use24HourClock = this[Keys.USE_24_HOUR_CLOCK] ?: false,
            showDateWidget = this[Keys.SHOW_DATE_WIDGET] ?: true,
            showWeatherWidget = this[Keys.SHOW_WEATHER_WIDGET] ?: true,
            showBatteryWidget = this[Keys.SHOW_BATTERY_WIDGET] ?: true,
            showMusicWidget = this[Keys.SHOW_MUSIC_WIDGET] ?: true,
            showGreeting = this[Keys.SHOW_GREETING] ?: true,
            defaultMusicAppPackage = this[Keys.DEFAULT_MUSIC_APP_PACKAGE]?.trim()?.takeIf { it.isNotEmpty() },
            iconSizeScale = enumOrDefault(this[Keys.ICON_SIZE_SCALE], IconSizeScale.STANDARD),
            gridSpacingScale = enumOrDefault(this[Keys.GRID_SPACING_SCALE], GridSpacingScale.STANDARD),
            dockStyle = enumOrDefault(this[Keys.DOCK_STYLE], DockStyle.GLASS_GOLD),
            drawerColumns = (this[Keys.DRAWER_COLUMNS] ?: 4).coerceIn(3, 5),
            drawerAppearance = enumOrDefault(this[Keys.DRAWER_APPEARANCE], DrawerAppearance.DARK_GLASS),
            showDrawerLabels = this[Keys.SHOW_DRAWER_LABELS] ?: true,
            showSystemAppsInDrawer = this[Keys.SHOW_SYSTEM_APPS] ?: true,
            animationIntensity = enumOrDefault(this[Keys.ANIMATION_INTENSITY], AnimationIntensity.BALANCED),
            performanceMode = enumOrDefault(this[Keys.PERFORMANCE_MODE], PerformanceMode.STANDARD),
            homePages = safePages,
            defaultHomePageIndex = safeDefaultPage,
            homeGridColumns = HomeLayoutLogic.clampGridColumns(this[Keys.HOME_GRID_COLUMNS] ?: 4),
            homeGridRows = HomeLayoutLogic.clampGridRows(this[Keys.HOME_GRID_ROWS] ?: 4),
            showPageIndicator = this[Keys.SHOW_PAGE_INDICATOR] ?: true,
            pageTransitionStyle = enumOrDefault(
                this[Keys.PAGE_TRANSITION_STYLE],
                PageTransitionStyle.SMOOTH_SLIDE
            ),
            homeCardSlots = HomeLayoutLogic.decodeCardSlots(this[Keys.HOME_CARD_SLOTS_DATA]),
            kuramaOrbitSlots = HomeLayoutLogic.decodeOrbitSlots(this[Keys.KURAMA_ORBIT_SLOTS_DATA]),
            themeConfigSnapshots = HomeLayoutLogic.decodeThemeSnapshots(this[Keys.THEME_SNAPSHOTS_DATA]),
            itachiSharinganIntensity = enumOrDefault(this[Keys.ITACHI_SHARINGAN_INTENSITY], AnimationIntensity.BALANCED),
            itachiCrowsEnabled = this[Keys.ITACHI_CROWS_ENABLED] ?: true,
            itachiChakraEffectsEnabled = this[Keys.ITACHI_CHAKRA_EFFECTS_ENABLED] ?: true,
            itachiSusanooEnabled = this[Keys.ITACHI_SUSANOO_ENABLED] ?: true,
            itachiHapticFeedbackEnabled = this[Keys.ITACHI_HAPTIC_ENABLED] ?: true,
            itachiSoundEffectsEnabled = this[Keys.ITACHI_SOUND_ENABLED] ?: false,
            itachiReducedMotion = this[Keys.ITACHI_REDUCED_MOTION] ?: false,
            minatoEffectIntensity = enumOrDefault(this[Keys.MINATO_EFFECT_INTENSITY], AnimationIntensity.BALANCED),
            minatoTeleportEnabled = this[Keys.MINATO_TELEPORT_ENABLED] ?: true,
            minatoRaijinSealsEnabled = this[Keys.MINATO_RAIJIN_SEALS_ENABLED] ?: true,
            minatoRasenganEnabled = this[Keys.MINATO_RASENGAN_ENABLED] ?: true,
            minatoParticlesEnabled = this[Keys.MINATO_PARTICLES_ENABLED] ?: true,
            minatoHapticFeedbackEnabled = this[Keys.MINATO_HAPTIC_ENABLED] ?: true,
            minatoReducedMotion = this[Keys.MINATO_REDUCED_MOTION] ?: false,
            sasukeEffectIntensity = enumOrDefault(this[Keys.SASUKE_EFFECT_INTENSITY], AnimationIntensity.BALANCED),
            sasukeMangekyoEnabled = this[Keys.SASUKE_MANGEKYO_ENABLED] ?: true,
            sasukeRinneganEnabled = this[Keys.SASUKE_RINNEGAN_ENABLED] ?: true,
            sasukeSusanooEnabled = this[Keys.SASUKE_SUSANOO_ENABLED] ?: true,
            sasukeChidoriEnabled = this[Keys.SASUKE_CHIDORI_ENABLED] ?: true,
            sasukeParticlesEnabled = this[Keys.SASUKE_PARTICLES_ENABLED] ?: true,
            sasukeHapticFeedbackEnabled = this[Keys.SASUKE_HAPTIC_ENABLED] ?: true,
            sasukeReducedMotion = this[Keys.SASUKE_REDUCED_MOTION] ?: false,
            jiraiyaEffectIntensity = enumOrDefault(this[Keys.JIRAIYA_EFFECT_INTENSITY], AnimationIntensity.BALANCED),
            jiraiyaSageModeEnabled = this[Keys.JIRAIYA_SAGE_MODE_ENABLED] ?: true,
            jiraiyaToadSagesEnabled = this[Keys.JIRAIYA_TOAD_SAGES_ENABLED] ?: true,
            jiraiyaRasenganEnabled = this[Keys.JIRAIYA_RASENGAN_ENABLED] ?: true,
            jiraiyaSummoningEnabled = this[Keys.JIRAIYA_SUMMONING_ENABLED] ?: true,
            jiraiyaParticlesEnabled = this[Keys.JIRAIYA_PARTICLES_ENABLED] ?: true,
            jiraiyaHapticFeedbackEnabled = this[Keys.JIRAIYA_HAPTIC_ENABLED] ?: true,
            jiraiyaReducedMotion = this[Keys.JIRAIYA_REDUCED_MOTION] ?: false,
            kakashiEffectIntensity = enumOrDefault(this[Keys.KAKASHI_EFFECT_INTENSITY], AnimationIntensity.BALANCED),
            kakashiSharinganEnabled = this[Keys.KAKASHI_SHARINGAN_ENABLED] ?: true,
            kakashiRaikiriEnabled = this[Keys.KAKASHI_RAIKIRI_ENABLED] ?: true,
            kakashiKamuiEnabled = this[Keys.KAKASHI_KAMUI_ENABLED] ?: true,
            kakashiSusanooEnabled = this[Keys.KAKASHI_SUSANOO_ENABLED] ?: true,
            kakashiParticlesEnabled = this[Keys.KAKASHI_PARTICLES_ENABLED] ?: true,
            kakashiHapticFeedbackEnabled = this[Keys.KAKASHI_HAPTIC_ENABLED] ?: true,
            kakashiReducedMotion = this[Keys.KAKASHI_REDUCED_MOTION] ?: false,
            savedThemeIds = this[Keys.SAVED_THEME_IDS] ?: emptySet(),
            recentlyViewedThemeIds = recentList,
            favoriteWallpaperIds = this[Keys.FAVORITE_WALLPAPER_IDS] ?: emptySet(),
            recentlyViewedWallpaperIds = this[Keys.RECENTLY_VIEWED_WALLPAPERS_CSV]
                .orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            wifiOnlyDownloads = this[Keys.WIFI_ONLY_DOWNLOADS] ?: true,
            autoCheckUpdates = this[Keys.AUTO_CHECK_UPDATES] ?: false,
            notifyNewPacks = this[Keys.NOTIFY_NEW_PACKS] ?: true
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
