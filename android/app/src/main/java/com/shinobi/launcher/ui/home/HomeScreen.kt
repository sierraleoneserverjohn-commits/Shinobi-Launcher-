package com.shinobi.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.R
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomePageData
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.ChakraParticleLayer
import com.shinobi.launcher.ui.components.CharacterIntegratedShortcutTile
import com.shinobi.launcher.ui.components.GlassSurface
import com.shinobi.launcher.ui.components.SageClockWidget
import com.shinobi.launcher.ui.components.SageDockBar
import com.shinobi.launcher.ui.components.SageModeAppIcon
import com.shinobi.launcher.ui.components.SageMusicWidget
import com.shinobi.launcher.ui.components.ThemeArtworkSlot
import com.shinobi.launcher.ui.components.ThemeWallpaperLayer
import com.shinobi.launcher.ui.components.TopStatusWidgetBar
import com.shinobi.launcher.ui.controls.SageControlCenterSheet
import com.shinobi.launcher.ui.drawer.AppDrawerSheet
import com.shinobi.launcher.ui.state.LauncherUiState
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Primary Naruto Sage Mode Multi-Page Launcher Home Screen.
 *
 * Features:
 *  - Horizontal swipeable pages (HorizontalPager) with selectable transition styles
 *  - Toggleable page indicator highlighting active and default home page
 *  - Non-conflicting vertical swipe-up gesture to open the native App Drawer
 *  - Real installed-app shortcut placement, moving between pages, and removal without uninstalling
 *  - Prominent bundled Naruto Sage Mode artwork optimized for 720x1612 portrait screens
 */
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    homePressPulse: Int = 0,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onPinAppToPage: (AppEntry, Int) -> Unit,
    onMoveShortcutToPage: (Int, String, Int) -> Unit,
    onRemoveShortcutFromPage: (Int, String) -> Unit,
    onClearFeedback: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings
    val iconSize = settings.iconSizeScale.dpValue.dp
    val allowGlass = settings.performanceMode.allowGlassBlur

    val pages = remember(settings.homePages) {
        HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    }
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)

    val pagerState = rememberPagerState(
        initialPage = safeDefaultIndex,
        pageCount = { pages.size }
    )
    val scope = rememberCoroutineScope()

    var drawerOpen by remember { mutableStateOf(false) }
    var drawerAutoFocusSearch by remember { mutableStateOf(false) }
    var controlCenterOpen by remember { mutableStateOf(false) }
    var shortcutActionTarget by remember { mutableStateOf<Pair<Int, HomePageShortcut>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Keep pager index valid if pages are removed from Settings.
    LaunchedEffect(pages.size) {
        if (pagerState.currentPage >= pages.size) {
            pagerState.scrollToPage(pages.lastIndex.coerceAtLeast(0))
        }
    }

    // Return to the user's chosen default home page on system HOME button press.
    LaunchedEffect(homePressPulse) {
        if (homePressPulse > 0) {
            drawerOpen = false
            drawerAutoFocusSearch = false
            controlCenterOpen = false
            onClearSearch()
            pagerState.animateScrollToPage(safeDefaultIndex)
        }
    }

    BackHandler(enabled = controlCenterOpen) {
        controlCenterOpen = false
    }
    BackHandler(enabled = !controlCenterOpen && drawerOpen) {
        drawerOpen = false
        drawerAutoFocusSearch = false
        onClearSearch()
    }
    BackHandler(enabled = !controlCenterOpen && !drawerOpen && pagerState.currentPage != safeDefaultIndex) {
        scope.launch { pagerState.animateScrollToPage(safeDefaultIndex) }
    }
    BackHandler(enabled = !controlCenterOpen && !drawerOpen && pagerState.currentPage == safeDefaultIndex && uiState.isDefaultHome) {
        // Real default Android home launchers stay on home on back press.
    }

    LaunchedEffect(uiState.lastFeedbackMessage) {
        val msg = uiState.lastFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    val byType = remember(uiState.shortcuts) {
        uiState.shortcuts.associateBy { it.type }
    }
    val appsByKey = remember(uiState.installedApps) {
        uiState.installedApps.associateBy { it.uniqueKey }
    }
    val appsByPackage = remember(uiState.installedApps) {
        uiState.installedApps.associateBy { it.packageName }
    }

    val lowerGridShortcuts = remember(byType) {
        listOfNotNull(
            byType[HomeShortcutType.GALLERY],
            byType[HomeShortcutType.MUSIC],
            byType[HomeShortcutType.SETTINGS]
        )
    }
    val leftDockShortcuts = remember(byType) {
        listOfNotNull(byType[HomeShortcutType.PHONE], byType[HomeShortcutType.MESSAGES])
    }
    val rightDockShortcuts = remember(byType) {
        listOfNotNull(byType[HomeShortcutType.CAMERA], byType[HomeShortcutType.BROWSER])
    }

    val currentPageIndex = pagerState.currentPage.coerceIn(0, pages.lastIndex)
    val currentPageTitle = pages.getOrNull(currentPageIndex)?.title ?: "Home"

    val anyOverlayOpen = drawerOpen || controlCenterOpen

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(anyOverlayOpen) {
                // Non-consuming vertical swipe-up detector so HorizontalPager keeps clean horizontal gestures.
                if (!anyOverlayOpen) {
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
        // 1. Full-screen Naruto Sage Mode wallpaper with subtle parallax drift when swiping pages
        val wallpaperParallaxPx = if (
            settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT &&
            pages.size > 1
        ) {
            val progress = (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
                (pages.size - 1).coerceAtLeast(1)
            (0.5f - progress) * 28f
        } else {
            0f
        }

        ThemeWallpaperLayer(
            assetPath = pack.assets.homeWallpaperAssetPath,
            fallbackDrawableRes = pack.assets.fallbackWallpaperDrawable,
            customWallpaperUri = settings.customWallpaperUri,
            modifier = Modifier.graphicsLayer {
                translationX = wallpaperParallaxPx
                scaleX = if (settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT) 1.06f else 1f
                scaleY = if (settings.pageTransitionStyle == PageTransitionStyle.PARALLAX_DRIFT) 1.06f else 1f
            }
        )

        // 2. Subtle chakra ambient motes respecting Battery Saver & animation intensity
        ChakraParticleLayer(
            intensity = settings.animationIntensity,
            enabled = settings.performanceMode.allowAmbientParticles && !anyOverlayOpen
        )

        // 3. Multi-page home layout + persistent bottom dock (hidden while App Drawer or Control Centre is open)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = if (anyOverlayOpen) 0f else 1f
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 10.dp, bottom = 10.dp)
        ) {
            // Shared minimal top bar: date + Chakra Reserve widget + Quick Control Centre + Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TopStatusWidgetBar(
                    settings = settings,
                    deviceStatus = uiState.deviceStatus,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { controlCenterOpen = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_auto_awesome),
                        contentDescription = "Open Sage Control Centre",
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_tune),
                        contentDescription = "Launcher settings",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Swipeable HorizontalPager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = 1
            ) { pageIndex ->
                val pageData = pages[pageIndex]
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                    .coerceIn(-1f, 1f)
                val absOffset = abs(pageOffset)

                val transitionModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        when (settings.pageTransitionStyle) {
                            PageTransitionStyle.SMOOTH_SLIDE -> {
                                alpha = 1f
                            }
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
                            PageTransitionStyle.SNAP_CLEAN -> {
                                alpha = 1f
                            }
                        }
                    }

                Box(modifier = transitionModifier) {
                    if (pageIndex == 0) {
                        SageHeroHomePage(
                            uiState = uiState,
                            pageData = pageData,
                            pageIndex = pageIndex,
                            appsByKey = appsByKey,
                            lowerGridShortcuts = lowerGridShortcuts,
                            musicShortcut = byType[HomeShortcutType.MUSIC],
                            iconSize = iconSize,
                            allowGlass = allowGlass,
                            onLaunchShortcut = onLaunchShortcut,
                            onLaunchApp = onLaunchApp,
                            onOpenSettings = onOpenSettings,
                            onOpenThemeGallery = onOpenThemeGallery,
                            onOpenSearch = {
                                drawerAutoFocusSearch = true
                                drawerOpen = true
                            },
                            onOpenControlCenter = { controlCenterOpen = true },
                            onShortcutLongPress = { shortcut ->
                                shortcutActionTarget = pageIndex to shortcut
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
                            onOpenDrawer = {
                                drawerAutoFocusSearch = false
                                drawerOpen = true
                            },
                            onLaunchApp = onLaunchApp,
                            onShortcutLongPress = { shortcut ->
                                shortcutActionTarget = pageIndex to shortcut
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
                        scope.launch { pagerState.animateScrollToPage(idx) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Persistent bottom cinematic dock with central Rasengan App Drawer centerpiece
            SageDockBar(
                leftShortcuts = leftDockShortcuts,
                rightShortcuts = rightDockShortcuts,
                iconSize = iconSize,
                dockStyle = settings.dockStyle,
                animationIntensity = settings.animationIntensity,
                allowTransparency = allowGlass,
                animateRasengan = settings.performanceMode.allowAmbientParticles && !anyOverlayOpen,
                onLaunchShortcut = onLaunchShortcut,
                onOpenDrawer = {
                    drawerAutoFocusSearch = false
                    drawerOpen = true
                },
                installedAppsByPackage = appsByPackage,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 4. Native App Drawer overlay with unified SageModeAppIcon framing & Apps/Games/Tools tabs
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
                onClose = {
                    drawerOpen = false
                    drawerAutoFocusSearch = false
                    onClearSearch()
                },
                wallpaperAssetPath = pack.assets.homeWallpaperAssetPath,
                fallbackWallpaperDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = settings.customWallpaperUri
            )
        }

        // 5. Sage Mode Quick Control Centre overlay
        AnimatedVisibility(
            visible = controlCenterOpen,
            enter = fadeIn() + slideInVertically(
                animationSpec = spring(dampingRatio = pack.motionSpec.drawerSpringDamping),
                initialOffsetY = { -it / 3 }
            ),
            exit = fadeOut() + slideOutVertically(
                targetOffsetY = { -it / 3 }
            )
        ) {
            SageControlCenterSheet(
                wallpaperAssetPath = pack.assets.homeWallpaperAssetPath,
                fallbackWallpaperDrawableRes = pack.assets.fallbackWallpaperDrawable,
                customWallpaperUri = settings.customWallpaperUri,
                onClose = { controlCenterOpen = false },
                onFeedback = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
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

    // Long-press shortcut management dialog: Launch, Move to page, Remove (keeps app installed)
    val targetPair = shortcutActionTarget
    if (targetPair != null) {
        val (sourcePageIdx, shortcut) = targetPair
        val matchedApp = appsByKey[shortcut.uniqueKey]
        val destinationPages = pages.mapIndexedNotNull { idx, page ->
            if (idx != sourcePageIdx) idx to page else null
        }

        AlertDialog(
            onDismissRequest = { shortcutActionTarget = null },
            containerColor = palette.surfaceGlassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text(shortcut.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Manage this shortcut on \"${pages.getOrNull(sourcePageIdx)?.title ?: "Home"}\". Removing only clears it from Home — the app stays installed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    if (destinationPages.isNotEmpty()) {
                        HorizontalDivider(color = palette.borderHairline)
                        Text(
                            text = "Move to another page",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondaryAccent
                        )
                        destinationPages.forEach { (destIdx, destPage) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onMoveShortcutToPage(sourcePageIdx, shortcut.uniqueKey, destIdx)
                                        shortcutActionTarget = null
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = palette.backgroundDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, palette.borderHairline)
                            ) {
                                Text(
                                    text = "Move to ${destPage.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveShortcutFromPage(sourcePageIdx, shortcut.uniqueKey)
                        shortcutActionTarget = null
                    }
                ) {
                    Text("Remove", color = palette.primaryAccent)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (matchedApp != null) {
                        TextButton(
                            onClick = {
                                shortcutActionTarget = null
                                onLaunchApp(matchedApp)
                            }
                        ) {
                            Text("Open", color = palette.textPrimary)
                        }
                    }
                    TextButton(onClick = { shortcutActionTarget = null }) {
                        Text("Close", color = palette.textMuted)
                    }
                }
            }
        )
    }
}

@Composable
private fun SageHeroHomePage(
    uiState: LauncherUiState,
    pageData: HomePageData,
    pageIndex: Int,
    appsByKey: Map<String, AppEntry>,
    lowerGridShortcuts: List<ResolvedShortcut>,
    musicShortcut: ResolvedShortcut?,
    iconSize: Dp,
    allowGlass: Boolean,
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onOpenSettings: () -> Unit,
    onOpenThemeGallery: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onShortcutLongPress: (HomePageShortcut) -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val palette = pack.palette
    val settings = uiState.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper center: Digital clock, greeting, refined search capsule & Sage Mode showcase
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SageClockWidget(settings = settings)

            Spacer(modifier = Modifier.height(14.dp))

            // Refined functional Home Search Bar (opens live App Drawer search)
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.primaryAccent.copy(alpha = 0.20f))
                        .border(
                            width = 1.dp,
                            color = palette.secondaryAccent.copy(alpha = 0.38f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable(onClick = onOpenControlCenter)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Controls",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.secondaryAccent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (pageData.shortcuts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    pageData.shortcuts.take(4).forEach { shortcut ->
                        val app = appsByKey[shortcut.uniqueKey]
                        PinnedAppShortcutTile(
                            shortcut = shortcut,
                            app = app,
                            iconSize = iconSize * 0.88f,
                            showLabel = true,
                            allowGlass = allowGlass,
                            onClick = { if (app != null) onLaunchApp(app) },
                            onLongClick = { onShortcutLongPress(shortcut) },
                            modifier = Modifier.width(72.dp)
                        )
                    }
                }
            } else {
                // Keep Naruto Sage Mode prominently featured using the real bundled portrait asset.
                Spacer(modifier = Modifier.height(14.dp))
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .clickable(onClick = onOpenThemeGallery),
                    cornerRadius = 18.dp,
                    elevated = false,
                    allowTransparency = allowGlass
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemeArtworkSlot(
                            assetPath = pack.assets.heroCharacterCutoutAssetPath,
                            slotTitle = "Naruto Sage Mode",
                            dimensionsHint = "900 × 1200",
                            contentDescription = "Naruto Sage Mode portrait showcase",
                            modifier = Modifier
                                .size(width = 52.dp, height = 66.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            showMissingLabel = false
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "NARUTO UZUMAKI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.secondaryAccent
                            )
                            Text(
                                text = "Sage Mode Active",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Swipe right for Apps · Swipe up for Drawer",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Lower: Optional music widget + character-integrated quick tiles
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (settings.showMusicWidget) {
                SageMusicWidget(
                    allowTransparency = allowGlass,
                    onOpenMusicApp = {
                        if (musicShortcut != null) onLaunchShortcut(musicShortcut)
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                lowerGridShortcuts.take(2).forEach { shortcut ->
                    CharacterIntegratedShortcutTile(
                        shortcut = shortcut,
                        iconSize = iconSize,
                        allowTransparency = allowGlass,
                        onClick = { onLaunchShortcut(shortcut) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val settingsShortcut = lowerGridShortcuts.getOrNull(2)
            if (settingsShortcut != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterIntegratedShortcutTile(
                        shortcut = settingsShortcut,
                        iconSize = iconSize,
                        allowTransparency = allowGlass,
                        onClick = { onLaunchShortcut(settingsShortcut) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassSurface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenSettings),
                        cornerRadius = 18.dp,
                        allowTransparency = allowGlass
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(iconSize * 0.88f),
                                shape = RoundedCornerShape(14.dp),
                                color = palette.backgroundDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.42f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = pack.assets.brandEmblemDrawable),
                                        contentDescription = "Launcher Customization",
                                        tint = palette.secondaryAccent,
                                        modifier = Modifier.size(iconSize * 0.44f)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Customize",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Pages & Style",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomAppsHomePage(
    pageData: HomePageData,
    pageIndex: Int,
    gridColumns: Int,
    gridRows: Int,
    gridSpacing: com.shinobi.launcher.core.model.GridSpacingScale,
    appsByKey: Map<String, AppEntry>,
    iconSize: Dp,
    allowGlass: Boolean,
    isDefaultPage: Boolean,
    onOpenDrawer: () -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onShortcutLongPress: (HomePageShortcut) -> Unit
) {
    val palette = LocalShinobiThemePack.current.palette
    val capacity = gridColumns * gridRows

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    cornerRadius = 22.dp,
                    allowTransparency = allowGlass
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.primaryAccent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.55f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_add),
                                    contentDescription = null,
                                    tint = palette.secondaryAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Text(
                            text = "This page is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Open the App Drawer and hold any installed app to pin a shortcut onto \"${pageData.title}\".",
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
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 22.dp,
                allowTransparency = allowGlass
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(HomeLayoutLogic.clampGridColumns(gridColumns)),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(gridSpacing.horizontalDp.dp),
                    verticalArrangement = Arrangement.spacedBy(gridSpacing.verticalDp.dp)
                ) {
                    items(pageData.shortcuts.take(capacity), key = { it.uniqueKey }) { shortcut ->
                        val app = appsByKey[shortcut.uniqueKey]
                        PinnedAppShortcutTile(
                            shortcut = shortcut,
                            app = app,
                            iconSize = iconSize,
                            showLabel = true,
                            allowGlass = allowGlass,
                            onClick = { if (app != null) onLaunchApp(app) },
                            onLongClick = { onShortcutLongPress(shortcut) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedAppShortcutTile(
    shortcut: HomePageShortcut,
    app: AppEntry?,
    iconSize: Dp,
    showLabel: Boolean,
    allowGlass: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShinobiThemePack.current.palette

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SageModeAppIcon(
            icon = app?.icon,
            label = app?.label ?: shortcut.label,
            size = iconSize,
            isIsolatedGlyph = app?.iconIsIsolatedGlyph ?: false,
            elevatedFrame = allowGlass
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app?.label ?: shortcut.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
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

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}
