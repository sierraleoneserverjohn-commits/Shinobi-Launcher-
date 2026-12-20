package com.shinobi.launcher.ui.kurama

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.OrbitSlotConfig
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.home.HomeDragSession
import com.shinobi.launcher.ui.home.HomeDropTargetSnapshot
import com.shinobi.launcher.ui.home.HomeWorkspaceState
import com.shinobi.launcher.ui.home.UniversalHomeWorkspace
import com.shinobi.launcher.ui.home.rememberHomeWorkspaceState

/**
 * Shared KURAMA EDITION Home Screen composable backed by [UniversalHomeWorkspace].
 *
 * Preserves Kurama Edition's distinct vertical cinematic Page 0 layout:
 *  - TOP (0..22%): Kurama Status Bar (compact date + fiery Chakra Reserve) + Nine-Tails Clock
 *  - CENTER (22..56%): UNOBSTRUCTED Naruto & Kurama key artwork (faces stay 100% clear!)
 *  - LOWER (56..100%): Chakra Orbit arc navigation + compact Kurama Media Player + Crimson/Gold Dock
 *
 * Pages 1..N share the universal multi-page grid, long-press drag & drop, cross-page moves,
 * edge auto-paging, drag-beyond-last-page creation, drawer-to-home dragging, and DataStore persistence.
 */
@Composable
fun KuramaHomeContent(
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    shortcuts: List<ResolvedShortcut>,
    installedApps: List<AppEntry>,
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
    onOpenMusicApp: () -> Unit = {},
    onOrbitClick: (OrbitSlotConfig) -> Unit = {},
    onOrbitLongClick: (OrbitSlotConfig) -> Unit = {},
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
    val animateEnabled = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview
    val orbitSlots = remember(settings.kuramaOrbitSlots) {
        HomeLayoutLogic.normalizeOrbitSlots(settings.kuramaOrbitSlots)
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
    val appsByKey = remember(installedApps) { installedApps.associateBy { it.uniqueKey } }
    val appsByPackage = remember(installedApps) { installedApps.associateBy { it.packageName } }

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
            if (isPreview) onPreviewInteraction("App Drawer preview")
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
            KuramaBackdropLayer(
                assetPath = pack.assets.homeWallpaperAssetPath,
                fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = if (isPreview) null else settings.customWallpaperUri,
                animationIntensity = settings.animationIntensity,
                animateEnabled = animateEnabled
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
                // Top Block: Kurama Status + Nine-Tails Clock (upper obsidian sky zone)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isMiniPreview) 8.dp else 14.dp)
                ) {
                    KuramaStatusBar(
                        settings = settings,
                        deviceStatus = deviceStatus,
                        animateEnabled = animateEnabled
                    )
                    NineTailsClockWidget(
                        settings = settings,
                        animateEnabled = animateEnabled
                    )
                }

                // Central Character Breathing Space — intentionally open so Naruto & Kurama dominate!
                Spacer(modifier = Modifier.weight(1f))

                // Lower Block: Chakra Orbit Arc + Compact Media Player
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChakraOrbitNav(
                        slots = orbitSlots,
                        shortcutsByType = byType,
                        appsByKey = appsByKey,
                        appsByPackage = appsByPackage,
                        animateEnabled = animateEnabled,
                        onOrbitClick = { slot ->
                            if (isPreview) onPreviewInteraction("Chakra Orbit · ${slot.displayTitle}")
                            else onOrbitClick(slot)
                        },
                        onOrbitLongClick = { slot ->
                            if (isPreview) onPreviewInteraction("Hold any orbit node to assign an app")
                            else onOrbitLongClick(slot)
                        },
                        onCenterDrawerClick = {
                            if (isPreview) onPreviewInteraction("Kurama seal opens App Drawer")
                            else onOpenDrawer()
                        }
                    )

                    if (settings.showMusicWidget) {
                        KuramaMediaWidget(
                            onOpenMusicApp = {
                                if (isPreview) onPreviewInteraction("Kurama media control preview")
                                else onOpenMusicApp()
                            },
                            animateEnabled = animateEnabled,
                            isPreview = isPreview
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        },
        bottomDock = { dockAlpha ->
            KuramaDockBar(
                shortcuts = dockShortcuts,
                installedAppsByPackage = appsByPackage,
                iconSize = settings.iconSizeScale.dpValue.dp,
                onLaunchShortcut = { shortcut ->
                    if (isPreview) onPreviewInteraction("Preview · ${shortcut.label}")
                    else onLaunchShortcut(shortcut)
                },
                onOpenDrawer = {
                    if (isPreview) onPreviewInteraction("Opens Kurama App Drawer")
                    else onOpenDrawer()
                },
                modifier = Modifier
                    .padding(horizontal = horizontalPad)
                    .graphicsLayer { alpha = dockAlpha }
            )
        }
    )
}
