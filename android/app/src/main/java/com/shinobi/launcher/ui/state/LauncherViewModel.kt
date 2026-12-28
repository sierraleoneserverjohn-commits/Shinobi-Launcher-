package com.shinobi.launcher.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shinobi.launcher.ShinobiLauncherApp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.domain.ShinobiDomainLogic
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.HomeCardSlotId
import com.shinobi.launcher.core.model.HomePageShortcut
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.OrbitSlotId
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.core.model.WallpaperApplyResult
import com.shinobi.launcher.core.model.WallpaperItem
import com.shinobi.launcher.core.model.WallpaperTarget
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.core.system.HomeRoleManager
import com.shinobi.launcher.core.system.WallpaperApplier
import com.shinobi.launcher.core.update.UpdateInstaller
import com.shinobi.launcher.core.update.UpdateManager
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateStatus
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ThemePackRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class WallpaperApplyUiState(
    val isApplying: Boolean = false,
    val result: WallpaperApplyResult? = null
)

data class LauncherUiState(
    val isReady: Boolean = false,
    val settings: LauncherSettings = LauncherSettings(),
    val activeTheme: ShinobiThemePack = ThemePackRegistry.defaultPack,
    val availableThemes: List<ShinobiThemePack> = ThemePackRegistry.availablePacks,
    val isDefaultHome: Boolean = false,
    val installedApps: List<AppEntry> = emptyList(),
    val musicAppCandidates: List<AppEntry> = emptyList(),
    val isLoadingApps: Boolean = false,
    val appSearchQuery: String = "",
    val shortcuts: List<ResolvedShortcut> = emptyList(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val hasRealHomeWallpaper: Boolean = false,
    val hasRealHeroCutout: Boolean = false,
    val missingAssetCount: Int = 0,
    val lastFeedbackMessage: String? = null
) {
    val filteredApps: List<AppEntry>
        get() = ShinobiDomainLogic.filterApps(installedApps, appSearchQuery)
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ShinobiLauncherApp
    private val preferences = app.preferences
    private val appRepository = app.appRepository
    private val shortcutResolver = app.shortcutResolver
    private val deviceStatusProvider = app.deviceStatusProvider

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _musicAppCandidates = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _appSearchQuery = MutableStateFlow("")
    private val _isDefaultHome = MutableStateFlow(false)
    private val _shortcuts = MutableStateFlow<List<ResolvedShortcut>>(emptyList())
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    private val _isReady = MutableStateFlow(false)
    private val _assetStatus = MutableStateFlow(Triple(false, false, 0))
    private val _wallpaperApplyState = MutableStateFlow(WallpaperApplyUiState())
    val wallpaperApplyState: StateFlow<WallpaperApplyUiState> = _wallpaperApplyState

    private val _updateState = MutableStateFlow(
        UpdateUiState(configuredRepo = BuildConfig.UPDATE_REPO)
    )
    val updateState: StateFlow<UpdateUiState> = _updateState
    private var updateDownloadJob: Job? = null

    private val _settings = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherSettings()
    )

    private val _deviceStatus = deviceStatusProvider.observeDeviceStatus().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeviceStatus()
    )

    val uiState: StateFlow<LauncherUiState> = combine(
        _settings,
        _installedApps,
        _musicAppCandidates,
        _isLoadingApps,
        _appSearchQuery,
        _isDefaultHome,
        _shortcuts,
        _deviceStatus,
        _assetStatus,
        _feedbackMessage,
        _isReady
    ) { values ->
        val settings = values[0] as LauncherSettings
        @Suppress("UNCHECKED_CAST")
        val apps = values[1] as List<AppEntry>
        @Suppress("UNCHECKED_CAST")
        val musicCandidates = values[2] as List<AppEntry>
        val loadingApps = values[3] as Boolean
        val search = values[4] as String
        val defaultHome = values[5] as Boolean
        @Suppress("UNCHECKED_CAST")
        val shortcuts = values[6] as List<ResolvedShortcut>
        val deviceStatus = values[7] as DeviceStatus
        @Suppress("UNCHECKED_CAST")
        val assetInfo = values[8] as Triple<Boolean, Boolean, Int>
        val feedback = values[9] as String?
        val ready = values[10] as Boolean

        val activeTheme = ThemePackRegistry.findById(settings.activeThemeId)

        LauncherUiState(
            isReady = ready,
            settings = settings,
            activeTheme = activeTheme,
            availableThemes = ThemePackRegistry.availablePacks,
            isDefaultHome = defaultHome,
            installedApps = apps,
            musicAppCandidates = musicCandidates,
            isLoadingApps = loadingApps,
            appSearchQuery = search,
            shortcuts = shortcuts,
            deviceStatus = deviceStatus,
            hasRealHomeWallpaper = assetInfo.first,
            hasRealHeroCutout = assetInfo.second,
            missingAssetCount = assetInfo.third,
            lastFeedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshDefaultHomeStatus()

        viewModelScope.launch {
            preferences.settingsFlow.collect {
                _isReady.value = true
            }
        }

        // Check active theme asset presence on IO thread whenever theme changes.
        viewModelScope.launch {
            preferences.settingsFlow
                .map { it.activeThemeId }
                .distinctUntilChanged()
                .collect { themeId ->
                    checkAssetsForTheme(themeId)
                }
        }

        // Reload installed apps whenever the user toggles "Show system apps".
        viewModelScope.launch {
            preferences.settingsFlow
                .map { it.showSystemAppsInDrawer }
                .distinctUntilChanged()
                .collect { includeSystem ->
                    refreshInstalledApps(includeSystem)
                }
        }

        // Re-resolve shortcuts whenever the user changes Default Music App.
        viewModelScope.launch {
            preferences.settingsFlow
                .map { it.defaultMusicAppPackage }
                .distinctUntilChanged()
                .collect { preferredMusicPkg ->
                    refreshShortcuts(preferredMusicPkg)
                }
        }

        refreshMusicCandidates()
    }

    private fun checkAssetsForTheme(themeId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val activeTheme = ThemePackRegistry.findById(themeId)
            val hasWallpaper = AssetPresenceChecker.exists(app, activeTheme.assets.homeWallpaperAssetPath)
            val hasCutout = AssetPresenceChecker.exists(app, activeTheme.assets.heroCharacterCutoutAssetPath)
            val report = AssetPresenceChecker.validateThemePack(app, activeTheme)
            _assetStatus.value = Triple(hasWallpaper, hasCutout, report.missingAssets.size)
        }
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = HomeRoleManager.isDefaultHomeLauncher(app)
    }

    fun refreshShortcuts(preferredMusicPackage: String? = _settings.value.defaultMusicAppPackage) {
        viewModelScope.launch {
            _shortcuts.value = withContext(Dispatchers.IO) {
                shortcutResolver.resolveAllShortcuts(preferredMusicPackage)
            }
        }
    }

    fun refreshMusicCandidates() {
        viewModelScope.launch {
            _musicAppCandidates.value = appRepository.loadMusicPlayerApps()
        }
    }

    fun refreshInstalledApps(includeSystemApps: Boolean = _settings.value.showSystemAppsInDrawer) {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = appRepository.loadInstalledApps(includeSystemApps)
            _musicAppCandidates.value = appRepository.loadMusicPlayerApps()
            _isLoadingApps.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _appSearchQuery.value = query
    }

    fun clearSearchQuery() {
        _appSearchQuery.value = ""
    }

    fun applyTheme(themeId: String) {
        viewModelScope.launch {
            val pack = ThemePackRegistry.findById(themeId)
            preferences.setActiveThemeId(pack.themeId)
            _feedbackMessage.value = "Applied ${pack.characterName} — ${pack.transformationName}"
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            preferences.updateSettings(transform)
        }
    }

    fun setDefaultMusicApp(packageName: String?) {
        val cleanPkg = packageName?.trim()?.takeIf { it.isNotEmpty() }
        viewModelScope.launch {
            preferences.updateSettings { current ->
                current.copy(defaultMusicAppPackage = cleanPkg)
            }
            refreshShortcuts(cleanPkg)
            val chosenLabel = cleanPkg?.let { pkg ->
                _musicAppCandidates.value.firstOrNull { it.packageName == pkg }?.label
                    ?: _installedApps.value.firstOrNull { it.packageName == pkg }?.label
                    ?: pkg
            }
            _feedbackMessage.value = if (chosenLabel != null) {
                "Default Music App set to $chosenLabel"
            } else {
                "Default Music App reset to System Default"
            }
        }
    }

    fun launchApp(entry: AppEntry): Boolean {
        if (entry.isFrozen) {
            _feedbackMessage.value = "${entry.label} is frozen or disabled"
            return false
        }
        val ok = appRepository.launchApp(entry)
        if (!ok) {
            _feedbackMessage.value = "Could not open ${entry.label}"
        }
        return ok
    }

    fun openAppInfo(packageName: String) {
        val ok = appRepository.openAppInfo(packageName)
        if (!ok) {
            _feedbackMessage.value = "Could not open App Info settings"
        }
    }

    fun launchShortcut(shortcut: ResolvedShortcut): Boolean {
        if (!shortcut.isAvailable) {
            _feedbackMessage.value = "${shortcut.label} app not found on this device"
            return false
        }
        val ok = shortcutResolver.launch(shortcut)
        if (!ok) {
            _feedbackMessage.value = "Could not launch ${shortcut.label}"
        }
        return ok
    }

    fun toggleSavedTheme(themeId: String) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = ShinobiDomainLogic.toggleSavedTheme(current.savedThemeIds, themeId)
                _feedbackMessage.value = if (result.isNowSaved) {
                    "Saved to your collection"
                } else {
                    "Removed from Saved"
                }
                current.copy(savedThemeIds = result.updatedSavedIds)
            }
        }
    }

    fun recordThemeViewed(themeId: String) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                current.copy(
                    recentlyViewedThemeIds = ShinobiDomainLogic.recordRecentlyViewed(
                        current.recentlyViewedThemeIds,
                        themeId
                    )
                )
            }
        }
    }

    fun addHomePage(customTitle: String? = null) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.addPage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    customTitle = customTitle
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun removeHomePage(pageIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.removeEmptyPage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    pageIndex = pageIndex
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun setDefaultHomePage(pageIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.setDefaultPage(
                    pages = current.homePages,
                    targetIndex = pageIndex
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun moveHomePage(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.movePage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    fromIndex = fromIndex,
                    toIndex = toIndex
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun placeAppOnHomePage(entry: AppEntry, pageIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val shortcut = HomePageShortcut(
                    packageName = entry.packageName,
                    activityName = entry.activityName,
                    label = entry.label
                )
                val result = HomeLayoutLogic.placeShortcut(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    pageIndex = pageIndex,
                    shortcut = shortcut,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun moveShortcutBetweenPages(fromPageIndex: Int, shortcutKey: String, toPageIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.moveShortcutToPage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    fromPageIndex = fromPageIndex,
                    shortcutKey = shortcutKey,
                    toPageIndex = toPageIndex,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun removeShortcutFromHomePage(
        pageIndex: Int,
        shortcutKey: String,
        feedbackOverride: String? = null
    ) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.removeShortcutFromPage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    pageIndex = pageIndex,
                    shortcutKey = shortcutKey
                )
                val cleaned = if (result.changed) {
                    HomeLayoutLogic.cleanupEmptyOverflowPage(
                        pages = result.pages,
                        defaultPageIndex = result.defaultPageIndex,
                        candidatePageIndex = pageIndex
                    )
                } else {
                    result
                }
                _feedbackMessage.value = feedbackOverride ?: result.message
                current.copy(
                    homePages = cleaned.pages,
                    defaultHomePageIndex = cleaned.defaultPageIndex
                )
            }
        }
    }

    fun setHomeGrid(columns: Int, rows: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                current.copy(
                    homeGridColumns = HomeLayoutLogic.clampGridColumns(columns),
                    homeGridRows = HomeLayoutLogic.clampGridRows(rows)
                )
            }
        }
    }

    fun setPageTransitionStyle(style: PageTransitionStyle) {
        viewModelScope.launch {
            preferences.updateSettings { it.copy(pageTransitionStyle = style) }
        }
    }

    fun reorderShortcutOnPage(pageIndex: Int, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.reorderShortcutOnPage(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    pageIndex = pageIndex,
                    fromIndex = fromIndex,
                    toIndex = toIndex
                )
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun placeAppOnPageAt(entry: AppEntry, pageIndex: Int, targetIndex: Int) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val shortcut = HomePageShortcut(
                    packageName = entry.packageName,
                    activityName = entry.activityName,
                    label = entry.label
                )
                val result = HomeLayoutLogic.placeShortcutAt(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    pageIndex = pageIndex,
                    shortcut = shortcut,
                    targetIndex = targetIndex,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun createPageAndPlaceApp(entry: AppEntry) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val shortcut = HomePageShortcut(
                    packageName = entry.packageName,
                    activityName = entry.activityName,
                    label = entry.label
                )
                val result = HomeLayoutLogic.createPageAndPlaceShortcut(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    shortcut = shortcut,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun createPageAndMoveShortcut(fromPageIndex: Int, shortcutKey: String) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.createPageAndMoveShortcut(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    fromPageIndex = fromPageIndex,
                    shortcutKey = shortcutKey,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = result.pages,
                    defaultHomePageIndex = result.defaultPageIndex
                )
            }
        }
    }

    fun moveShortcutBetweenPagesAt(
        fromPageIndex: Int,
        shortcutKey: String,
        toPageIndex: Int,
        targetIndex: Int
    ) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val result = HomeLayoutLogic.moveShortcutToPageAt(
                    pages = current.homePages,
                    defaultPageIndex = current.defaultHomePageIndex,
                    fromPageIndex = fromPageIndex,
                    shortcutKey = shortcutKey,
                    toPageIndex = toPageIndex,
                    targetIndex = targetIndex,
                    maxPerPage = current.homeGridColumns * current.homeGridRows
                )
                val cleaned = if (result.changed && fromPageIndex != toPageIndex) {
                    HomeLayoutLogic.cleanupEmptyOverflowPage(
                        pages = result.pages,
                        defaultPageIndex = result.defaultPageIndex,
                        candidatePageIndex = fromPageIndex
                    )
                } else {
                    result
                }
                _feedbackMessage.value = result.message
                current.copy(
                    homePages = cleaned.pages,
                    defaultHomePageIndex = cleaned.defaultPageIndex
                )
            }
        }
    }

    fun assignHomeCardSlot(slotId: HomeCardSlotId, entry: AppEntry) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updatedSlots = HomeLayoutLogic.assignCardSlot(
                    slots = current.homeCardSlots,
                    slotId = slotId,
                    packageName = entry.packageName,
                    activityName = entry.activityName,
                    label = entry.label
                )
                _feedbackMessage.value = "Assigned ${entry.label} to ${slotId.defaultTitle} card"
                current.copy(homeCardSlots = updatedSlots)
            }
        }
    }

    fun resetHomeCardSlot(slotId: HomeCardSlotId) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updatedSlots = HomeLayoutLogic.resetCardSlot(
                    slots = current.homeCardSlots,
                    slotId = slotId
                )
                _feedbackMessage.value = "Reset ${slotId.defaultTitle} card to default"
                current.copy(homeCardSlots = updatedSlots)
            }
        }
    }

    fun assignOrbitSlot(slotId: OrbitSlotId, entry: AppEntry) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updatedSlots = HomeLayoutLogic.assignOrbitSlot(
                    slots = current.kuramaOrbitSlots,
                    slotId = slotId,
                    packageName = entry.packageName,
                    activityName = entry.activityName,
                    label = entry.label
                )
                _feedbackMessage.value = "Assigned ${entry.label} to Chakra Orbit"
                current.copy(kuramaOrbitSlots = updatedSlots)
            }
        }
    }

    fun resetOrbitSlot(slotId: OrbitSlotId) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updatedSlots = HomeLayoutLogic.resetOrbitSlot(
                    slots = current.kuramaOrbitSlots,
                    slotId = slotId
                )
                _feedbackMessage.value = "Reset ${slotId.defaultTitle} orbit slot"
                current.copy(kuramaOrbitSlots = updatedSlots)
            }
        }
    }

    fun applySystemWallpaper(wallpaper: WallpaperItem, target: WallpaperTarget) {
        if (_wallpaperApplyState.value.isApplying) return
        viewModelScope.launch {
            _wallpaperApplyState.value = WallpaperApplyUiState(isApplying = true, result = null)
            val result = WallpaperApplier.applyWallpaper(app, wallpaper, target)
            _wallpaperApplyState.value = WallpaperApplyUiState(isApplying = false, result = result)
            _feedbackMessage.value = when (result) {
                is WallpaperApplyResult.Success -> result.message
                is WallpaperApplyResult.Failure -> result.message
            }
        }
    }

    fun clearWallpaperApplyResult() {
        _wallpaperApplyState.value = _wallpaperApplyState.value.copy(result = null)
    }

    fun toggleFavoriteWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updated = current.favoriteWallpaperIds.toMutableSet()
                val added = if (updated.contains(wallpaperId)) {
                    updated.remove(wallpaperId)
                    false
                } else {
                    updated.add(wallpaperId)
                    true
                }
                _feedbackMessage.value = if (added) {
                    "Saved wallpaper to Favourites"
                } else {
                    "Removed wallpaper from Favourites"
                }
                current.copy(favoriteWallpaperIds = updated)
            }
        }
    }

    fun recordWallpaperViewed(wallpaperId: String) {
        if (wallpaperId.isBlank()) return
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updated = (listOf(wallpaperId) + current.recentlyViewedWallpaperIds.filterNot { it == wallpaperId })
                    .take(24)
                current.copy(recentlyViewedWallpaperIds = updated)
            }
        }
    }

    fun checkForUpdates() {
        if (_updateState.value.status is UpdateStatus.Checking ||
            _updateState.value.status is UpdateStatus.Downloading
        ) return

        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(status = UpdateStatus.Checking)
            val result = UpdateManager.checkForUpdates(app)
            _updateState.value = UpdateUiState(
                status = result,
                lastCheckedEpochMs = System.currentTimeMillis(),
                configuredRepo = BuildConfig.UPDATE_REPO
            )
        }
    }

    fun downloadUpdate(release: UpdateReleaseInfo) {
        if (updateDownloadJob?.isActive == true) return
        val wifiOnly = _settings.value.wifiOnlyDownloads
        updateDownloadJob = viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                status = UpdateStatus.Downloading(release, 0L, release.apkSizeBytes)
            )
            val result = UpdateManager.downloadAndVerifyUpdate(
                context = app,
                release = release,
                wifiOnly = wifiOnly,
                onProgress = { downloaded, total ->
                    _updateState.value = _updateState.value.copy(
                        status = UpdateStatus.Downloading(release, downloaded, total)
                    )
                },
                onVerifying = {
                    _updateState.value = _updateState.value.copy(
                        status = UpdateStatus.Verifying(release)
                    )
                }
            )
            _updateState.value = _updateState.value.copy(status = result)
        }
    }

    fun cancelUpdateDownload() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        UpdateManager.cleanupDownloadedApk(app)
        _updateState.value = _updateState.value.copy(status = UpdateStatus.Idle)
        _feedbackMessage.value = "Update download canceled"
    }

    fun installDownloadedUpdate(release: UpdateReleaseInfo, apkPath: String) {
        val result = UpdateInstaller.launchSystemInstaller(app, File(apkPath))
        result.onFailure { err ->
            if (!UpdateInstaller.canInstallPackages(app)) {
                _updateState.value = _updateState.value.copy(
                    status = UpdateStatus.PermissionRequired(
                        release = release,
                        apkPath = apkPath,
                        message = err.message ?: "Enable \"Install unknown apps\" for Shinobi Launcher to continue."
                    )
                )
            } else {
                _updateState.value = _updateState.value.copy(
                    status = UpdateStatus.Error(
                        title = "Could not open installer",
                        message = err.message ?: "Android rejected launching the package installer."
                    )
                )
            }
        }
    }

    fun refreshInstallPermissionState() {
        val current = _updateState.value.status
        if (current is UpdateStatus.PermissionRequired && UpdateInstaller.canInstallPackages(app)) {
            _updateState.value = _updateState.value.copy(
                status = UpdateStatus.ReadyToInstall(
                    release = current.release,
                    apkPath = current.apkPath,
                    signatureVerified = true
                )
            )
        }
    }

    fun openInstallPermissionSettings() {
        UpdateInstaller.openInstallPermissionSettings(app)
    }

    fun resetUpdateState() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _updateState.value = _updateState.value.copy(status = UpdateStatus.Idle)
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearIconCache() {
        appRepository.clearIconCache()
        AssetPresenceChecker.clearCache()
        checkAssetsForTheme(_settings.value.activeThemeId)
        refreshInstalledApps()
        _feedbackMessage.value = "Icon & artwork cache refreshed"
    }
}
