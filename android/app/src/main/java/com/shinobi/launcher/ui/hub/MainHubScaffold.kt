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
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.ui.designsystem.MainTab
import com.shinobi.launcher.ui.designsystem.ShinobiBottomBar
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Persistent 5-destination hub shell hosting:
 * Discover · Themes · Downloads · Saved · Settings
 */
@Composable
fun MainHubScaffold(
    uiState: LauncherUiState,
    onOpenThemeDetail: (ShinobiThemePack) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenHomeLauncher: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenLauncherSettings: () -> Unit = {},
    onClearCaches: () -> Unit,
    onClearFeedback: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(MainTab.DISCOVER) }
    var focusThemesSearch by rememberSaveable { mutableStateOf(false) }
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
                        onOpenSearch = {
                            focusThemesSearch = true
                            activeTab = MainTab.THEMES
                        },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onToggleSave = onToggleSave,
                        onOpenHomeLauncher = onOpenHomeLauncher
                    )

                    MainTab.THEMES -> ThemesScreen(
                        uiState = uiState,
                        autoFocusSearch = focusThemesSearch,
                        onSearchFocusedConsumed = { focusThemesSearch = false },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onToggleSave = onToggleSave
                    )

                    MainTab.DOWNLOADS -> DownloadsScreen(
                        uiState = uiState,
                        onOpenInstalledTheme = { onOpenThemeDetail(uiState.activeTheme) }
                    )

                    MainTab.SAVED -> SavedScreen(
                        uiState = uiState,
                        onExploreThemes = { activeTab = MainTab.THEMES },
                        onOpenThemeDetail = onOpenThemeDetail,
                        onRemoveSaved = onToggleSave
                    )

                    MainTab.SETTINGS -> SettingsHubScreen(
                        uiState = uiState,
                        onUpdateSettings = onUpdateSettings,
                        onRequestDefaultHome = onRequestDefaultHome,
                        onOpenHomeLauncher = onOpenHomeLauncher,
                        onOpenLauncherSettings = onOpenLauncherSettings,
                        onClearCaches = onClearCaches
                    )
                }
            }
        }
    }
}
