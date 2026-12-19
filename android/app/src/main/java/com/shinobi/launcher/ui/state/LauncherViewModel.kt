package com.shinobi.launcher.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shinobi.launcher.ShinobiLauncherApp
import com.shinobi.launcher.core.data.AssetPresenceChecker
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.DeviceStatus
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.ResolvedShortcut
import com.shinobi.launcher.core.system.HomeRoleManager
import com.shinobi.launcher.theme.ShinobiThemePack
import com.shinobi.launcher.theme.ThemePackRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isReady: Boolean = false,
    val settings: LauncherSettings = LauncherSettings(),
    val activeTheme: ShinobiThemePack = ThemePackRegistry.defaultPack,
    val availableThemes: List<ShinobiThemePack> = ThemePackRegistry.availablePacks,
    val isDefaultHome: Boolean = false,
    val installedApps: List<AppEntry> = emptyList(),
    val isLoadingApps: Boolean = false,
    val appSearchQuery: String = "",
    val shortcuts: List<ResolvedShortcut> = emptyList(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val hasRealHomeWallpaper: Boolean = false,
    val hasRealHeroCutout: Boolean = false,
    val lastFeedbackMessage: String? = null
) {
    val filteredApps: List<AppEntry>
        get() {
            val q = appSearchQuery.trim().lowercase()
            if (q.isEmpty()) return installedApps
            return installedApps.filter {
                it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ShinobiLauncherApp
    private val preferences = app.preferences
    private val appRepository = app.appRepository
    private val shortcutResolver = app.shortcutResolver
    private val deviceStatusProvider = app.deviceStatusProvider

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _appSearchQuery = MutableStateFlow("")
    private val _isDefaultHome = MutableStateFlow(HomeRoleManager.isDefaultHomeLauncher(app))
    private val _shortcuts = MutableStateFlow<List<ResolvedShortcut>>(emptyList())
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    private val _isReady = MutableStateFlow(false)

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
        _isLoadingApps,
        _appSearchQuery,
        _isDefaultHome,
        _shortcuts,
        _deviceStatus,
        _feedbackMessage,
        _isReady
    ) { values ->
        val settings = values[0] as LauncherSettings
        @Suppress("UNCHECKED_CAST")
        val apps = values[1] as List<AppEntry>
        val loadingApps = values[2] as Boolean
        val search = values[3] as String
        val defaultHome = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val shortcuts = values[5] as List<ResolvedShortcut>
        val deviceStatus = values[6] as DeviceStatus
        val feedback = values[7] as String?
        val ready = values[8] as Boolean

        val activeTheme = ThemePackRegistry.findById(settings.activeThemeId)
        val hasWallpaper = AssetPresenceChecker.exists(app, activeTheme.assets.homeWallpaperAssetPath)
        val hasCutout = AssetPresenceChecker.exists(app, activeTheme.assets.heroCharacterCutoutAssetPath)

        LauncherUiState(
            isReady = ready,
            settings = settings,
            activeTheme = activeTheme,
            availableThemes = ThemePackRegistry.availablePacks,
            isDefaultHome = defaultHome,
            installedApps = apps,
            isLoadingApps = loadingApps,
            appSearchQuery = search,
            shortcuts = shortcuts,
            deviceStatus = deviceStatus,
            hasRealHomeWallpaper = hasWallpaper,
            hasRealHeroCutout = hasCutout,
            lastFeedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect {
                _isReady.value = true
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

        refreshShortcuts()
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = HomeRoleManager.isDefaultHomeLauncher(app)
    }

    fun refreshShortcuts() {
        _shortcuts.value = shortcutResolver.resolveAllShortcuts()
    }

    fun refreshInstalledApps(includeSystemApps: Boolean = _settings.value.showSystemAppsInDrawer) {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = appRepository.loadInstalledApps(includeSystemApps)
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

    fun launchApp(entry: AppEntry): Boolean {
        val ok = appRepository.launchApp(entry)
        if (!ok) {
            _feedbackMessage.value = "Could not open ${entry.label}"
        }
        return ok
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
                val next = current.savedThemeIds.toMutableSet()
                if (!next.add(themeId)) {
                    next.remove(themeId)
                    _feedbackMessage.value = "Removed from Saved"
                } else {
                    _feedbackMessage.value = "Saved to your collection"
                }
                current.copy(savedThemeIds = next)
            }
        }
    }

    fun recordThemeViewed(themeId: String) {
        viewModelScope.launch {
            preferences.updateSettings { current ->
                val updated = listOf(themeId) + current.recentlyViewedThemeIds.filterNot { it == themeId }
                current.copy(recentlyViewedThemeIds = updated.take(10))
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearIconCache() {
        appRepository.clearIconCache()
        AssetPresenceChecker.clearCache()
        refreshInstalledApps()
        _feedbackMessage.value = "Icon & artwork cache refreshed"
    }
}
