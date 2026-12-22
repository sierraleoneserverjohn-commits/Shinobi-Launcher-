package com.shinobi.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeCardSlotConfig
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.OrbitSlotConfig
import com.shinobi.launcher.core.model.OrbitSlotId
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.SageModeAppIcon
import com.shinobi.launcher.ui.drawer.AppDrawerSheet
import com.shinobi.launcher.ui.itachi.ItachiHomeContent
import com.shinobi.launcher.ui.jiraiya.JiraiyaHomeContent
import com.shinobi.launcher.ui.kakashi.KakashiHomeContent
import com.shinobi.launcher.ui.kurama.KuramaHomeContent
import com.shinobi.launcher.ui.minato.MinatoHomeContent
import com.shinobi.launcher.ui.sasuke.SasukeHomeContent
import com.shinobi.launcher.ui.state.LauncherUiState
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Live activated Shinobi Launcher Home Screen.
 *
 * Delegates all multi-page and drag-and-drop workspace management to [HomeWorkspaceState]
 * and renders theme-specific Page 0 layouts cleanly through [ShinobiHomeContent], [KuramaHomeContent], and [ItachiHomeContent].
 */
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    homePressPulse: Int = 0,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onOpenAppInfo: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onPinAppToPage: (AppEntry, Int) -> Unit,
    onPlaceAppOnPageAt: (AppEntry, Int, Int) -> Unit,
    onCreatePageAndPlaceApp: (AppEntry) -> Unit = {},
    onReorderShortcutOnPage: (Int, Int, Int) -> Unit,
    onMoveShortcutBetweenPagesAt: (Int, String, Int, Int) -> Unit,
    onCreatePageAndMoveShortcut: (Int, String) -> Unit = { _, _ -> },
    onRemoveShortcutFromPage: (Int, String, String?) -> Unit,
    onAssignHomeCardSlot: (HomeCardSlotId, AppEntry) -> Unit,
    onResetHomeCardSlot: (HomeCardSlotId) -> Unit,
    onAssignOrbitSlot: (OrbitSlotId, AppEntry) -> Unit = { _, _ -> },
    onResetOrbitSlot: (OrbitSlotId) -> Unit = {},
    onClearFeedback: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings
    val iconSize = settings.iconSizeScale.dpValue.dp

    val pages = remember(settings.homePages, settings.defaultHomePageIndex) {
        HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    }
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)

    val workspaceState = rememberHomeWorkspaceState(
        pages = pages,
        defaultPageIndex = safeDefaultIndex,
        isMiniPreview = false
    )
    val pagerState = workspaceState.pagerState
    val scope = rememberCoroutineScope()

    var drawerOpen by remember { mutableStateOf(false) }
    var drawerAutoFocusSearch by remember { mutableStateOf(false) }
    var cardToAssign by remember { mutableStateOf<HomeCardSlotConfig?>(null) }
    var orbitToAssign by remember { mutableStateOf<OrbitSlotConfig?>(null) }

    // Drag-out-from-drawer session state (keeps AppDrawerSheet mounted invisibly while dragging)
    var drawerDragSession by remember { mutableStateOf<HomeDragSession?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(homePressPulse) {
        if (homePressPulse > 0) {
            workspaceState.clearPendingOverflowPage()
            workspaceState.internalDrag = null
            drawerOpen = false
            drawerAutoFocusSearch = false
            drawerDragSession = null
            cardToAssign = null
            orbitToAssign = null
            onClearSearch()
            pagerState.animateScrollToPage(safeDefaultIndex)
        }
    }

    BackHandler(enabled = drawerOpen) {
        workspaceState.clearPendingOverflowPage()
        drawerDragSession = null
        drawerOpen = false
        drawerAutoFocusSearch = false
        onClearSearch()
    }
    BackHandler(enabled = !drawerOpen && pagerState.currentPage != safeDefaultIndex) {
        scope.launch { pagerState.animateScrollToPage(safeDefaultIndex) }
    }
    BackHandler(enabled = !drawerOpen && pagerState.currentPage == safeDefaultIndex && uiState.isDefaultHome) {
        // Real default Android home launchers stay on home on back press.
    }

    LaunchedEffect(uiState.lastFeedbackMessage) {
        val msg = uiState.lastFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    val byType = remember(uiState.shortcuts) { uiState.shortcuts.associateBy { it.type } }
    val appsByKey = remember(uiState.installedApps) { uiState.installedApps.associateBy { it.uniqueKey } }
    val appsByPackage = remember(uiState.installedApps) { uiState.installedApps.associateBy { it.packageName } }

    val currentPageIndex = pagerState.currentPage.coerceIn(0, workspaceState.displayedPages.lastIndex)
    val currentPageTitle = workspaceState.displayedPages.getOrNull(currentPageIndex)?.title ?: "Home"
    val isDraggingFromDrawer = drawerDragSession != null
    val drawerVisuallyActive = drawerOpen && !isDraggingFromDrawer

    fun handleCardClick(slot: HomeCardSlotConfig) {
        val assignedPkg = slot.assignedPackageName
        if (!assignedPkg.isNullOrBlank()) {
            val matchedByKey = slot.assignedActivityName?.let { act -> appsByKey["$assignedPkg/$act"] }
            val targetApp = matchedByKey ?: appsByPackage[assignedPkg]
            if (targetApp != null) {
                if (targetApp.isFrozen) {
                    scope.launch {
                        snackbarHostState.showSnackbar("${targetApp.label} is frozen — open App Info from Drawer")
                    }
                } else {
                    onLaunchApp(targetApp)
                }
                return
            }
            scope.launch {
                snackbarHostState.showSnackbar("${slot.displayTitle} is no longer available. Hold card to reassign.")
            }
            return
        }

        // Default actions when a card slot has not been customized yet
        when (slot.slotId) {
            HomeCardSlotId.RASENGAN -> {
                drawerAutoFocusSearch = false
                drawerOpen = true
            }
            HomeCardSlotId.GALLERY -> {
                val gallery = byType[HomeShortcutType.GALLERY]
                if (gallery != null && gallery.isAvailable) {
                    onLaunchShortcut(gallery)
                } else {
                    cardToAssign = slot
                }
            }
            HomeCardSlotId.MUSIC -> {
                val music = byType[HomeShortcutType.MUSIC]
                if (music != null && music.isAvailable) {
                    onLaunchShortcut(music)
                } else {
                    cardToAssign = slot
                }
            }
            HomeCardSlotId.CUSTOMIZE -> {
                onOpenSettings()
            }
        }
    }

    fun handleOrbitClick(slot: OrbitSlotConfig) {
        val assignedPkg = slot.assignedPackageName
        if (!assignedPkg.isNullOrBlank()) {
            val matchedByKey = slot.assignedActivityName?.let { act -> appsByKey["$assignedPkg/$act"] }
            val targetApp = matchedByKey ?: appsByPackage[assignedPkg]
            if (targetApp != null) {
                if (targetApp.isFrozen) {
                    scope.launch {
                        snackbarHostState.showSnackbar("${targetApp.label} is frozen — open App Info from Drawer")
                    }
                } else {
                    onLaunchApp(targetApp)
                }
                return
            }
            scope.launch {
                snackbarHostState.showSnackbar("${slot.displayTitle} is no longer available. Hold node to reassign.")
            }
            return
        }

        val fallback = byType[slot.slotId.fallbackShortcutType]
        if (slot.slotId == OrbitSlotId.ORBIT_6) {
            onOpenSettings()
        } else if (fallback != null && fallback.isAvailable) {
            onLaunchShortcut(fallback)
        } else {
            orbitToAssign = slot
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(drawerOpen) {
                if (!drawerOpen) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startX = down.position.x
                        val startY = down.position.y
                        var triggered = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val dx = change.position.x - startX
                            val dy = change.position.y - startY
                            if (!triggered && dy < -95f && abs(dy) > abs(dx) * 1.45f) {
                                triggered = true
                                drawerAutoFocusSearch = false
                                drawerOpen = true
                            }
                        }
                    }
                }
            }
    ) {
        // 1. Shared live Home Screen layout (dispatches independently per theme pack layoutVariant
        // while sharing UniversalHomeWorkspace multi-page & drag-and-drop across all themes)
        if (pack.layoutVariant == HomeLayoutVariant.KURAMA_ORBIT) {
            KuramaHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onOrbitClick = ::handleOrbitClick,
                onOrbitLongClick = { slot -> orbitToAssign = slot },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else if (pack.layoutVariant == HomeLayoutVariant.ITACHI_MANGEKYO) {
            ItachiHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                musicAppCandidates = uiState.musicAppCandidates,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else if (pack.layoutVariant == HomeLayoutVariant.MINATO_FLASH) {
            MinatoHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                musicAppCandidates = uiState.musicAppCandidates,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else if (pack.layoutVariant == HomeLayoutVariant.SASUKE_SHADOW) {
            SasukeHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                musicAppCandidates = uiState.musicAppCandidates,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else if (pack.layoutVariant == HomeLayoutVariant.JIRAIYA_SAGE) {
            JiraiyaHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                musicAppCandidates = uiState.musicAppCandidates,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else if (pack.layoutVariant == HomeLayoutVariant.KAKASHI_COPY_NINJA) {
            KakashiHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                musicAppCandidates = uiState.musicAppCandidates,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenMusicApp = {
                    val music = byType[HomeShortcutType.MUSIC]
                    if (music != null && music.isAvailable) {
                        onLaunchShortcut(music)
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No music app detected on this device")
                        }
                    }
                },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        } else {
            ShinobiHomeContent(
                settings = settings,
                deviceStatus = uiState.deviceStatus,
                shortcuts = uiState.shortcuts,
                installedApps = uiState.installedApps,
                isPreview = false,
                isMiniPreview = false,
                contentVisible = !drawerVisuallyActive,
                workspaceState = workspaceState,
                externalDragSession = drawerDragSession,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = onLaunchApp,
                onOpenDrawer = { focusSearch ->
                    drawerAutoFocusSearch = focusSearch
                    drawerOpen = true
                },
                onOpenSettings = onOpenSettings,
                onOpenThemeGallery = onOpenThemeGallery,
                onCardClick = ::handleCardClick,
                onCardLongClick = { slot -> cardToAssign = slot },
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onPlaceAppAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onRemoveShortcut = { pageIdx, key ->
                    onRemoveShortcutFromPage(pageIdx, key, null)
                },
                onMissingShortcutClick = { pageIdx, shortcut ->
                    onRemoveShortcutFromPage(
                        pageIdx,
                        shortcut.uniqueKey,
                        "${shortcut.label} is no longer installed — removed shortcut"
                    )
                }
            )
        }

        // 2. Native App Drawer overlay (stays mounted transparently during active drag-to-home!)
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn() + slideInVertically(
                animationSpec = spring(dampingRatio = pack.motionSpec.drawerSpringDamping),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut() + slideOutVertically(
                targetOffsetY = { it / 2 }
            )
        ) {
            AppDrawerSheet(
                apps = uiState.filteredApps,
                allInstalledApps = uiState.installedApps,
                totalAppCount = uiState.installedApps.size,
                isLoading = uiState.isLoadingApps,
                searchQuery = uiState.appSearchQuery,
                columns = settings.drawerColumns,
                appearance = settings.drawerAppearance,
                showLabels = settings.showDrawerLabels,
                iconSize = iconSize,
                gridSpacing = settings.gridSpacingScale,
                autoFocusSearch = drawerAutoFocusSearch,
                targetHomePageTitle = currentPageTitle,
                onSearchChange = onSearchChange,
                onClearSearch = onClearSearch,
                onLaunchApp = { entry ->
                    if (onLaunchApp(entry)) {
                        drawerOpen = false
                        drawerAutoFocusSearch = false
                        onClearSearch()
                    }
                },
                onPinToHome = { entry ->
                    onPinAppToPage(entry, currentPageIndex)
                },
                onOpenAppInfo = onOpenAppInfo,
                onStartDragToHome = { entry, startRoot ->
                    val shortcut = HomePageShortcut(entry.packageName, entry.activityName, entry.label)
                    drawerDragSession = HomeDragSession(
                        app = entry,
                        shortcut = shortcut,
                        sourcePageIndex = null,
                        currentRootPosition = startRoot
                    )
                    // Switch smoothly to first Apps page (or create one if only Hero page exists)
                    if (currentPageIndex == 0) {
                        if (pages.size > 1) {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        } else if (workspaceState.createPendingOverflowPage()) {
                            scope.launch {
                                pagerState.animateScrollToPage(workspaceState.displayedPages.lastIndex)
                            }
                        }
                    }
                },
                onDragToHomeMove = { rootPoint ->
                    drawerDragSession = drawerDragSession?.copy(currentRootPosition = rootPoint)
                },
                onDragToHomeEnd = {
                    val active = drawerDragSession
                    val draggedApp = active?.app
                    val dropTarget = workspaceState.latestDropTarget
                    if (draggedApp != null) {
                        when {
                            dropTarget.isOverflowNewPage -> {
                                onCreatePageAndPlaceApp(draggedApp)
                            }
                            dropTarget.pageIndex > 0 -> {
                                onPlaceAppOnPageAt(draggedApp, dropTarget.pageIndex, dropTarget.targetIndex)
                            }
                            pages.size > 1 -> {
                                onPlaceAppOnPageAt(draggedApp, 1, pages[1].shortcuts.size)
                            }
                            else -> {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Drag right to create an Apps page to drop shortcuts")
                                }
                            }
                        }
                    }
                    workspaceState.clearPendingOverflowPage()
                    drawerDragSession = null
                    drawerOpen = false
                    drawerAutoFocusSearch = false
                    onClearSearch()
                },
                onDragToHomeCancel = {
                    workspaceState.clearPendingOverflowPage()
                    drawerDragSession = null
                },
                isDragTransparent = isDraggingFromDrawer,
                onClose = {
                    workspaceState.clearPendingOverflowPage()
                    drawerDragSession = null
                    drawerOpen = false
                    drawerAutoFocusSearch = false
                    onClearSearch()
                },
                wallpaperAssetPath = pack.assets.homeWallpaperAssetPath,
                fallbackWallpaperDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = settings.customWallpaperUri
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 104.dp, start = 16.dp, end = 16.dp)
        )
    }

    // Long-press app picker for assigning ANY compatible installed app to any of the 4 permanent cards
    val assigningSlot = cardToAssign
    if (assigningSlot != null) {
        val assignableApps = remember(uiState.installedApps) {
            uiState.installedApps.filterNot { it.isFrozen }
        }
        AlertDialog(
            onDismissRequest = { cardToAssign = null },
            containerColor = palette.surfaceGlassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = {
                Text("Assign ${assigningSlot.slotId.defaultTitle} card")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "The ${assigningSlot.slotId.defaultTitle} card keeps its permanent Naruto Sage Mode artwork. Pick any installed app to launch:",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    HorizontalDivider(color = palette.borderHairline)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(assignableApps, key = { it.uniqueKey }) { app ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onAssignHomeCardSlot(assigningSlot.slotId, app)
                                        cardToAssign = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = palette.backgroundDeep.copy(alpha = 0.65f),
                                border = BorderStroke(0.5.dp, palette.borderHairline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SageModeAppIcon(
                                        icon = app.icon,
                                        label = app.label,
                                        size = 34.dp,
                                        isIsolatedGlyph = app.iconIsIsolatedGlyph,
                                        elevatedFrame = false
                                    )
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            cardToAssign = null
                            onOpenSettings()
                        }
                    ) {
                        Text("Settings", color = palette.textPrimary)
                    }
                    if (assigningSlot.isCustomAssigned) {
                        TextButton(
                            onClick = {
                                onResetHomeCardSlot(assigningSlot.slotId)
                                cardToAssign = null
                            }
                        ) {
                            Text("Reset", color = palette.secondaryAccent)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { cardToAssign = null }) {
                    Text("Close", color = palette.textMuted)
                }
            }
        )
    }

    // Long-press app picker for Kurama Edition Chakra Orbit nodes (persisted independently from Sage Mode cards)
    val assigningOrbit = orbitToAssign
    if (assigningOrbit != null) {
        val assignableApps = remember(uiState.installedApps) {
            uiState.installedApps.filterNot { it.isFrozen }
        }
        AlertDialog(
            onDismissRequest = { orbitToAssign = null },
            containerColor = palette.surfaceGlassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = {
                Text("Assign Chakra Orbit · ${assigningOrbit.slotId.defaultTitle}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pick any installed app for this Kurama orbit slot. Sage Mode cards remain untouched.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    HorizontalDivider(color = palette.borderHairline)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(assignableApps, key = { it.uniqueKey }) { app ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onAssignOrbitSlot(assigningOrbit.slotId, app)
                                        orbitToAssign = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = palette.backgroundDeep.copy(alpha = 0.72f),
                                border = BorderStroke(0.6.dp, palette.secondaryAccent.copy(alpha = 0.30f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SageModeAppIcon(
                                        icon = app.icon,
                                        label = app.label,
                                        size = 34.dp,
                                        isIsolatedGlyph = app.iconIsIsolatedGlyph,
                                        elevatedFrame = false
                                    )
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            orbitToAssign = null
                            onOpenSettings()
                        }
                    ) {
                        Text("Settings", color = palette.textPrimary)
                    }
                    if (assigningOrbit.isCustomAssigned) {
                        TextButton(
                            onClick = {
                                onResetOrbitSlot(assigningOrbit.slotId)
                                orbitToAssign = null
                            }
                        ) {
                            Text("Reset", color = palette.secondaryAccent)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { orbitToAssign = null }) {
                    Text("Close", color = palette.textMuted)
                }
            }
        )
    }
}
