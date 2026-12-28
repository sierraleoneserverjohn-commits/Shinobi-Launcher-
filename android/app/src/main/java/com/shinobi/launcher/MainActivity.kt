package com.shinobi.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinobi.launcher.core.system.HomeRoleManager
import com.shinobi.launcher.navigation.LauncherNavHost
import com.shinobi.launcher.theme.compose.ShinobiComposeTheme
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherViewModel

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_HUB = "com.shinobi.launcher.EXTRA_OPEN_HUB"
    }

    private val viewModel: LauncherViewModel by viewModels()
    private var homePressPulse by mutableIntStateOf(0)
    private var openHubPulse by mutableIntStateOf(0)

    private val homeRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshInstalledApps()
            viewModel.refreshShortcuts()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        registerPackageReceiver()

        val launchedToHub = intent?.getBooleanExtra(EXTRA_OPEN_HUB, false) == true
        val launchedAsSystemHome = !launchedToHub && intent?.hasCategory(Intent.CATEGORY_HOME) == true

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val wallpaperApplyState by viewModel.wallpaperApplyState.collectAsStateWithLifecycle()
            val updateState by viewModel.updateState.collectAsStateWithLifecycle()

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
                        appPackageName = packageName,
                        launchedAsSystemHome = launchedAsSystemHome,
                        launchedToHub = launchedToHub,
                        homePressPulse = homePressPulse,
                        openHubPulse = openHubPulse,
                        onApplyTheme = viewModel::applyTheme,
                        onCompleteOnboarding = viewModel::completeOnboarding,
                        onToggleSaveTheme = viewModel::toggleSavedTheme,
                        onRecordThemeViewed = viewModel::recordThemeViewed,
                        onRequestDefaultHome = ::requestDefaultHomeRole,
                        onOpenHomeSettings = { HomeRoleManager.openHomeSettingsFallback(this) },
                        onUpdateSettings = viewModel::updateSettings,
                        onAddHomePage = { viewModel.addHomePage() },
                        onRemoveHomePage = viewModel::removeHomePage,
                        onSetDefaultHomePage = viewModel::setDefaultHomePage,
                        onMoveHomePage = viewModel::moveHomePage,
                        onPinAppToHomePage = viewModel::placeAppOnHomePage,
                        onPlaceAppOnPageAt = viewModel::placeAppOnPageAt,
                        onCreatePageAndPlaceApp = viewModel::createPageAndPlaceApp,
                        onReorderShortcutOnPage = viewModel::reorderShortcutOnPage,
                        onMoveShortcutBetweenPagesAt = viewModel::moveShortcutBetweenPagesAt,
                        onCreatePageAndMoveShortcut = viewModel::createPageAndMoveShortcut,
                        onRemoveShortcutFromHomePage = viewModel::removeShortcutFromHomePage,
                        onAssignHomeCardSlot = viewModel::assignHomeCardSlot,
                        onResetHomeCardSlot = viewModel::resetHomeCardSlot,
                        onAssignOrbitSlot = viewModel::assignOrbitSlot,
                        onResetOrbitSlot = viewModel::resetOrbitSlot,
                        onSetHomeGrid = viewModel::setHomeGrid,
                        onSetPageTransitionStyle = viewModel::setPageTransitionStyle,
                        onSelectDefaultMusicApp = viewModel::setDefaultMusicApp,
                        onLaunchShortcut = viewModel::launchShortcut,
                        onLaunchApp = viewModel::launchApp,
                        onOpenAppInfo = viewModel::openAppInfo,
                        onSearchChange = viewModel::updateSearchQuery,
                        onClearSearch = viewModel::clearSearchQuery,
                        wallpaperApplyState = wallpaperApplyState,
                        onApplySystemWallpaper = viewModel::applySystemWallpaper,
                        onClearWallpaperApplyResult = viewModel::clearWallpaperApplyResult,
                        onToggleFavoriteWallpaper = viewModel::toggleFavoriteWallpaper,
                        onRecordWallpaperViewed = viewModel::recordWallpaperViewed,
                        updateState = updateState,
                        onCheckForUpdates = viewModel::checkForUpdates,
                        onDownloadUpdate = viewModel::downloadUpdate,
                        onCancelUpdateDownload = viewModel::cancelUpdateDownload,
                        onInstallUpdate = viewModel::installDownloadedUpdate,
                        onOpenInstallPermission = viewModel::openInstallPermissionSettings,
                        onResetUpdateState = viewModel::resetUpdateState,
                        onRefreshCaches = viewModel::clearIconCache,
                        onClearFeedback = viewModel::clearFeedback
                    )
                }
            }
        }
    }

    /**
     * With launchMode="singleTask", pressing the Android Home button or tapping the
     * Shinobi Hub launcher shortcut invokes onNewIntent instead of onCreate.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_HUB, false)) {
            openHubPulse++
        } else if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressPulse++
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultHomeStatus()
        viewModel.refreshMusicCandidates()
        viewModel.refreshShortcuts()
        viewModel.refreshInstallPermissionState()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageChangeReceiver) }
        super.onDestroy()
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageChangeReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packageChangeReceiver, filter)
        }
    }

    private fun requestDefaultHomeRole() {
        val intent = HomeRoleManager.createRequestHomeRoleIntent(this)
        runCatching { homeRoleLauncher.launch(intent) }
            .onFailure { HomeRoleManager.openHomeSettingsFallback(this) }
    }
}
