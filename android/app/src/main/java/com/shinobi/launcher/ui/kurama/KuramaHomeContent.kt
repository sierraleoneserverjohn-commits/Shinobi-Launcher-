package com.shinobi.launcher.ui.kurama

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.OrbitSlotConfig
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack

/**
 * Shared KURAMA EDITION Home Screen composable.
 *
 * Completely different vertical cinematic composition from Sage Mode:
 *  - TOP (0..22%): Kurama Status Bar (compact date + fiery Chakra Reserve) + Nine-Tails Clock
 *  - CENTER (22..56%): UNOBSTRUCTED Naruto & Kurama key artwork (faces stay 100% clear!)
 *  - LOWER (56..100%): Chakra Orbit arc navigation + compact Kurama Media Player + Crimson/Gold Dock
 *
 * Reused identically by HomeScreen, ThemePreviewScreen, and ThemeDetailScreen miniature preview.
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
    onLaunchShortcut: (ResolvedShortcut) -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenMusicApp: () -> Unit = {},
    onOrbitClick: (OrbitSlotConfig) -> Unit = {},
    onOrbitLongClick: (OrbitSlotConfig) -> Unit = {},
    onPreviewInteraction: (String) -> Unit = {}
) {
    val pack = LocalShinobiThemePack.current
    val animateEnabled = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview
    val orbitSlots = remember(settings.kuramaOrbitSlots) {
        HomeLayoutLogic.normalizeOrbitSlots(settings.kuramaOrbitSlots)
    }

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

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Atmospheric Naruto & Kurama volcanic backdrop with embers & lighting pulse
        KuramaBackdropLayer(
            assetPath = pack.assets.homeWallpaperAssetPath,
            fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
            customWallpaperUri = if (isPreview) null else settings.customWallpaperUri,
            animationIntensity = settings.animationIntensity,
            animateEnabled = animateEnabled
        )

        // 2. Vertical cinematic composition keeping central Naruto/Kurama faces clear
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (contentVisible) 1f else 0f }
                .then(
                    if (isMiniPreview) {
                        Modifier.padding(top = 16.dp, bottom = 10.dp, start = 12.dp, end = 12.dp)
                    } else {
                        Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    }
                ),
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

            // Lower Block: Chakra Orbit Arc + Compact Media Player + Sleek Crimson-Gold Dock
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
                    }
                )
            }
        }
    }
}
