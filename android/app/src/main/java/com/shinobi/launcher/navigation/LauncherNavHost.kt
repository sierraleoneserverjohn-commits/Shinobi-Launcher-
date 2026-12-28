package com.shinobi.launcher.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.OrbitSlotId
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.core.data.WallpaperRegistry
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.theme.ThemePackRegistry
import com.shinobi.launcher.ui.home.HomeScreen
import com.shinobi.launcher.ui.hub.MainHubScaffold
import com.shinobi.launcher.ui.hub.ThemeDetailScreen
import com.shinobi.launcher.ui.onboarding.DefaultHomePromptScreen
import com.shinobi.launcher.ui.preview.ThemePreviewScreen
import com.shinobi.launcher.ui.settings.SettingsScreen
import com.shinobi.launcher.ui.splash.SplashScreen
import com.shinobi.launcher.ui.state.LauncherUiState
import com.shinobi.launcher.ui.state.WallpaperApplyUiState
import com.shinobi.launcher.ui.wallpapers.WallpaperPreviewScreen

private object Routes {
    const val SPLASH = "splash"
    const val HUB = "hub"
    const val THEME_DETAIL = "theme_detail"
    const val THEME_PREVIEW = "theme_preview"
    const val WALLPAPER_PREVIEW = "wallpaper_preview"
    const val DEFAULT_HOME_PROMPT = "default_home_prompt"
    const val HOME = "home"
    const val SETTINGS = "settings"
}

@Composable
fun LauncherNavHost(
    uiState: LauncherUiState,
    appPackageName: String,
    launchedAsSystemHome: Boolean,
    launchedToHub: Boolean = false,
    homePressPulse: Int = 0,
    openHubPulse: Int = 0,
    onApplyTheme: (String) -> Unit,
    onCompleteOnboarding: () -> Unit,
    onToggleSaveTheme: (String) -> Unit,
    onRecordThemeViewed: (String) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onAddHomePage: () -> Unit,
    onRemoveHomePage: (Int) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onMoveHomePage: (Int, Int) -> Unit,
    onPinAppToHomePage: (AppEntry, Int) -> Unit,
    onPlaceAppOnPageAt: (AppEntry, Int, Int) -> Unit,
    onCreatePageAndPlaceApp: (AppEntry) -> Unit = {},
    onReorderShortcutOnPage: (Int, Int, Int) -> Unit,
    onMoveShortcutBetweenPagesAt: (Int, String, Int, Int) -> Unit,
    onCreatePageAndMoveShortcut: (Int, String) -> Unit = { _, _ -> },
    onRemoveShortcutFromHomePage: (Int, String, String?) -> Unit,
    onAssignHomeCardSlot: (HomeCardSlotId, AppEntry) -> Unit,
    onResetHomeCardSlot: (HomeCardSlotId) -> Unit,
    onAssignOrbitSlot: (OrbitSlotId, AppEntry) -> Unit = { _, _ -> },
    onResetOrbitSlot: (OrbitSlotId) -> Unit = {},
    onSetHomeGrid: (Int, Int) -> Unit,
    onSetPageTransitionStyle: (PageTransitionStyle) -> Unit,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onLaunchShortcut: (ResolvedShortcut) -> Unit,
    onLaunchApp: (AppEntry) -> Boolean,
    onOpenAppInfo: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    wallpaperApplyState: WallpaperApplyUiState = WallpaperApplyUiState(),
    onApplySystemWallpaper: (WallpaperItem, WallpaperTarget) -> Unit = { _, _ -> },
    onClearWallpaperApplyResult: () -> Unit = {},
    onToggleFavoriteWallpaper: (String) -> Unit = {},
    onRecordWallpaperViewed: (String) -> Unit = {},
    updateState: UpdateUiState = UpdateUiState(configuredRepo = BuildConfig.UPDATE_REPO),
    onCheckForUpdates: () -> Unit = {},
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit = { _, _ -> },
    onOpenInstallPermission: () -> Unit = {},
    onResetUpdateState: () -> Unit = {},
    onRefreshCaches: () -> Unit,
    onClearFeedback: () -> Unit
) {
    val navController = rememberNavController()
    var activeDetailThemeId by remember { mutableStateOf(uiState.activeTheme.themeId) }
    var activeWallpaperId by remember { mutableStateOf<String?>(null) }

    // System HOME button skips splash immediately so returning home stays instant.
    val startDestination = when {
        launchedToHub -> Routes.HUB
        launchedAsSystemHome -> Routes.HOME
        else -> Routes.SPLASH
    }

    // Respond when the Android system HOME button triggers MainActivity.onNewIntent.
    LaunchedEffect(homePressPulse) {
        if (homePressPulse > 0) {
            onClearSearch()
            navController.navigate(Routes.HOME) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Respond when an explicit Shinobi Hub intent arrives via MainActivity.onNewIntent.
    LaunchedEffect(openHubPulse) {
        if (openHubPulse > 0) {
            onClearSearch()
            navController.navigate(Routes.HUB) {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                animationIntensity = uiState.settings.animationIntensity,
                allowParticles = uiState.settings.performanceMode.allowAmbientParticles,
                onFinished = {
                    navController.navigate(Routes.HUB) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HUB) {
            MainHubScaffold(
                uiState = uiState,
                onOpenThemeDetail = { pack ->
                    activeDetailThemeId = pack.themeId
                    onRecordThemeViewed(pack.themeId)
                    navController.navigate(Routes.THEME_DETAIL)
                },
                onPreviewTheme = { pack ->
                    activeDetailThemeId = pack.themeId
                    onRecordThemeViewed(pack.themeId)
                    navController.navigate(Routes.THEME_PREVIEW)
                },
                onOpenWallpaperPreview = { wallpaper ->
                    activeWallpaperId = wallpaper.id
                    onRecordWallpaperViewed(wallpaper.id)
                    onClearWallpaperApplyResult()
                    navController.navigate(Routes.WALLPAPER_PREVIEW)
                },
                onToggleFavoriteWallpaper = onToggleFavoriteWallpaper,
                onToggleSave = onToggleSaveTheme,
                onOpenHomeLauncher = {
                    onCompleteOnboarding()
                    navController.navigate(Routes.HOME)
                },
                onRequestDefaultHome = onRequestDefaultHome,
                onOpenHomeSettings = onOpenHomeSettings,
                onUpdateSettings = onUpdateSettings,
                onAddHomePage = onAddHomePage,
                onRemoveHomePage = onRemoveHomePage,
                onSetDefaultHomePage = onSetDefaultHomePage,
                onMoveHomePage = onMoveHomePage,
                onSetHomeGrid = onSetHomeGrid,
                onSetPageTransitionStyle = onSetPageTransitionStyle,
                onSelectDefaultMusicApp = onSelectDefaultMusicApp,
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onDownloadUpdate = onDownloadUpdate,
                onCancelUpdateDownload = onCancelUpdateDownload,
                onInstallUpdate = onInstallUpdate,
                onOpenInstallPermission = onOpenInstallPermission,
                onResetUpdateState = onResetUpdateState,
                onClearCaches = onRefreshCaches,
                onClearFeedback = onClearFeedback
            )
        }

        composable(Routes.THEME_DETAIL) {
            val detailPack = ThemePackRegistry.findById(activeDetailThemeId)
            val isActive = detailPack.themeId == uiState.activeTheme.themeId
            ThemeDetailScreen(
                pack = detailPack,
                settings = uiState.settings,
                deviceStatus = uiState.deviceStatus,
                isActive = isActive,
                isSaved = uiState.settings.savedThemeIds.contains(detailPack.themeId),
                onBack = { navController.popBackStack() },
                onToggleSave = { onToggleSaveTheme(detailPack.themeId) },
                onPreview = { navController.navigate(Routes.THEME_PREVIEW) },
                onApplyAndOpenHome = {
                    onApplyTheme(detailPack.themeId)
                    onCompleteOnboarding()
                    if (!uiState.isDefaultHome) {
                        navController.navigate(Routes.DEFAULT_HOME_PROMPT)
                    } else {
                        navController.navigate(Routes.HOME)
                    }
                }
            )
        }

        composable(Routes.THEME_PREVIEW) {
            val previewPack = ThemePackRegistry.findById(activeDetailThemeId)
            ThemePreviewScreen(
                pack = previewPack,
                settings = uiState.settings,
                deviceStatus = uiState.deviceStatus,
                onBack = { navController.popBackStack() },
                onApply = {
                    onApplyTheme(previewPack.themeId)
                    onCompleteOnboarding()
                    if (!uiState.isDefaultHome) {
                        navController.navigate(Routes.DEFAULT_HOME_PROMPT)
                    } else {
                        navController.navigate(Routes.HOME)
                    }
                }
            )
        }

        composable(Routes.WALLPAPER_PREVIEW) {
            val wallpaper = WallpaperRegistry.findStrict(activeWallpaperId)
            WallpaperPreviewScreen(
                wallpaper = wallpaper,
                activeThemeId = uiState.activeTheme.themeId,
                isFavorite = wallpaper != null && uiState.settings.favoriteWallpaperIds.contains(wallpaper.id),
                isApplying = wallpaperApplyState.isApplying,
                applyResult = wallpaperApplyState.result,
                onToggleFavorite = onToggleFavoriteWallpaper,
                onClearResult = onClearWallpaperApplyResult,
                onApplyStaticTarget = onApplySystemWallpaper,
                onActivateThemeBackdrop = { item ->
                    onApplyTheme(item.themeId)
                    onCompleteOnboarding()
                    navController.navigate(Routes.HOME) {
                        launchSingleTop = true
                    }
                },
                onBack = {
                    onClearWallpaperApplyResult()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.DEFAULT_HOME_PROMPT) {
            DefaultHomePromptScreen(
                isDefaultHome = uiState.isDefaultHome,
                onRequestDefaultHome = onRequestDefaultHome,
                onOpenHomeSettings = onOpenHomeSettings,
                onContinueToHome = {
                    onCompleteOnboarding()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HUB) { inclusive = false }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                uiState = uiState,
                homePressPulse = homePressPulse,
                onLaunchShortcut = onLaunchShortcut,
                onLaunchApp = { entry ->
                    if (entry.packageName == appPackageName) {
                        onClearSearch()
                        navController.navigate(Routes.HUB) {
                            launchSingleTop = true
                        }
                        true
                    } else {
                        onLaunchApp(entry)
                    }
                },
                onOpenAppInfo = onOpenAppInfo,
                onSearchChange = onSearchChange,
                onClearSearch = onClearSearch,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenThemeGallery = { navController.navigate(Routes.HUB) },
                onPinAppToPage = onPinAppToHomePage,
                onPlaceAppOnPageAt = onPlaceAppOnPageAt,
                onCreatePageAndPlaceApp = onCreatePageAndPlaceApp,
                onReorderShortcutOnPage = onReorderShortcutOnPage,
                onMoveShortcutBetweenPagesAt = onMoveShortcutBetweenPagesAt,
                onCreatePageAndMoveShortcut = onCreatePageAndMoveShortcut,
                onRemoveShortcutFromPage = onRemoveShortcutFromHomePage,
                onAssignHomeCardSlot = onAssignHomeCardSlot,
                onResetHomeCardSlot = onResetHomeCardSlot,
                onAssignOrbitSlot = onAssignOrbitSlot,
                onResetOrbitSlot = onResetOrbitSlot,
                onClearFeedback = onClearFeedback
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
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
                onOpenHomeLauncher = {
                    onCompleteOnboarding()
                    navController.navigate(Routes.HOME) {
                        launchSingleTop = true
                    }
                },
                onOpenThemeGallery = {
                    navController.navigate(Routes.HUB) {
                        launchSingleTop = true
                    }
                },
                onSelectDefaultMusicApp = onSelectDefaultMusicApp,
                onCheckForUpdates = onCheckForUpdates,
                onDownloadUpdate = onDownloadUpdate,
                onCancelUpdateDownload = onCancelUpdateDownload,
                onInstallUpdate = onInstallUpdate,
                onOpenInstallPermission = onOpenInstallPermission,
                onResetUpdateState = onResetUpdateState,
                onRefreshCaches = onRefreshCaches,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
