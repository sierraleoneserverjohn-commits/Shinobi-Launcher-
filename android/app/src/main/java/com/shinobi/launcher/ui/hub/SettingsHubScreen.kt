package com.shinobi.launcher.ui.hub

import androidx.compose.runtime.Composable
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.ui.settings.ShinobiSettingsContent
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 5 inside the main hub: Settings tab.
 * Delegates directly to the single unified [ShinobiSettingsContent] 9-section experience.
 */
@Composable
fun SettingsHubScreen(
    uiState: LauncherUiState,
    updateState: UpdateUiState = UpdateUiState(configuredRepo = BuildConfig.UPDATE_REPO),
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onAddHomePage: () -> Unit,
    onRemoveHomePage: (Int) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onMoveHomePage: (Int, Int) -> Unit,
    onSetHomeGrid: (Int, Int) -> Unit,
    onSetPageTransitionStyle: (PageTransitionStyle) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenHomeLauncher: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWallpapers: () -> Unit = onOpenThemes,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit = { _, _ -> },
    onOpenInstallPermission: () -> Unit = {},
    onResetUpdateState: () -> Unit = {},
    onClearCaches: () -> Unit
) {
    ShinobiSettingsContent(
        uiState = uiState,
        updateState = updateState,
        showBackButton = false,
        onBack = null,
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
        onOpenThemes = onOpenThemes,
        onOpenWallpapers = onOpenWallpapers,
        onOpenHub = null,
        onSelectDefaultMusicApp = onSelectDefaultMusicApp,
        onCheckForUpdates = onCheckForUpdates,
        onDownloadUpdate = onDownloadUpdate,
        onCancelUpdateDownload = onCancelUpdateDownload,
        onInstallUpdate = onInstallUpdate,
        onOpenInstallPermission = onOpenInstallPermission,
        onResetUpdateState = onResetUpdateState,
        onRefreshCaches = onClearCaches
    )
}
