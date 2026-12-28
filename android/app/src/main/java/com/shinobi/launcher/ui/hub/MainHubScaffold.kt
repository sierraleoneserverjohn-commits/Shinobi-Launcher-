package com.shinobi.launcher.ui.hub

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.MainTab
import com.shinobi.launcher.ui.designsystem.ShinobiBottomBar
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState
import com.shinobi.launcher.ui.wallpapers.WallpaperCenterScreen

/**
 * Persistent 5-destination hub shell hosting:
 * Discover · Themes · Wallpapers · Saved · Settings
 */
@Composable
fun MainHubScaffold(
    uiState: LauncherUiState,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onPreviewTheme: (ShinobiThemePack) -> Unit,
    onOpenWallpaperPreview: (WallpaperItem) -> Unit = {},
    onToggleFavoriteWallpaper: (String) -> Unit = {},
    onToggleSave: (String) -> Unit,
    onOpenHomeLauncher: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onAddHomePage: () -> Unit,
    onRemoveHomePage: (Int) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onMoveHomePage: (Int, Int) -> Unit,
    onSetHomeGrid: (Int, Int) -> Unit,
    onSetPageTransitionStyle: (PageTransitionStyle) -> Unit,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    updateState: UpdateUiState = UpdateUiState(configuredRepo = BuildConfig.UPDATE_REPO),
    onCheckForUpdates: () -> Unit = {},
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit = { _, _ -> },
    onOpenInstallPermission: () -> Unit = {},
    onResetUpdateState: () -> Unit = {},
    onClearCaches: () -> Unit,
    onClearFeedback: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(MainTab.DISCOVER) }
    var focusThemesSearch by rememberSaveable { mutableStateOf(false) }
    var initialCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.lastFeedbackMessage) {
        val msg = uiState.lastFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    Scaffold(
        containerColor = ShinobiTokens.BgObsidian,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            ShinobiBottomBar(
                selectedTab = activeTab,
                onSelectTab = { activeTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                },
                label = "hub_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.DISCOVER -> DiscoverScreen(
                        uiState = uiState,
                        onExploreThemes = { activeTab = MainTab.THEMES },
                        onOpenCollection = { collectionId ->
                            initialCollectionId = collectionId
                            activeTab = MainTab.THEMES
                        },
                        onOpenSearch = {
                            focusThemesSearch = true
                            activeTab = MainTab.THEMES
                        },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onPreviewTheme = onPreviewTheme,
                        onCustomizeActiveTheme = { activeTab = MainTab.SETTINGS },
                        onToggleSave = onToggleSave
                    )

                    MainTab.THEMES -> ThemesScreen(
                        uiState = uiState,
                        autoFocusSearch = focusThemesSearch,
                        onSearchFocusedConsumed = { focusThemesSearch = false },
                        initialCollectionId = initialCollectionId,
                        onCollectionFilterConsumed = { initialCollectionId = null },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onPreviewTheme = onPreviewTheme,
                        onToggleSave = onToggleSave
                    )

                    MainTab.WALLPAPERS -> WallpaperCenterScreen(
                        activeThemeId = uiState.activeTheme.themeId,
                        favoriteIds = uiState.settings.favoriteWallpaperIds,
                        recentlyViewedIds = uiState.settings.recentlyViewedWallpaperIds,
                        onToggleFavorite = onToggleFavoriteWallpaper,
                        onOpenWallpaperPreview = onOpenWallpaperPreview
                    )

                    MainTab.SAVED -> SavedScreen(
                        uiState = uiState,
                        onExploreThemes = { activeTab = MainTab.THEMES },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onRemoveSaved = onToggleSave
                    )

                    MainTab.SETTINGS -> SettingsHubScreen(
                        uiState = uiState,
                        updateState = updateState,
                        onUpdateSettings = onUpdateSettings,
                        onAddHomePage = onAddHomePage,
                        onRemoveHomePage = onRemoveHomePage,
                        onSetDefaultHomePage = onSetDefaultHomePage,
                        onMoveHomePage = onMoveHomePage,
                        onSetHomeGrid = onSetHomeGrid,
                        onSetPageTransitionStyle = onSetPageTransitionStyle,
                        onRequestDefaultHome = onRequestDefaultHome,
                        onOpenHomeSettings = onOpenHomeSettings,
                        onOpenHomeLauncher = onOpenHomeLauncher,
                        onOpenThemes = { activeTab = MainTab.THEMES },
                        onOpenWallpapers = { activeTab = MainTab.WALLPAPERS },
                        onSelectDefaultMusicApp = onSelectDefaultMusicApp,
                        onCheckForUpdates = onCheckForUpdates,
                        onDownloadUpdate = onDownloadUpdate,
                        onCancelUpdateDownload = onCancelUpdateDownload,
                        onInstallUpdate = onInstallUpdate,
                        onOpenInstallPermission = onOpenInstallPermission,
                        onResetUpdateState = onResetUpdateState,
                        onClearCaches = onClearCaches
                    )
                }
            }
        }
    }
}
