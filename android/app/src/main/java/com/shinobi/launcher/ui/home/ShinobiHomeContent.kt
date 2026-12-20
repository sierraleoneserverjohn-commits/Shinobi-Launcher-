package com.shinobi.launcher.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.HomePageData
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.NarutoDatePortraitWidget
import com.shinobi.launcher.ui.components.PermanentHomeShortcutCard
import com.shinobi.launcher.ui.components.SageClockWidget
import com.shinobi.launcher.ui.components.SageDockBar
import com.shinobi.launcher.ui.components.SageModeAppIcon
import com.shinobi.launcher.ui.components.SageMusicWidget
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer
import com.shinobi.launcher.ui.components.TopStatusWidgetBar
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Active finger-tracking drag session used for reordering pinned apps,
 * dragging across home pages, removing by dropping on the bottom zone,
 * or dragging directly out of the App Drawer onto a chosen grid slot.
 */
data class HomeDragSession(
    val app: AppEntry?,
    val shortcut: HomePageShortcut,
    val sourcePageIndex: Int?,
    val currentRootPosition: Offset
) {
    val isFromDrawer: Boolean get() = sourcePageIndex == null
}

/**
 * SINGLE shared reusable Home Screen presentation composable.
 *
 * Rendered by:
 *  - [HomeScreen] (live default launcher with real apps, drag-and-drop & card assignment)
 *  - [ThemePreviewScreen] (safe interactive theme preview with demo assignments)
 *  - [ThemeDetailScreen] (scaled miniature Home Layout preview tile)
 *
 * Updating this composable automatically updates every preview across the app.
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
    pagerState: PagerState? = null,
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
    onPlaceAppAt: (AppEntry, pageIndex: Int, targetIndex: Int) -> Unit = { _, _, _ -> },
    onRemoveShortcut: (pageIndex: Int, shortcutKey: String) -> Unit = { _, _ -> },
    onExternalDropTargetChanged: (pageIndex: Int, targetIndex: Int) -> Unit = { _, _ -> },
    onPreviewInteraction: (String) -> Unit = {}
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val iconSize = settings.iconSizeScale.dpValue.dp
    val allowGlass = settings.performanceMode.allowGlassBlur

    val pages = remember(settings.homePages) {
        HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    }
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)

    val effectivePagerState = pagerState ?: rememberPagerState(
        initialPage = if (isPreview) 0 else safeDefaultIndex,
        pageCount = { pages.size }
    )
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val effectiveShortcuts = remember(shortcuts, isPreview, pack.themeId) {
        if (shortcuts.isNotEmpty()) shortcuts else demoPreviewShortcuts()
    }
    val byType = remember(effectiveShortcuts) {
        effectiveShortcuts.associateBy { it.type }
    }
    val appsByKey = remember(installedApps) {
        installedApps.associateBy { it.uniqueKey }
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

    val currentPageIndex = effectivePagerState.currentPage.coerceIn(0, pages.lastIndex)

    // Drag tracking state (internal home drags + external drawer drags share one overlay!)
    var internalDrag by remember { mutableStateOf<HomeDragSession?>(null) }
    val activeDrag = externalDragSession ?: internalDrag

    var containerWidthPx by remember { mutableIntStateOf(1080) }
    var containerRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var removeZoneBounds by remember { mutableStateOf<Rect?>(null) }
    val pageGridSlotRects = remember { mutableStateMapOf<Int, Map<Int, Rect>>() }
    val pageGridBounds = remember { mutableStateMapOf<Int, Rect>() }

    // Keep track of hovered slot on the currently visible page while dragging.
    val isOverRemoveZone = remember(activeDrag?.currentRootPosition, removeZoneBounds) {
        val drag = activeDrag
        val bounds = removeZoneBounds
        drag != null && !drag.isFromDrawer && bounds != null && bounds.contains(drag.currentRootPosition)
    }

    val hoveredTargetIndex = remember(
        activeDrag?.currentRootPosition,
        currentPageIndex,
        pageGridSlotRects[currentPageIndex],
        pageGridBounds[currentPageIndex],
        pages
    ) {
        val drag = activeDrag ?: return@remember null
        if (currentPageIndex == 0 || isOverRemoveZone) return@remember null
        val rects = pageGridSlotRects[currentPageIndex].orEmpty()
        val match = rects.entries.firstOrNull { (_, rect) -> rect.contains(drag.currentRootPosition) }
        if (match != null) {
            match.key
        } else {
            val gridRect = pageGridBounds[currentPageIndex]
            if (gridRect != null && gridRect.contains(drag.currentRootPosition)) {
                pages.getOrNull(currentPageIndex)?.shortcuts?.size ?: 0
            } else {
                null
            }
        }
    }

    // Edge-hover auto-paging when dragging near left/right screen borders.
    val edgeThresholdPx = with(density) { 42.dp.toPx() }
    val edgeDirection = remember(activeDrag?.currentRootPosition, containerWidthPx, currentPageIndex, pages.size) {
        val drag = activeDrag ?: return@remember 0
        val localX = drag.currentRootPosition.x - containerRootTopLeft.x
        when {
            localX < edgeThresholdPx && currentPageIndex > 0 -> -1
            localX > (containerWidthPx - edgeThresholdPx) && currentPageIndex < pages.lastIndex -> 1
            else -> 0
        }
    }

    LaunchedEffect(edgeDirection, activeDrag != null, currentPageIndex) {
        if (activeDrag != null && edgeDirection != 0 && !isPreview) {
            delay(600L)
            val targetPage = (currentPageIndex + edgeDirection).coerceIn(0, pages.lastIndex)
            if (targetPage != currentPageIndex) {
                effectivePagerState.animateScrollToPage(targetPage)
            }
        }
    }

    LaunchedEffect(externalDragSession != null, currentPageIndex, hoveredTargetIndex, pages) {
        if (externalDragSession != null) {
            val destIdx = hoveredTargetIndex ?: (pages.getOrNull(currentPageIndex)?.shortcuts?.size ?: 0)
            onExternalDropTargetChanged(currentPageIndex, destIdx)
        }
    }

    // Also allow finalizing an external drawer drop when HomeScreen notifies us via position release.
    fun finishDrag(drag: HomeDragSession) {
        if (isOverRemoveZone && !drag.isFromDrawer && drag.sourcePageIndex != null) {
            onRemoveShortcut(drag.sourcePageIndex, drag.shortcut.uniqueKey)
        } else if (currentPageIndex > 0) {
            val destPage = pages.getOrNull(currentPageIndex)
            val targetIndex = hoveredTargetIndex ?: (destPage?.shortcuts?.size ?: 0)
            if (drag.isFromDrawer) {
                if (drag.app != null) {
                    onPlaceAppAt(drag.app, currentPageIndex, targetIndex)
                }
            } else if (drag.sourcePageIndex != null) {
                if (drag.sourcePageIndex == currentPageIndex) {
                    val fromIdx = destPage?.shortcuts?.indexOfFirst { it.uniqueKey == drag.shortcut.uniqueKey } ?: -1
                    if (fromIdx >= 0 && targetIndex in (destPage?.shortcuts?.indices ?: IntRange.EMPTY) && fromIdx != targetIndex) {
                        onReorderShortcutOnPage(currentPageIndex, fromIdx, targetIndex)
                    }
                } else {
                    onMoveShortcutBetweenPagesAt(
                        drag.sourcePageIndex,
                        drag.shortcut.uniqueKey,
                        currentPageIndex,
                        targetIndex
                    )
                }
            }
        }
        internalDrag = null
        onInternalDragChange?.invoke(null)
    }

    // Expose drop resolution helper cleanly for external drawer drag sessions?
    // Handled via internal snapshot passed back by parent when needed (see resolveDrawerDrop helper below).

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerWidthPx = coords.size.width.coerceAtLeast(1)
                containerRootTopLeft = coords.positionInRoot()
            }
    ) {
        // 1. Full-screen Naruto Sage Mode wallpaper with subtle parallax drift when swiping pages
        val wallpaperParallaxPx = if (
            !isMiniPreview &&
            settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT &&
            pages.size > 1
        ) {
            val progress = (effectivePagerState.currentPage + effectivePagerState.currentPageOffsetFraction) /
                (pages.size - 1).coerceAtLeast(1)
            (0.5f - progress) * 28f
        } else {
            0f
        }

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

        // 2. Subtle chakra ambient motes respecting Battery Saver & animation intensity
        ChakraParticleLayer(
            intensity = settings.animationIntensity,
            enabled = settings.performanceMode.allowAmbientParticles && contentVisible && !isMiniPreview
        )

        // 3. Shared Home Layout: Top bar (NO Control Centre buttons!) + Pager + Indicator + Dock
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = if (contentVisible) 1f else 0f
                }
                .then(
                    if (isMiniPreview) {
                        Modifier.padding(top = 18.dp, bottom = 12.dp)
                    } else {
                        Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(top = 8.dp, bottom = 8.dp)
                    }
                )
        ) {
            // Minimal header: Date + Chakra Reserve (NO slider/tune button, NO custom Control Centre trigger)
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

            // Swipeable HorizontalPager (page 0 is identical across Home, ThemePreview, and ThemeDetail)
            HorizontalPager(
                state = effectivePagerState,
                userScrollEnabled = !isMiniPreview && activeDrag == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = if (isMiniPreview) 0 else 1
            ) { pageIndex ->
                val pageData = pages[pageIndex]
                val pageOffset = ((effectivePagerState.currentPage - pageIndex) + effectivePagerState.currentPageOffsetFraction)
                    .coerceIn(-1f, 1f)
                val absOffset = abs(pageOffset)

                val transitionModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        when (settings.pageTransitionStyle) {
                            PageTransitionStyle.SMOOTH_SLIDE -> alpha = 1f
                            PageTransitionStyle.DEPTH_FADE -> {
                                val scale = lerpFloat(1f, 0.90f, absOffset)
                                scaleX = scale
                                scaleY = scale
                                alpha = lerpFloat(1f, 0.45f, absOffset)
                            }
                            PageTransitionStyle.PARALLAX_DRIFT -> {
                                translationX = pageOffset * 42f
                                alpha = lerpFloat(1f, 0.72f, absOffset)
                            }
                            PageTransitionStyle.SNAP_CLEAN -> alpha = 1f
                        }
                    }

                Box(modifier = transitionModifier) {
                    if (pageIndex == 0) {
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
                    } else {
                        CustomAppsHomePage(
                            pageData = pageData,
                            pageIndex = pageIndex,
                            gridColumns = settings.homeGridColumns,
                            gridRows = settings.homeGridRows,
                            gridSpacing = settings.gridSpacingScale,
                            appsByKey = appsByKey,
                            iconSize = iconSize,
                            allowGlass = allowGlass,
                            isDefaultPage = pageIndex == safeDefaultIndex,
                            isPreview = isPreview,
                            activeDragKey = activeDrag?.takeIf { it.sourcePageIndex == pageIndex }?.shortcut?.uniqueKey,
                            hoveredSlotIndex = if (currentPageIndex == pageIndex) hoveredTargetIndex else null,
                            onGridBoundsUpdated = { rect -> pageGridBounds[pageIndex] = rect },
                            onSlotRectUpdated = { idx, rect ->
                                val currentMap = pageGridSlotRects[pageIndex]?.toMutableMap() ?: mutableMapOf()
                                currentMap[idx] = rect
                                pageGridSlotRects[pageIndex] = currentMap
                            },
                            onOpenDrawer = {
                                if (isPreview) onPreviewInteraction("App Drawer preview")
                                else onOpenDrawer(false)
                            },
                            onLaunchApp = { app ->
                                if (isPreview) {
                                    onPreviewInteraction("Preview mode · ${app.label}")
                                    false
                                } else {
                                    onLaunchApp(app)
                                }
                            },
                            onStartShortcutDrag = { shortcut, app, startRoot ->
                                if (!isPreview) {
                                    val session = HomeDragSession(
                                        app = app,
                                        shortcut = shortcut,
                                        sourcePageIndex = pageIndex,
                                        currentRootPosition = startRoot
                                    )
                                    internalDrag = session
                                    onInternalDragChange?.invoke(session)
                                }
                            },
                            onMoveShortcutDrag = { rootPoint ->
                                val cur = internalDrag ?: return@CustomAppsHomePage
                                val next = cur.copy(currentRootPosition = rootPoint)
                                internalDrag = next
                                onInternalDragChange?.invoke(next)
                            },
                            onEndShortcutDrag = {
                                internalDrag?.let(::finishDrag)
                            },
                            onCancelShortcutDrag = {
                                internalDrag = null
                                onInternalDragChange?.invoke(null)
                            },
                            onMissingAppClick = { shortcut ->
                                if (!isPreview) onRemoveShortcut(pageIndex, shortcut.uniqueKey)
                            }
                        )
                    }
                }
            }

            // Sleek toggleable page indicator bar
            if (settings.showPageIndicator && pages.size > 1) {
                HomePageIndicator(
                    pageCount = pages.size,
                    currentPage = currentPageIndex,
                    defaultPageIndex = safeDefaultIndex,
                    onSelectPage = { idx ->
                        if (!isMiniPreview) {
                            scope.launch { effectivePagerState.animateScrollToPage(idx) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 6.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Bottom area swaps cleanly to a Remove drop zone while dragging a pinned home shortcut
            Box(modifier = Modifier.fillMaxWidth()) {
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
                        .graphicsLayer {
                            alpha = if (activeDrag != null && !activeDrag.isFromDrawer) 0.20f else 1f
                        }
                )

                // Drop-to-remove zone shown only when dragging a pinned home shortcut
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeDrag != null && !activeDrag.isFromDrawer,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .onGloballyPositioned { coords ->
                                removeZoneBounds = coords.boundsInRoot()
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isOverRemoveZone) {
                            Color(0xFFB33224).copy(alpha = 0.92f)
                        } else {
                            Color(0xFF281314).copy(alpha = 0.88f)
                        },
                        border = BorderStroke(
                            width = if (isOverRemoveZone) 1.5.dp else 1.dp,
                            color = if (isOverRemoveZone) Color(0xFFFFD0B0) else palette.primaryAccent.copy(alpha = 0.65f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_delete_outline),
                                contentDescription = "Remove from Home",
                                tint = if (isOverRemoveZone) Color.White else Color(0xFFFFB285),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOverRemoveZone) "Release to remove from Home" else "Drag here to remove from Home",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Edge-page drag indicators while dragging across pages
        if (activeDrag != null && pages.size > 1 && !isMiniPreview) {
            if (currentPageIndex > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(26.dp)
                        .height(140.dp)
                        .background(
                            Brush.horizontalGradient(
                                0.0f to palette.secondaryAccent.copy(alpha = if (edgeDirection < 0) 0.42f else 0.14f),
                                1.0f to Color.Transparent
                            )
                        )
                )
            }
            if (currentPageIndex < pages.lastIndex) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(26.dp)
                        .height(140.dp)
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                1.0f to palette.secondaryAccent.copy(alpha = if (edgeDirection > 0) 0.42f else 0.14f)
                            )
                        )
                )
            }
        }

        // Subtle banner while dragging an app from the drawer onto page 0 (guides user to swipe right to Apps page)
        AnimatedVisibility(
            visible = activeDrag != null && activeDrag.isFromDrawer && currentPageIndex == 0 && !isMiniPreview,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 56.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF151822).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "Move to the right edge to place on an Apps page",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.secondaryAccent,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        // Floating dragged icon following the finger with lift shadow & golden aura ring
        if (activeDrag != null && !isMiniPreview) {
            val liftSize = iconSize * 1.12f
            val halfPx = with(density) { (liftSize / 2).toPx() }
            val localX = activeDrag.currentRootPosition.x - containerRootTopLeft.x - halfPx
            val localY = activeDrag.currentRootPosition.y - containerRootTopLeft.y - halfPx * 1.25f

            Box(
                modifier = Modifier
                    .offset { IntOffset(localX.roundToInt(), localY.roundToInt()) }
                    .graphicsLayer {
                        scaleX = 1.10f
                        scaleY = 1.10f
                        shadowElevation = 18f
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = 1.5.dp,
                        color = palette.secondaryAccent.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(3.dp)
            ) {
                SageModeAppIcon(
                    icon = activeDrag.app?.icon,
                    label = activeDrag.app?.label ?: activeDrag.shortcut.label,
                    size = liftSize,
                    isIsolatedGlyph = activeDrag.app?.iconIsIsolatedGlyph ?: false,
                    elevatedFrame = true
                )
            }
        }
    }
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
        // Upper center: Large cinematic clock + clean search bar (NO Controls pill) + Naruto Date Portrait widget
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SageClockWidget(settings = settings)

            Spacer(modifier = Modifier.height(10.dp))

            // Clean search bar — NO Control Centre pill inside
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

            // Compact Naruto Sage Mode circular portrait + live local date widget
            NarutoDatePortraitWidget(
                allowTransparency = allowGlass,
                onClick = onPortraitClick
            )
        }

        // Lower block: Media controls + 4 permanent customizable shortcut cards (2x2)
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

@Composable
private fun CustomAppsHomePage(
    pageData: HomePageData,
    pageIndex: Int,
    gridColumns: Int,
    gridRows: Int,
    gridSpacing: GridSpacingScale,
    appsByKey: Map<String, AppEntry>,
    iconSize: Dp,
    allowGlass: Boolean,
    isDefaultPage: Boolean,
    isPreview: Boolean,
    activeDragKey: String?,
    hoveredSlotIndex: Int?,
    onGridBoundsUpdated: (Rect) -> Unit,
    onSlotRectUpdated: (Int, Rect) -> Unit,
    onOpenDrawer: () -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onStartShortcutDrag: (HomePageShortcut, AppEntry?, Offset) -> Unit,
    onMoveShortcutDrag: (Offset) -> Unit,
    onEndShortcutDrag: () -> Unit,
    onCancelShortcutDrag: () -> Unit,
    onMissingAppClick: (HomePageShortcut) -> Unit
) {
    val palette = LocalShinobiThemePack.current.palette
    val safeCols = HomeLayoutLogic.clampGridColumns(gridColumns)
    val capacity = safeCols * HomeLayoutLogic.clampGridRows(gridRows)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Page header badge
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            allowTransparency = allowGlass
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isDefaultPage) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_home),
                            contentDescription = "Default home page",
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = pageData.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = "${pageData.shortcuts.size}/$capacity apps",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
            }
        }

        if (pageData.shortcuts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { onGridBoundsUpdated(it.boundsInRoot()) },
                contentAlignment = Alignment.Center
            ) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    cornerRadius = 22.dp,
                    allowTransparency = allowGlass
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.primaryAccent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.55f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_add),
                                    contentDescription = null,
                                    tint = palette.secondaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = "This page is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Hold & drag any app out of the App Drawer to place it onto \"${pageData.title}\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = onOpenDrawer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.65f))
                        ) {
                            Text("Open App Drawer", color = palette.secondaryAccent)
                        }
                    }
                }
            }
        } else {
            val visibleShortcuts = pageData.shortcuts.take(capacity)
            val rows = remember(visibleShortcuts, safeCols) {
                visibleShortcuts.chunked(safeCols)
            }

            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { onGridBoundsUpdated(it.boundsInRoot()) },
                cornerRadius = 22.dp,
                allowTransparency = allowGlass
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState(), enabled = activeDragKey == null)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(gridSpacing.verticalDp.dp)
                ) {
                    rows.forEachIndexed { rowIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing.horizontalDp.dp)
                        ) {
                            for (colIdx in 0 until safeCols) {
                                val slotIdx = rowIdx * safeCols + colIdx
                                val shortcut = rowItems.getOrNull(colIdx)
                                if (shortcut != null) {
                                    val app = appsByKey[shortcut.uniqueKey]
                                    val isDraggingThis = activeDragKey == shortcut.uniqueKey
                                    val isHovered = hoveredSlotIndex == slotIdx && !isDraggingThis

                                    DraggablePinnedShortcutTile(
                                        shortcut = shortcut,
                                        app = app,
                                        iconSize = iconSize,
                                        isDragging = isDraggingThis,
                                        isDropHighlighted = isHovered,
                                        dragEnabled = !isPreview,
                                        onPositioned = { rect -> onSlotRectUpdated(slotIdx, rect) },
                                        onClick = {
                                            if (app != null) onLaunchApp(app)
                                            else onMissingAppClick(shortcut)
                                        },
                                        onDragStart = { startRoot ->
                                            onStartShortcutDrag(shortcut, app, startRoot)
                                        },
                                        onDragMove = onMoveShortcutDrag,
                                        onDragEnd = onEndShortcutDrag,
                                        onDragCancel = onCancelShortcutDrag,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggablePinnedShortcutTile(
    shortcut: HomePageShortcut,
    app: AppEntry?,
    iconSize: Dp,
    isDragging: Boolean,
    isDropHighlighted: Boolean,
    dragEnabled: Boolean,
    onPositioned: (Rect) -> Unit,
    onClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette
    var tileRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var lastDragPoint by remember { mutableStateOf(Offset.Zero) }
    val latestRootTopLeft by rememberUpdatedState(tileRootTopLeft)
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDragMove by rememberUpdatedState(onDragMove)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val latestOnDragCancel by rememberUpdatedState(onDragCancel)

    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .onGloballyPositioned { coords ->
                tileRootTopLeft = coords.positionInRoot()
                onPositioned(coords.boundsInRoot())
            }
            .clip(shape)
            .background(
                if (isDropHighlighted) palette.secondaryAccent.copy(alpha = 0.16f)
                else Color.Transparent
            )
            .then(
                if (isDropHighlighted) {
                    Modifier.border(
                        width = 1.4.dp,
                        color = palette.secondaryAccent.copy(alpha = 0.85f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .graphicsLayer {
                alpha = if (isDragging) 0.22f else 1f
            }
            .clickable(onClick = onClick)
            .then(
                if (dragEnabled) {
                    Modifier.pointerInput(shortcut.uniqueKey) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { localOffset ->
                                val startRoot = latestRootTopLeft + localOffset
                                lastDragPoint = startRoot
                                latestOnDragStart(startRoot)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                lastDragPoint += dragAmount
                                latestOnDragMove(lastDragPoint)
                            },
                            onDragEnd = { latestOnDragEnd() },
                            onDragCancel = { latestOnDragCancel() }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 6.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SageModeAppIcon(
            icon = app?.icon,
            label = app?.label ?: shortcut.label,
            size = iconSize,
            isIsolatedGlyph = app?.iconIsIsolatedGlyph ?: false,
            elevatedFrame = true
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = app?.label ?: shortcut.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                lineHeight = 13.sp
            ),
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomePageIndicator(
    pageCount: Int,
    currentPage: Int,
    defaultPageIndex: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { idx ->
            val active = idx == currentPage
            val isDefault = idx == defaultPageIndex
            val width by animateDpAsState(
                targetValue = if (active) 22.dp else 7.dp,
                label = "indicator_width"
            )
            Surface(
                modifier = Modifier
                    .height(7.dp)
                    .width(width)
                    .clip(CircleShape)
                    .clickable { onSelectPage(idx) },
                shape = CircleShape,
                color = when {
                    active -> palette.primaryAccent
                    isDefault -> palette.secondaryAccent.copy(alpha = 0.7f)
                    else -> palette.textMuted.copy(alpha = 0.45f)
                },
                border = if (isDefault && !active) {
                    BorderStroke(1.dp, palette.secondaryAccent)
                } else {
                    null
                }
            ) {}
        }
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

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}
