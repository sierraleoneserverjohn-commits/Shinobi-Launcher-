package com.shinobi.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinobi.launcher.core.system.HomeRoleManager
import com.shinobi.launcher.navigation.LauncherNavHost
import com.shinobi.launcher.theme.compose.ShinobiComposeTheme
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val homeRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val launchedAsSystemHome = intent?.hasCategory(Intent.CATEGORY_HOME) == true

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ShinobiComposeTheme(themePack = uiState.activeTheme) {
                if (!uiState.isReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ShinobiTokens.BgObsidian)
                    )
                } else {
                    LauncherNavHost(
                        uiState = uiState,
                        launchedAsSystemHome = launchedAsSystemHome,
                        onApplyTheme = viewModel::applyTheme,
                        onCompleteOnboarding = viewModel::completeOnboarding,
                        onToggleSaveTheme = viewModel::toggleSavedTheme,
                        onRecordThemeViewed = viewModel::recordThemeViewed,
                        onRequestDefaultHome = ::requestDefaultHomeRole,
                        onOpenHomeSettings = { HomeRoleManager.openHomeSettingsFallback(this) },
                        onUpdateSettings = viewModel::updateSettings,
                        onLaunchShortcut = viewModel::launchShortcut,
                        onLaunchApp = viewModel::launchApp,
                        onSearchChange = viewModel::updateSearchQuery,
                        onClearSearch = viewModel::clearSearchQuery,
                        onRefreshCaches = viewModel::clearIconCache,
                        onClearFeedback = viewModel::clearFeedback
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultHomeStatus()
        viewModel.refreshShortcuts()
    }

    private fun requestDefaultHomeRole() {
        val intent = HomeRoleManager.createRequestHomeRoleIntent(this)
        runCatching { homeRoleLauncher.launch(intent) }
            .onFailure { HomeRoleManager.openHomeSettingsFallback(this) }
    }
}
