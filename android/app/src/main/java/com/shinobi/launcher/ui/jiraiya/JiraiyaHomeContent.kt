package com.shinobi.launcher.ui.jiraiya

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
 * Shared JIRAIYA EDITION — THE LEGENDARY TOAD SAGE Home Screen composable
 * backed by [UniversalHomeWorkspace].
 *
 * Distinct vertical Mount Myoboku Page 0 layout:
 *  - TOP: Charcoal-ivory-crimson status bar + Toad Sage Timepiece with interactive
 *    orange Sage Mode Eye activation toggle
 *  - CENTER: Unobstructed stage showcasing Jiraiya, floating elder toads Fukasaku & Shima,
 *    screen-blended Gamabunta summoning mist, swirling Giant Rasengan, and golden sage motes
 *  - LOWER: Unique rolled ivory/crimson Ninja-Scroll navigation (`Apps`, `Music`, `Gallery`, `Settings`),
 *    warm charcoal Music Strip bound to Default Music App, and Toad Sage Dock preserving real icons
 *
 * Pages 1..N reuse [UniversalHomeWorkspace] identically for universal drag-and-drop & persistence.
 */
@Composable
fun JiraiyaHomeContent(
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
        !settings.jiraiyaReducedMotion &&
        contentVisible &&
        !isMiniPreview

    var showMusicDialog by remember { mutableStateOf(false) }
    var sageModeActive by remember { mutableStateOf(false) }

    fun toggleSageMode() {
        sageModeActive = !sageModeActive
        if (isPreview) {
            onPreviewInteraction(
                if (sageModeActive) "Sage Mode Activated · Mount Myoboku" else "Sage Mode Resting"
            )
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

    val horizontalPad = if (isMiniPreview) 10.dp else 16.dp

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
            if (isPreview) onPreviewInteraction("Toad Sage App Drawer preview")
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
            JiraiyaBackdropLayer(
                fallbackWallpaperAssetPath = pack.assets.homeWallpaperAssetPath,
                fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = if (isPreview) null else settings.customWallpaperUri,
                effectIntensity = settings.jiraiyaEffectIntensity,
                sageModeActive = sageModeActive,
                sageModeEnabled = settings.jiraiyaSageModeEnabled,
                toadSagesEnabled = settings.jiraiyaToadSagesEnabled,
                rasenganEnabled = settings.jiraiyaRasenganEnabled,
                summoningEnabled = settings.jiraiyaSummoningEnabled,
                particlesEnabled = settings.jiraiyaParticlesEnabled,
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
                // Top Area: Charcoal-Crimson Status + Interactive Toad Sage Timepiece
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isMiniPreview) 8.dp else 12.dp)
                ) {
                    JiraiyaStatusBar(
                        settings = settings,
                        deviceStatus = deviceStatus,
                        sageModeActive = sageModeActive
                    )
                    JiraiyaSageClock(
                        settings = settings,
                        sageModeActive = sageModeActive,
                        animateEnabled = motionAllowed,
                        onToggleSageMode = { toggleSageMode() }
                    )
                }

                // Center Stage: keeps Jiraiya, Fukasaku & Shima, Gamabunta & Rasengan unobstructed
                Spacer(modifier = Modifier.weight(1f))

                // Lower Area: Unique Ivory/Crimson Ninja-Scroll Navigation + Music Strip
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JiraiyaScrollNav(
                        sageModeActive = sageModeActive,
                        hapticsEnabled = settings.jiraiyaHapticFeedbackEnabled && !isPreview,
                        onAppsClick = {
                            if (isPreview) onPreviewInteraction("Toad Sage · Opens App Drawer")
                            else onOpenDrawer()
                        },
                        onMusicClick = {
                            if (isPreview) onPreviewInteraction("Toad Sage · Audio Player")
                            else showMusicDialog = true
                        },
                        onGalleryClick = {
                            val gallery = byType[HomeShortcutType.GALLERY]
                            if (isPreview) {
                                onPreviewInteraction("Toad Sage · Opens Gallery")
                            } else if (gallery != null && gallery.isAvailable) {
                                onLaunchShortcut(gallery)
                            } else {
                                onOpenDrawer()
                            }
                        },
                        onSettingsClick = {
                            if (isPreview) onPreviewInteraction("Toad Sage · Opens Settings")
                            else onOpenSettings()
                        },
                        onToggleSageMode = { toggleSageMode() }
                    )

                    if (settings.showMusicWidget) {
                        JiraiyaMusicBar(
                            musicShortcut = musicShortcut,
                            selectedMusicApp = selectedMusicApp,
                            animateEnabled = motionAllowed,
                            isPreview = isPreview,
                            onOpenMusicApp = {
                                if (isPreview) onPreviewInteraction("Launches selected Default Music App")
                                else onOpenMusicApp()
                            },
                            onOpenMusicDialog = {
                                if (isPreview) onPreviewInteraction("Toad Sage Audio dialog")
                                else showMusicDialog = true
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        },
        bottomDock = { dockAlpha ->
            JiraiyaDockBar(
                shortcuts = dockShortcuts,
                installedAppsByPackage = appsByPackage,
                iconSize = settings.iconSizeScale.dpValue.dp,
                onLaunchShortcut = { shortcut ->
                    if (isPreview) onPreviewInteraction("Preview · ${shortcut.label}")
                    else onLaunchShortcut(shortcut)
                },
                onOpenDrawer = {
                    if (isPreview) onPreviewInteraction("Opens Toad Sage App Drawer")
                    else onOpenDrawer()
                },
                modifier = Modifier
                    .padding(horizontal = horizontalPad)
                    .graphicsLayer { alpha = dockAlpha }
            )
        }
    )

    if (showMusicDialog && !isPreview) {
        JiraiyaMusicDialog(
            musicShortcut = musicShortcut,
            selectedMusicApp = selectedMusicApp,
            onLaunchMusicApp = onOpenMusicApp,
            onChangeMusicAppInSettings = onOpenSettings,
            onDismiss = { showMusicDialog = false }
        )
    }
}
