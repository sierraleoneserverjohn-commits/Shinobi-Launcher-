package com.shinobi.launcher.ui.sasuke

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.home.HomeDragSession
import com.shinobi.launcher.ui.home.HomeDropTargetSnapshot
import com.shinobi.launcher.ui.home.HomeWorkspaceState
import com.shinobi.launcher.ui.home.UniversalHomeWorkspace
import com.shinobi.launcher.ui.home.rememberHomeWorkspaceState

/**
 * Shared SASUKE UCHIHA EDITION — ULTIMATE SHADOW Home Screen composable
 * backed by [UniversalHomeWorkspace].
 *
 * Distinct vertical cinematic Page 0 layout:
 *  - TOP (0..22%): Obsidian-violet status bar + Shadow Timepiece with interactive
 *    Eternal Mangekyō Sharingan <-> 6-Tomoe Rinnegan eye activation toggle
 *  - CENTER (22..60%): Open unobstructed showcase for Sasuke with breathing purple Susanoo
 *    armor, screen-blended Chidori lightning, organic Canvas bolts & drifting chakra motes
 *  - LOWER (60..100%): Circular obsidian-glass Mangekyō/Rinnegan Arc Navigation,
 *    compact Shadow Music Strip synced with Default Music App, and gradient-trimmed Dock
 *
 * Pages 1..N reuse [UniversalHomeWorkspace] identically across themes for full drag-and-drop,
 * multi-page creation, cross-page moves, and DataStore persistence.
 */
@Composable
fun SasukeHomeContent(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    shortcuts: List<ResolvedShortcut>,
    installedApps: List<AppEntry>,
    musicAppCandidates: List<AppEntry> = emptyList(),
    modifier: Modifier = Modifier,
    isPreview: Boolean = false,
    isMiniPreview: Boolean = false,
    contentVisible: Boolean = true,
    workspaceState: HomeWorkspaceState? = null,
    externalDragSession: HomeDragSession? = null,
    onInternalDragChange: ((HomeDragSession?) -> Unit)? = null,
    onLaunchShortcut: (ResolvedShortcut) -> Unit = {},
    onLaunchApp: (AppEntry) -> Boolean = { false },
    onOpenDrawer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenMusicApp: () -> Unit = {},
    onReorderShortcutOnPage: (pageIndex: Int, fromIndex: Int, toIndex: Int) -> Unit = { _, _, _ -> },
    onMoveShortcutBetweenPagesAt: (fromPage: Int, key: String, toPage: Int, targetIndex: Int) -> Unit = { _, _, _, _ -> },
    onCreatePageAndMoveShortcut: (fromPage: Int, key: String) -> Unit = { _, _ -> },
    onPlaceAppAt: (AppEntry, pageIndex: Int, targetIndex: Int) -> Unit = { _, _, _ -> },
    onCreatePageAndPlaceApp: (AppEntry) -> Unit = {},
    onRemoveShortcut: (pageIndex: Int, shortcutKey: String) -> Unit = { _, _ -> },
    onMissingShortcutClick: (pageIndex: Int, HomePageShortcut) -> Unit = { _, _ -> },
    onExternalDropTargetChanged: (HomeDropTargetSnapshot) -> Unit = {},
    onPreviewInteraction: (String) -> Unit = {}
) {
    val pack = LocalShinobiThemePack.current
    val motionAllowed = settings.performanceMode.allowAmbientParticles &&
        !settings.sasukeReducedMotion &&
        contentVisible &&
        !isMiniPreview

    var showMusicDialog by remember { mutableStateOf(false) }
    var eyeMode by remember { mutableStateOf(SasukeEyeMode.MANGEKYO) }
    var eyeActivated by remember { mutableStateOf(false) }

    fun toggleEyePower() {
        if (!eyeActivated) {
            eyeActivated = true
        } else {
            eyeMode = if (eyeMode == SasukeEyeMode.MANGEKYO && settings.sasukeRinneganEnabled) {
                SasukeEyeMode.RINNEGAN
            } else {
                eyeActivated = false
                SasukeEyeMode.MANGEKYO
            }
        }
        if (isPreview) {
            val modeLabel = if (eyeMode == SasukeEyeMode.MANGEKYO) "Eternal Mangekyō Sharingan" else "6-Tomoe Rinnegan"
            onPreviewInteraction(if (eyeActivated) "$modeLabel Activated" else "Eyes resting")
        }
    }

    val pages = remember(settings.homePages, settings.defaultHomePageIndex) {
        HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    }
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)
    val effectiveWorkspaceState = workspaceState ?: rememberHomeWorkspaceState(
        pages = pages,
        defaultPageIndex = safeDefaultIndex,
        isMiniPreview = isMiniPreview
    )

    val effectiveShortcuts = remember(shortcuts) {
        if (shortcuts.isNotEmpty()) shortcuts else listOf(
            ResolvedShortcut(HomeShortcutType.PHONE, "Phone", null, null, true),
            ResolvedShortcut(HomeShortcutType.MESSAGES, "Messages", null, null, true),
            ResolvedShortcut(HomeShortcutType.CAMERA, "Camera", null, null, true),
            ResolvedShortcut(HomeShortcutType.GALLERY, "Gallery", null, null, true),
            ResolvedShortcut(HomeShortcutType.MUSIC, "Music", null, null, true),
            ResolvedShortcut(HomeShortcutType.BROWSER, "Browser", null, null, true)
        )
    }
    val byType = remember(effectiveShortcuts) { effectiveShortcuts.associateBy { it.type } }
    val appsByPackage = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val musicCandidatesByPackage = remember(musicAppCandidates) {
        musicAppCandidates.associateBy { it.packageName }
    }

    val musicShortcut = byType[HomeShortcutType.MUSIC]
    val selectedMusicApp = remember(
        settings.defaultMusicAppPackage,
        musicShortcut,
        musicCandidatesByPackage,
        appsByPackage
    ) {
        val pkg = settings.defaultMusicAppPackage ?: musicShortcut?.resolvedPackageName
        pkg?.let { musicCandidatesByPackage[it] ?: appsByPackage[it] }
    }

    val dockShortcuts = remember(byType) {
        listOfNotNull(
            byType[HomeShortcutType.PHONE],
            byType[HomeShortcutType.MESSAGES],
            byType[HomeShortcutType.CAMERA],
            byType[HomeShortcutType.BROWSER]
        )
    }

    val horizontalPad = if (isMiniPreview) 12.dp else 16.dp

    UniversalHomeWorkspace(
        workspaceState = effectiveWorkspaceState,
        settings = settings,
        installedApps = installedApps,
        modifier = modifier,
        isPreview = isPreview,
        isMiniPreview = isMiniPreview,
        contentVisible = contentVisible,
        externalDragSession = externalDragSession,
        onInternalDragChange = onInternalDragChange,
        onLaunchApp = { app ->
            if (isPreview) {
                onPreviewInteraction("Preview mode · ${app.label}")
                false
            } else {
                onLaunchApp(app)
            }
        },
        onOpenDrawer = {
            if (isPreview) onPreviewInteraction("Shadow App Drawer preview")
            else onOpenDrawer()
        },
        onReorderShortcutOnPage = onReorderShortcutOnPage,
        onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
        onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
        onPlaceAppAt = onPlaceAppAt,
        onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
        onRemoveShortcut = onRemoveShortcut,
        onMissingShortcutClick = onMissingShortcutClick,
        onExternalDropTargetChanged = onExternalDropTargetChanged,
        backgroundLayer = { _ ->
            SasukeBackdropLayer(
                fallbackWallpaperAssetPath = pack.assets.homeWallpaperAssetPath,
                fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = if (isPreview) null else settings.customWallpaperUri,
                effectIntensity = settings.sasukeEffectIntensity,
                susanooEnabled = settings.sasukeSusanooEnabled,
                chidoriEnabled = settings.sasukeChidoriEnabled,
                particlesEnabled = settings.sasukeParticlesEnabled,
                eyeModeActivated = eyeActivated,
                motionAllowed = motionAllowed
            )
        },
        topHeader = null,
        pageZeroContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Area: Obsidian Status + Interactive Shadow Timepiece
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isMiniPreview) 8.dp else 12.dp)
                ) {
                    SasukeStatusBar(
                        settings = settings,
                        deviceStatus = deviceStatus,
                        eyeMode = eyeMode,
                        animateEnabled = motionAllowed
                    )
                    SasukeShadowClock(
                        settings = settings,
                        eyeMode = eyeMode,
                        eyeActivated = eyeActivated,
                        animateEnabled = motionAllowed,
                        onToggleEyePower = { toggleEyePower() }
                    )
                }

                // Center Focal Opening — keeps Sasuke's face, cloak, Susanoo eyes & Chidori clear
                Spacer(modifier = Modifier.weight(1f))

                // Lower Area: Circular Shadow Arc Navigation + Compact Music Strip
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SasukeShadowNav(
                        eyeMode = eyeMode,
                        eyeActivated = eyeActivated,
                        intensity = settings.sasukeEffectIntensity,
                        animateEnabled = motionAllowed,
                        hapticEnabled = settings.sasukeHapticFeedbackEnabled && !isPreview,
                        onToggleEyePower = { toggleEyePower() },
                        onSelectDestination = { destination ->
                            when (destination) {
                                SasukeShadowDestination.APPS -> {
                                    if (isPreview) onPreviewInteraction("Ultimate Shadow · Opens App Drawer")
                                    else onOpenDrawer()
                                }
                                SasukeShadowDestination.MUSIC -> {
                                    if (isPreview) {
                                        onPreviewInteraction("Ultimate Shadow · Shadow Audio")
                                    } else {
                                        showMusicDialog = true
                                    }
                                }
                                SasukeShadowDestination.GALLERY -> {
                                    val gallery = byType[HomeShortcutType.GALLERY]
                                    if (isPreview) {
                                        onPreviewInteraction("Ultimate Shadow · Opens Gallery")
                                    } else if (gallery != null && gallery.isAvailable) {
                                        onLaunchShortcut(gallery)
                                    } else {
                                        onOpenDrawer()
                                    }
                                }
                                SasukeShadowDestination.SETTINGS -> {
                                    if (isPreview) onPreviewInteraction("Ultimate Shadow · Opens Settings")
                                    else onOpenSettings()
                                }
                            }
                        }
                    )

                    if (settings.showMusicWidget) {
                        SasukeMusicBar(
                            musicShortcut = musicShortcut,
                            selectedMusicApp = selectedMusicApp,
                            animateEnabled = motionAllowed,
                            isPreview = isPreview,
                            onOpenMusicApp = {
                                if (isPreview) onPreviewInteraction("Launches selected Default Music App")
                                else onOpenMusicApp()
                            },
                            onOpenMusicDialog = {
                                if (isPreview) onPreviewInteraction("Shadow Audio player dialog")
                                else showMusicDialog = true
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        },
        bottomDock = { dockAlpha ->
            SasukeDockBar(
                shortcuts = dockShortcuts,
                installedAppsByPackage = appsByPackage,
                iconSize = settings.iconSizeScale.dpValue.dp,
                onLaunchShortcut = { shortcut ->
                    if (isPreview) onPreviewInteraction("Preview · ${shortcut.label}")
                    else onLaunchShortcut(shortcut)
                },
                onOpenDrawer = {
                    if (isPreview) onPreviewInteraction("Opens Shadow App Drawer")
                    else onOpenDrawer()
                },
                modifier = Modifier
                    .padding(horizontal = horizontalPad)
                    .graphicsLayer { alpha = dockAlpha }
            )
        }
    )

    if (showMusicDialog && !isPreview) {
        SasukeMusicDialog(
            musicShortcut = musicShortcut,
            selectedMusicApp = selectedMusicApp,
            onLaunchMusicApp = onOpenMusicApp,
            onChangeMusicAppInSettings = onOpenSettings,
            onDismiss = { showMusicDialog = false }
        )
    }
}
