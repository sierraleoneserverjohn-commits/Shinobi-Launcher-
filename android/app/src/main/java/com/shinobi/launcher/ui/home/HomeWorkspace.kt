package com.shinobi.launcher.ui.home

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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.core.model.HomePageData
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.SageModeAppIcon
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Active finger-tracking drag session used for reordering pinned apps,
 * dragging across home pages, dragging beyond the last page to auto-create
 * a new page, removing via the bottom drop zone, or dragging out of the App Drawer.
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
 * Tracks the currently targeted drop destination while dragging on Home.
 */
data class HomeDropTargetSnapshot(
    val pageIndex: Int = 1,
    val targetIndex: Int = 0,
    val isOverflowNewPage: Boolean = false
)

/**
 * Shared multi-page workspace & transient overflow-page state controller
 * reused across Sage Mode, Kurama Edition, and all future theme layouts.
 */
@Stable
class HomeWorkspaceState internal constructor(
    persistedPages: List<HomePageData>,
    defaultPageIndex: Int,
    pagerStateProvider: (() -> PagerState)? = null
) {
    var persistedPages by mutableStateOf(persistedPages)
        internal set
    var defaultPageIndex by mutableIntStateOf(defaultPageIndex)
        internal set
    var pendingOverflowPage by mutableStateOf<HomePageData?>(null)
        internal set
    var internalDrag by mutableStateOf<HomeDragSession?>(null)
        internal set
    var latestDropTarget by mutableStateOf(HomeDropTargetSnapshot())
        internal set

    val displayedPages: List<HomePageData> by derivedStateOf {
        val overflow = pendingOverflowPage
        if (overflow != null && this.persistedPages.size < HomeLayoutLogic.MAX_PAGES) {
            this.persistedPages + overflow
        } else {
            this.persistedPages
        }
    }

    internal var backingPagerState: PagerState? = pagerStateProvider?.invoke()

    val pagerState: PagerState
        get() = backingPagerState ?: error("HomeWorkspaceState.pagerState accessed before composition")

    fun createPendingOverflowPage(): Boolean {
        if (pendingOverflowPage != null || persistedPages.size >= HomeLayoutLogic.MAX_PAGES) {
            return false
        }
        val nextNum = persistedPages.size + 1
        pendingOverflowPage = HomePageData(
            id = "transient_overflow_$nextNum",
            title = "Page $nextNum",
            shortcuts = emptyList()
        )
        return true
    }

    fun clearPendingOverflowPage() {
        pendingOverflowPage = null
    }
}

@Composable
fun rememberHomeWorkspaceState(
    pages: List<HomePageData>,
    defaultPageIndex: Int,
    isMiniPreview: Boolean = false
): HomeWorkspaceState {
    val normalized = remember(pages, defaultPageIndex) {
        HomeLayoutLogic.normalize(pages, defaultPageIndex)
    }
    val safePages = normalized.first
    val safeDefault = normalized.second

    val state = remember {
        HomeWorkspaceState(
            persistedPages = safePages,
            defaultPageIndex = safeDefault
        )
    }
    state.persistedPages = safePages
    state.defaultPageIndex = safeDefault

    val pagerState = rememberPagerState(
        initialPage = if (isMiniPreview) 0 else safeDefault,
        pageCount = { state.displayedPages.size }
    )
    state.backingPagerState = pagerState

    LaunchedEffect(state.displayedPages.size) {
        if (pagerState.currentPage >= state.displayedPages.size) {
            pagerState.scrollToPage(state.displayedPages.lastIndex.coerceAtLeast(0))
        }
    }

    return state
}

/**
 * Single universal, theme-independent multi-page + drag-and-drop workspace shell.
 *
 * Every theme (Sage Mode, Kurama Edition, and future themes) renders its unique Page 0 hero,
 * atmospheric backdrop layer, and bottom dock inside this shared engine so multi-page swiping,
 * long-press dragging, reordering, cross-page moves, edge-triggered page switching,
 * drag-beyond-last-page creation, drawer-to-home drops, and DataStore persistence behave identically.
 */
@Composable
fun UniversalHomeWorkspace(
    workspaceState: HomeWorkspaceState,
    settings: LauncherSettings,
    installedApps: List<AppEntry>,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false,
    isMiniPreview: Boolean = false,
    contentVisible: Boolean = true,
    externalDragSession: HomeDragSession? = null,
    onInternalDragChange: ((HomeDragSession?) -> Unit)? = null,
    onLaunchApp: (AppEntry) -> Boolean = { false },
    onOpenDrawer: () -> Unit = {},
    onReorderShortcutOnPage: (pageIndex: Int, fromIndex: Int, toIndex: Int) -> Unit = { _, _, _ -> },
    onMoveShortcutBetweenPagesAt: (fromPage: Int, key: String, toPage: Int, targetIndex: Int) -> Unit = { _, _, _, _ -> },
    onCreatePageAndMoveShortcut: (fromPage: Int, key: String) -> Unit = { _, _ -> },
    onPlaceAppAt: (AppEntry, pageIndex: Int, targetIndex: Int) -> Unit = { _, _, _ -> },
    onCreatePageAndPlaceApp: (AppEntry) -> Unit = {},
    onRemoveShortcut: (pageIndex: Int, shortcutKey: String) -> Unit = { _, _ -> },
    onMissingShortcutClick: (pageIndex: Int, HomePageShortcut) -> Unit = { _, _ -> },
    onExternalDropTargetChanged: (HomeDropTargetSnapshot) -> Unit = {},
    backgroundLayer: @Composable (wallpaperParallaxPx: Float) -> Unit,
    topHeader: (@Composable () -> Unit)? = null,
    pageZeroContent: @Composable () -> Unit,
    bottomDock: @Composable (dockAlpha: Float) -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val iconSize = settings.iconSizeScale.dpValue.dp
    val allowGlass = settings.performanceMode.allowGlassBlur

    val persistedPages = workspaceState.persistedPages
    val displayedPages = workspaceState.displayedPages
    val safeDefaultIndex = workspaceState.defaultPageIndex
    val pagerState = workspaceState.pagerState
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val appsByKey = remember(installedApps) {
        installedApps.associateBy { it.uniqueKey }
    }
    val appsByPackage = remember(installedApps) {
        installedApps.associateBy { it.packageName }
    }

    val currentPageIndex = pagerState.currentPage.coerceIn(0, displayedPages.lastIndex)
    val activeDrag = externalDragSession ?: workspaceState.internalDrag

    var containerWidthPx by remember { mutableIntStateOf(1080) }
    var containerRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var removeZoneBounds by remember { mutableStateOf<Rect?>(null) }
    val pageGridSlotRects = remember { mutableStateMapOf<Int, Map<Int, Rect>>() }
    val pageGridBounds = remember { mutableStateMapOf<Int, Rect>() }

    // Ensure stale overflow page never lingers once a drag ends or cancels.
    LaunchedEffect(activeDrag != null) {
        if (activeDrag == null) {
            workspaceState.clearPendingOverflowPage()
        }
    }

    // Clear stale slot hitboxes when pages change count or sizes shrink.
    LaunchedEffect(displayedPages) {
        val validPageIndices = displayedPages.indices.toSet()
        pageGridBounds.keys.toList().filterNot { it in validPageIndices }.forEach {
            pageGridBounds.remove(it)
        }
        pageGridSlotRects.keys.toList().filterNot { it in validPageIndices }.forEach {
            pageGridSlotRects.remove(it)
        }
        displayedPages.forEachIndexed { idx, page ->
            val maxSlot = page.shortcuts.size
            val existing = pageGridSlotRects[idx]
            if (existing != null && existing.keys.any { it >= maxSlot }) {
                pageGridSlotRects[idx] = existing.filterKeys { it < maxSlot }
            }
        }
    }

    val isOverRemoveZone = remember(activeDrag?.currentRootPosition, removeZoneBounds) {
        val drag = activeDrag
        val bounds = removeZoneBounds
        drag != null && !drag.isFromDrawer && bounds != null && bounds.contains(drag.currentRootPosition)
    }

    val isCurrentPagePendingOverflow =
        workspaceState.pendingOverflowPage != null && currentPageIndex == displayedPages.lastIndex

    val hoveredTargetIndex = remember(
        activeDrag?.currentRootPosition,
        currentPageIndex,
        pageGridSlotRects[currentPageIndex],
        pageGridBounds[currentPageIndex],
        displayedPages,
        isOverRemoveZone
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
                displayedPages.getOrNull(currentPageIndex)?.shortcuts?.size ?: 0
            } else {
                null
            }
        }
    }

    // Left / right edge auto-switching PLUS drag-beyond-last-page "+ New Page" trigger
    val edgeThresholdPx = with(density) { 42.dp.toPx() }
    val canCreateMorePages = persistedPages.size < HomeLayoutLogic.MAX_PAGES &&
        workspaceState.pendingOverflowPage == null

    val edgeAction = remember(
        activeDrag?.currentRootPosition,
        containerWidthPx,
        currentPageIndex,
        displayedPages.size,
        canCreateMorePages,
        isOverRemoveZone
    ) {
        val drag = activeDrag ?: return@remember 0
        if (isOverRemoveZone) return@remember 0
        val localX = drag.currentRootPosition.x - containerRootTopLeft.x
        when {
            localX < edgeThresholdPx && currentPageIndex > 0 -> -1
            localX > (containerWidthPx - edgeThresholdPx) && currentPageIndex < displayedPages.lastIndex -> 1
            localX > (containerWidthPx - edgeThresholdPx) &&
                currentPageIndex == displayedPages.lastIndex &&
                canCreateMorePages -> 2 // Create new overflow page!
            else -> 0
        }
    }

    LaunchedEffect(edgeAction, activeDrag != null, currentPageIndex, isPreview) {
        if (activeDrag != null && edgeAction != 0 && !isPreview) {
            delay(560L)
            when (edgeAction) {
                -1 -> {
                    val prev = (currentPageIndex - 1).coerceAtLeast(0)
                    if (prev != currentPageIndex) {
                        pagerState.animateScrollToPage(prev)
                    }
                }
                1 -> {
                    val next = (currentPageIndex + 1).coerceAtMost(displayedPages.lastIndex)
                    if (next != currentPageIndex) {
                        pagerState.animateScrollToPage(next)
                    }
                }
                2 -> {
                    if (workspaceState.createPendingOverflowPage()) {
                        val targetNewIdx = workspaceState.displayedPages.lastIndex
                        pagerState.animateScrollToPage(targetNewIdx)
                    }
                }
            }
        }
    }

    LaunchedEffect(
        externalDragSession != null,
        currentPageIndex,
        hoveredTargetIndex,
        displayedPages,
        isCurrentPagePendingOverflow
    ) {
        val destIdx = hoveredTargetIndex ?: (displayedPages.getOrNull(currentPageIndex)?.shortcuts?.size ?: 0)
        val snapshot = HomeDropTargetSnapshot(
            pageIndex = currentPageIndex,
            targetIndex = destIdx,
            isOverflowNewPage = isCurrentPagePendingOverflow
        )
        workspaceState.latestDropTarget = snapshot
        if (externalDragSession != null) {
            onExternalDropTargetChanged(snapshot)
        }
    }

    fun finishInternalDrag(drag: HomeDragSession) {
        if (isOverRemoveZone && !drag.isFromDrawer && drag.sourcePageIndex != null) {
            onRemoveShortcut(drag.sourcePageIndex, drag.shortcut.uniqueKey)
        } else if (isCurrentPagePendingOverflow && !isPreview) {
            if (drag.isFromDrawer) {
                if (drag.app != null) {
                    onCreatePageAndPlaceApp(drag.app)
                }
            } else if (drag.sourcePageIndex != null) {
                onCreatePageAndMoveShortcut(drag.sourcePageIndex, drag.shortcut.uniqueKey)
            }
        } else if (currentPageIndex > 0) {
            val destPage = displayedPages.getOrNull(currentPageIndex)
            val fallbackEnd = destPage?.shortcuts?.size ?: 0
            if (drag.isFromDrawer) {
                if (drag.app != null) {
                    onPlaceAppAt(drag.app, currentPageIndex, hoveredTargetIndex ?: fallbackEnd)
                }
            } else if (drag.sourcePageIndex != null) {
                if (drag.sourcePageIndex == currentPageIndex) {
                    val shortcutsList = destPage?.shortcuts.orEmpty()
                    val fromIdx = shortcutsList.indexOfFirst { it.uniqueKey == drag.shortcut.uniqueKey }
                    val rawTarget = hoveredTargetIndex
                    if (fromIdx >= 0 && rawTarget != null && shortcutsList.isNotEmpty()) {
                        val clampedTarget = rawTarget.coerceIn(0, shortcutsList.lastIndex)
                        if (fromIdx != clampedTarget) {
                            onReorderShortcutOnPage(currentPageIndex, fromIdx, clampedTarget)
                        }
                    }
                } else {
                    val targetIdx = hoveredTargetIndex ?: fallbackEnd
                    onMoveShortcutBetweenPagesAt(
                        drag.sourcePageIndex,
                        drag.shortcut.uniqueKey,
                        currentPageIndex,
                        targetIdx
                    )
                }
            }
        }
        workspaceState.clearPendingOverflowPage()
        workspaceState.internalDrag = null
        onInternalDragChange?.invoke(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerWidthPx = coords.size.width.coerceAtLeast(1)
                containerRootTopLeft = coords.positionInRoot()
            }
    ) {
        val wallpaperParallaxPx = if (
            !isMiniPreview &&
            settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT &&
            displayedPages.size > 1
        ) {
            val progress = (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
                (displayedPages.size - 1).coerceAtLeast(1)
            (0.5f - progress) * 28f
        } else {
            0f
        }

        // 1. Theme-specific wallpaper / backdrop layer
        backgroundLayer(wallpaperParallaxPx)

        // 2. Shared top header (if provided) + HorizontalPager + Indicator + Dock/Remove zone
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (contentVisible) 1f else 0f }
                .then(
                    if (isMiniPreview) {
                        Modifier.padding(top = 16.dp, bottom = 10.dp)
                    } else {
                        Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(top = 8.dp, bottom = 8.dp)
                    }
                )
        ) {
            if (topHeader != null) {
                topHeader()
            }

            // Keep ALL pages in composition while dragging so multi-page drags across >1 page
            // never cancel the source item's pointer gesture coroutine!
            val beyondCount = when {
                isMiniPreview -> 0
                activeDrag != null -> HomeLayoutLogic.MAX_PAGES
                else -> 1
            }

            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isMiniPreview && activeDrag == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = beyondCount
            ) { pageIndex ->
                val pageData = displayedPages[pageIndex]
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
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
                        pageZeroContent()
                    } else {
                        val isNewPending = workspaceState.pendingOverflowPage != null &&
                            pageIndex == displayedPages.lastIndex
                        CustomAppsHomePage(
                            pageData = pageData,
                            gridColumns = settings.homeGridColumns,
                            gridRows = settings.homeGridRows,
                            gridSpacing = settings.gridSpacingScale,
                            appsByKey = appsByKey,
                            appsByPackage = appsByPackage,
                            iconSize = iconSize,
                            allowGlass = allowGlass,
                            isDefaultPage = pageIndex == safeDefaultIndex && !isNewPending,
                            isPendingNewPage = isNewPending,
                            isPreview = isPreview,
                            isDraggingAny = activeDrag != null,
                            activeDragKey = activeDrag?.takeIf { it.sourcePageIndex == pageIndex }?.shortcut?.uniqueKey,
                            hoveredSlotIndex = if (currentPageIndex == pageIndex) hoveredTargetIndex else null,
                            onGridBoundsUpdated = { rect -> pageGridBounds[pageIndex] = rect },
                            onSlotRectUpdated = { idx, rect ->
                                val currentMap = pageGridSlotRects[pageIndex]?.toMutableMap() ?: mutableMapOf()
                                currentMap[idx] = rect
                                pageGridSlotRects[pageIndex] = currentMap
                            },
                            onOpenDrawer = { onOpenDrawer() },
                            onLaunchApp = onLaunchApp,
                            onStartShortcutDrag = { shortcut, app, startRoot ->
                                if (!isPreview) {
                                    val session = HomeDragSession(
                                        app = app,
                                        shortcut = shortcut,
                                        sourcePageIndex = pageIndex,
                                        currentRootPosition = startRoot
                                    )
                                    workspaceState.internalDrag = session
                                    onInternalDragChange?.invoke(session)
                                }
                            },
                            onMoveShortcutDrag = { rootPoint ->
                                val cur = workspaceState.internalDrag ?: return@CustomAppsHomePage
                                val next = cur.copy(currentRootPosition = rootPoint)
                                workspaceState.internalDrag = next
                                onInternalDragChange?.invoke(next)
                            },
                            onEndShortcutDrag = {
                                workspaceState.internalDrag?.let(::finishInternalDrag)
                            },
                            onCancelShortcutDrag = {
                                workspaceState.clearPendingOverflowPage()
                                workspaceState.internalDrag = null
                                onInternalDragChange?.invoke(null)
                            },
                            onMissingAppClick = { shortcut ->
                                if (!isPreview) onMissingShortcutClick(pageIndex, shortcut)
                            }
                        )
                    }
                }
            }

            if (settings.showPageIndicator && displayedPages.size > 1) {
                HomePageIndicator(
                    pageCount = displayedPages.size,
                    currentPage = currentPageIndex,
                    defaultPageIndex = safeDefaultIndex,
                    onSelectPage = { idx ->
                        if (!isMiniPreview) {
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 6.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Bottom dock bar + Remove drop zone overlay during internal drag
            Box(modifier = Modifier.fillMaxWidth()) {
                val dockAlpha = if (activeDrag != null && !activeDrag.isFromDrawer) 0.20f else 1f
                bottomDock(dockAlpha)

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

        // Edge-page drag indicators + "+ New Page" edge affordance beyond the last page
        if (activeDrag != null && !isMiniPreview && !isOverRemoveZone) {
            if (currentPageIndex > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(30.dp)
                        .height(160.dp)
                        .background(
                            Brush.horizontalGradient(
                                0.0f to palette.secondaryAccent.copy(alpha = if (edgeAction < 0) 0.48f else 0.14f),
                                1.0f to Color.Transparent
                            )
                        )
                )
            }
            val showRightEdge = currentPageIndex < displayedPages.lastIndex || canCreateMorePages
            if (showRightEdge) {
                val isNewPageEdge = currentPageIndex == displayedPages.lastIndex && canCreateMorePages
                val activeColor = if (isNewPageEdge) palette.primaryAccent else palette.secondaryAccent
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(34.dp)
                        .height(160.dp)
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                1.0f to activeColor.copy(alpha = if (edgeAction > 0) 0.52f else 0.16f)
                            )
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (isNewPageEdge) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_add),
                            contentDescription = "New home page",
                            tint = Color.White.copy(alpha = if (edgeAction == 2) 1f else 0.65f),
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }

        // Helpful top status banner while dragging across pages or beyond the last page
        val topBannerText = when {
            activeDrag == null || isMiniPreview -> null
            edgeAction == 2 -> "Hold edge to create Page ${persistedPages.size + 1} +"
            edgeAction == 1 -> "Switching to ${displayedPages.getOrNull(currentPageIndex + 1)?.title ?: "next page"}"
            edgeAction == -1 -> "Switching to ${displayedPages.getOrNull(currentPageIndex - 1)?.title ?: "previous page"}"
            isCurrentPagePendingOverflow -> "Release to place on new Page ${persistedPages.size + 1}"
            activeDrag.isFromDrawer && currentPageIndex == 0 ->
                if (displayedPages.size > 1) "Move to the right edge to place on an Apps page"
                else "Hold right edge to create a new Apps page"
            !activeDrag.isFromDrawer && currentPageIndex == 0 ->
                "Move to an Apps page or release to cancel"
            else -> null
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = topBannerText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 56.dp)
        ) {
            if (topBannerText != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF151822).copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.dp,
                        if (edgeAction == 2 || isCurrentPagePendingOverflow) {
                            palette.primaryAccent.copy(alpha = 0.85f)
                        } else {
                            palette.secondaryAccent.copy(alpha = 0.65f)
                        }
                    )
                ) {
                    Text(
                        text = topBannerText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (edgeAction == 2 || isCurrentPagePendingOverflow) {
                            Color.White
                        } else {
                            palette.secondaryAccent
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Floating dragged icon following the finger with lift shadow & aura ring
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
internal fun CustomAppsHomePage(
    pageData: HomePageData,
    gridColumns: Int,
    gridRows: Int,
    gridSpacing: GridSpacingScale,
    appsByKey: Map<String, AppEntry>,
    appsByPackage: Map<String, AppEntry>,
    iconSize: Dp,
    allowGlass: Boolean,
    isDefaultPage: Boolean,
    isPendingNewPage: Boolean,
    isPreview: Boolean,
    isDraggingAny: Boolean,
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
                    } else if (isPendingNewPage) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ui_add),
                            contentDescription = "New home page",
                            tint = palette.primaryAccent,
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
                    text = if (isPendingNewPage) "New page" else "${pageData.shortcuts.size}/$capacity apps",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPendingNewPage) palette.secondaryAccent else palette.textMuted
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
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .then(
                            if (isDraggingAny) {
                                Modifier.border(
                                    width = 1.6.dp,
                                    color = palette.secondaryAccent.copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(22.dp)
                                )
                            } else {
                                Modifier
                            }
                        ),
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
                            text = if (isPendingNewPage) {
                                "Drop to create \"${pageData.title}\""
                            } else if (isDraggingAny) {
                                "Drop here to add to \"${pageData.title}\""
                            } else {
                                "This page is empty"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isPendingNewPage || isDraggingAny) {
                                "Release your finger to pin the icon on \"${pageData.title}\"."
                            } else {
                                "Hold & drag any app out of the App Drawer to place it onto \"${pageData.title}\"."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (!isDraggingAny) {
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
                                    val app = HomeLayoutLogic.resolveShortcutMatch(
                                        shortcut = shortcut,
                                        byKey = appsByKey,
                                        byPackage = appsByPackage
                                    )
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
    var lastDragGestureMillis by remember { mutableLongStateOf(0L) }
    val latestRootTopLeft by rememberUpdatedState(tileRootTopLeft)
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDragMove by rememberUpdatedState(onDragMove)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val latestOnDragCancel by rememberUpdatedState(onDragCancel)

    val shape = RoundedCornerShape(14.dp)
    val isMissing = app == null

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
                alpha = when {
                    isDragging -> 0.22f
                    isMissing -> 0.58f
                    else -> 1f
                }
            }
            .clickable {
                if (!isDragging && (System.currentTimeMillis() - lastDragGestureMillis) > 300L) {
                    onClick()
                }
            }
            .then(
                if (dragEnabled) {
                    Modifier.pointerInput(shortcut.uniqueKey) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { localOffset ->
                                lastDragGestureMillis = System.currentTimeMillis()
                                val startRoot = latestRootTopLeft + localOffset
                                lastDragPoint = startRoot
                                latestOnDragStart(startRoot)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                lastDragGestureMillis = System.currentTimeMillis()
                                lastDragPoint += dragAmount
                                latestOnDragMove(lastDragPoint)
                            },
                            onDragEnd = {
                                lastDragGestureMillis = System.currentTimeMillis()
                                latestOnDragEnd()
                            },
                            onDragCancel = {
                                lastDragGestureMillis = System.currentTimeMillis()
                                latestOnDragCancel()
                            }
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
            color = if (isMissing) palette.textMuted else palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun HomePageIndicator(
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

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}
