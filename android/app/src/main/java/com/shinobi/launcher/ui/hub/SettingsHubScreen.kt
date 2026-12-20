package com.shinobi.launcher.ui.hub

import androidx.compose.runtime.Composable
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.ui.settings.ShinobiSettingsContent
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 4 inside the main hub: Settings tab.
 * Delegates directly to the single unified [ShinobiSettingsContent] experience
 * so there is no duplicated settings UI between the Hub and the Home Screen.
 */
@Composable
fun SettingsHubScreen(
    uiState: LauncherUiState,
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
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onClearCaches: () -> Unit
) {
    ShinobiSettingsContent(
        uiState = uiState,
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
        onOpenHub = null,
        onSelectDefaultMusicApp = onSelectDefaultMusicApp,
        onRefreshCaches = onClearCaches
    )
}
