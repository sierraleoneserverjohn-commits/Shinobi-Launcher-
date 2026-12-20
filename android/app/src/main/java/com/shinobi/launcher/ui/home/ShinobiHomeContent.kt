package com.shinobi.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.components.NarutoDatePortraitWidget
import com.shinobi.launcher.ui.components.PermanentHomeShortcutCard
import com.shinobi.launcher.ui.components.SageClockWidget
import com.shinobi.launcher.ui.components.SageDockBar
import com.shinobi.launcher.ui.components.SageMusicWidget
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer
import com.shinobi.launcher.ui.components.TopStatusWidgetBar

/**
 * SINGLE shared reusable Sage Mode & standard-theme Home Screen presentation composable
 * powered by [UniversalHomeWorkspace].
 *
 * Rendered by:
 *  - [HomeScreen] (live default launcher with real apps, drag-and-drop & card assignment)
 *  - [ThemePreviewScreen] (safe interactive theme preview with demo assignments)
 *  - [ThemeDetailScreen] (scaled miniature Home Layout preview tile)
 */
@Composable
fun ShinobiHomeContent(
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
    onOpenDrawer: (autoFocusSearch: Boolean) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenThemeGallery: () -> Unit = {},
    onCardClick: (HomeCardSlotConfig) -> Unit = {},
    onCardLongClick: (HomeCardSlotConfig) -> Unit = {},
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
    val iconSize = settings.iconSizeScale.dpValue.dp
    val allowGlass = settings.performanceMode.allowGlassBlur

    val pages = remember(settings.homePages, settings.defaultHomePageIndex) {
        HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    }
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)
    val effectiveWorkspaceState = workspaceState ?: rememberHomeWorkspaceState(
        pages = pages,
        defaultPageIndex = safeDefaultIndex,
        isMiniPreview = isMiniPreview
    )

    val effectiveShortcuts = remember(shortcuts, isPreview, pack.themeId) {
        if (shortcuts.isNotEmpty()) shortcuts else demoPreviewShortcuts()
    }
    val byType = remember(effectiveShortcuts) {
        effectiveShortcuts.associateBy { it.type }
    }
    val appsByPackage = remember(installedApps) {
        installedApps.associateBy { it.packageName }
    }
    val cardSlots = remember(settings.homeCardSlots) {
        HomeLayoutLogic.normalizeCardSlots(settings.homeCardSlots)
    }

    val leftDockShortcuts = remember(byType) {
        listOfNotNull(byType[HomeShortcutType.PHONE], byType[HomeShortcutType.MESSAGES])
    }
    val rightDockShortcuts = remember(byType) {
        listOfNotNull(byType[HomeShortcutType.CAMERA], byType[HomeShortcutType.BROWSER])
    }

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
            else onOpenDrawer(false)
        },
        onReorderShortcutOnPage = onReorderShortcutOnPage,
        onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
        onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
        onPlaceAppAt = onPlaceAppAt,
        onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
        onRemoveShortcut = onRemoveShortcut,
        onMissingShortcutClick = onMissingShortcutClick,
        onExternalDropTargetChanged = onExternalDropTargetChanged,
        backgroundLayer = { wallpaperParallaxPx ->
            ThemeWallpaperLayer(
                assetPath = pack.assets.homeWallpaperAssetPath,
                fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = if (isPreview) null else settings.customWallpaperUri,
                modifier = Modifier.graphicsLayer {
                    translationX = wallpaperParallaxPx
                    scaleX = if (!isMiniPreview && settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT) 1.06f else 1f
                    scaleY = if (!isMiniPreview && settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT) 1.06f else 1f
                }
            )
            ChakraParticleLayer(
                intensity = settings.animationIntensity,
                enabled = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview
            )
        },
        topHeader = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                TopStatusWidgetBar(
                    settings = settings,
                    deviceStatus = deviceStatus
                )
            }
        },
        pageZeroContent = {
            SageHeroHomePage(
                settings = settings,
                cardSlots = cardSlots,
                byType = byType,
                allowGlass = allowGlass,
                animateArtwork = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview,
                isPreview = isPreview,
                onOpenSearch = {
                    if (isPreview) onPreviewInteraction("Search opens live App Drawer")
                    else onOpenDrawer(true)
                },
                onPortraitClick = {
                    if (isPreview) onPreviewInteraction("${pack.characterName} · ${pack.transformationName}")
                    else onOpenThemeGallery()
                },
                onOpenMusicApp = {
                    if (isPreview) {
                        onPreviewInteraction("Music player control preview")
                    } else {
                        val music = byType[HomeShortcutType.MUSIC]
                        if (music != null) onLaunchShortcut(music)
                    }
                },
                onCardClick = { slot ->
                    if (isPreview) {
                        onPreviewInteraction("${slot.displayTitle} card preview")
                    } else {
                        onCardClick(slot)
                    }
                },
                onCardLongClick = { slot ->
                    if (isPreview) {
                        onPreviewInteraction("Hold any card on Home to assign an installed app")
                    } else {
                        onCardLongClick(slot)
                    }
                }
            )
        },
        bottomDock = { dockAlpha ->
            SageDockBar(
                leftShortcuts = leftDockShortcuts,
                rightShortcuts = rightDockShortcuts,
                iconSize = iconSize,
                dockStyle = settings.dockStyle,
                animationIntensity = settings.animationIntensity,
                allowTransparency = allowGlass,
                animateRasengan = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview,
                onLaunchShortcut = { shortcut ->
                    if (isPreview) onPreviewInteraction("Preview · ${shortcut.label}")
                    else onLaunchShortcut(shortcut)
                },
                onOpenDrawer = {
                    if (isPreview) onPreviewInteraction("Rasengan opens App Drawer")
                    else onOpenDrawer(false)
                },
                installedAppsByPackage = appsByPackage,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .graphicsLayer { alpha = dockAlpha }
            )
        }
    )
}

@Composable
private fun SageHeroHomePage(
    settings: LauncherSettings,
    cardSlots: List<HomeCardSlotConfig>,
    byType: Map<HomeShortcutType, ResolvedShortcut>,
    allowGlass: Boolean,
    animateArtwork: Boolean,
    isPreview: Boolean,
    onOpenSearch: () -> Unit,
    onPortraitClick: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onCardClick: (HomeCardSlotConfig) -> Unit,
    onCardLongClick: (HomeCardSlotConfig) -> Unit
) {
    val palette = LocalShinobiThemePack.current.palette

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SageClockWidget(settings = settings)

            Spacer(modifier = Modifier.height(10.dp))

            val searchShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(Color(0xFF141720).copy(alpha = if (allowGlass) 0.78f else 0.94f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            0.0f to palette.secondaryAccent.copy(alpha = 0.36f),
                            0.6f to palette.borderHairline.copy(alpha = 0.22f),
                            1.0f to palette.primaryAccent.copy(alpha = 0.30f)
                        ),
                        shape = searchShape
                    )
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_search),
                    contentDescription = "Search installed apps",
                    tint = palette.secondaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Search apps & tools...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            NarutoDatePortraitWidget(
                allowTransparency = allowGlass,
                onClick = onPortraitClick
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (settings.showMusicWidget) {
                SageMusicWidget(
                    allowTransparency = allowGlass,
                    isPreview = isPreview,
                    onOpenMusicApp = onOpenMusicApp
                )
            }

            val topRow = cardSlots.take(2)
            val bottomRow = cardSlots.drop(2).take(2)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topRow.forEach { slot ->
                    PermanentHomeShortcutCard(
                        config = slot,
                        subtitle = resolveCardSubtitle(slot, byType, isPreview),
                        animateArtwork = animateArtwork,
                        allowTransparency = allowGlass,
                        onClick = { onCardClick(slot) },
                        onLongClick = { onCardLongClick(slot) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bottomRow.forEach { slot ->
                    PermanentHomeShortcutCard(
                        config = slot,
                        subtitle = resolveCardSubtitle(slot, byType, isPreview),
                        animateArtwork = animateArtwork,
                        allowTransparency = allowGlass,
                        onClick = { onCardClick(slot) },
                        onLongClick = { onCardLongClick(slot) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun resolveCardSubtitle(
    slot: HomeCardSlotConfig,
    byType: Map<HomeShortcutType, ResolvedShortcut>,
    isPreview: Boolean
): String {
    if (isPreview) {
        return when (slot.slotId) {
            HomeCardSlotId.RASENGAN -> "Hold to assign"
            HomeCardSlotId.GALLERY -> "Photos & art"
            HomeCardSlotId.MUSIC -> "Audio & rhythm"
            HomeCardSlotId.CUSTOMIZE -> "Pages & style"
        }
    }
    if (slot.isCustomAssigned) {
        return "Hold to reassign"
    }
    return when (slot.slotId) {
        HomeCardSlotId.RASENGAN -> "Tap for Apps · Hold"
        HomeCardSlotId.GALLERY -> if (byType[HomeShortcutType.GALLERY]?.isAvailable == true) "Photos & art" else "Hold to assign"
        HomeCardSlotId.MUSIC -> if (byType[HomeShortcutType.MUSIC]?.isAvailable == true) "Audio & rhythm" else "Hold to assign"
        HomeCardSlotId.CUSTOMIZE -> "Pages & style"
    }
}

private fun demoPreviewShortcuts(): List<ResolvedShortcut> = listOf(
    ResolvedShortcut(HomeShortcutType.PHONE, "Phone", null, null, true),
    ResolvedShortcut(HomeShortcutType.MESSAGES, "Messages", null, null, true),
    ResolvedShortcut(HomeShortcutType.CAMERA, "Camera", null, null, true),
    ResolvedShortcut(HomeShortcutType.BROWSER, "Browser", null, null, true),
    ResolvedShortcut(HomeShortcutType.GALLERY, "Gallery", null, null, true),
    ResolvedShortcut(HomeShortcutType.MUSIC, "Music", null, null, true),
    ResolvedShortcut(HomeShortcutType.SETTINGS, "Settings", null, null, true)
)
