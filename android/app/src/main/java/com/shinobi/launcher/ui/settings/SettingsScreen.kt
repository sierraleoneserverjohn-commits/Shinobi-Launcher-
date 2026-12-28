package com.shinobi.launcher.ui.settings

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.BuildConfig
import com.shinobi.launcher.R
import com.shinobi.launcher.core.domain.HomeLayoutLogic
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.AppEntry
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DockStyle
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.GridSpacingScale
import com.shinobi.launcher.core.model.HomeShortcutType
import com.shinobi.launcher.core.model.IconSizeScale
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PageTransitionStyle
import com.shinobi.launcher.core.model.PerformanceMode
import com.shinobi.launcher.core.update.UpdateReleaseInfo
import com.shinobi.launcher.core.update.UpdateStatus
import com.shinobi.launcher.core.update.UpdateUiState
import com.shinobi.launcher.theme.HomeLayoutVariant
import com.shinobi.launcher.theme.compose.LocalShinobiThemePack
import com.shinobi.launcher.ui.components.SageModeAppIcon
import com.shinobi.launcher.ui.designsystem.ShinobiArtworkContainer
import com.shinobi.launcher.ui.designsystem.ShinobiConfirmDialog
import com.shinobi.launcher.ui.designsystem.ShinobiFullLogo
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * The 9 focused Settings categories replacing the old monolithic scroll list.
 */
enum class SettingsCategory(
    val title: String,
    val description: String,
    @DrawableRes val iconRes: Int
) {
    GENERAL("General", "Default launcher, Home access & music app", R.drawable.ic_ui_home),
    APPEARANCE("Appearance & Themes", "Theme, wallpapers & active character controls", R.drawable.ic_ui_palette),
    HOME_SCREEN("Home Screen", "Pages, grid layout, spacing & transitions", R.drawable.ic_ui_tune),
    APP_DRAWER("App Drawer", "Columns, appearance, labels & system apps", R.drawable.ic_ui_explore),
    WIDGETS("Widgets", "Clock, Chakra Reserve, date & media bar", R.drawable.ic_ui_auto_awesome),
    ANIMATIONS("Animations & Effects", "Particle intensity & motion preferences", R.drawable.ic_ui_animation),
    PERFORMANCE("Performance", "Battery Saver, rendering & cache cleanup", R.drawable.ic_ui_delete_sweep),
    UPDATES("Updates", "Check releases, checksums & install updates", R.drawable.ic_ui_cloud_download),
    ABOUT("About Shinobi Launcher", "Version, build info, privacy & licenses", R.drawable.ic_ui_info)
}

/**
 * Standalone Settings route reached from the live Home screen (e.g., Customize card).
 * Delegates to the single unified [ShinobiSettingsContent] experience.
 */
@Composable
fun SettingsScreen(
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
    onOpenThemeGallery: () -> Unit,
    onOpenWallpapers: () -> Unit = onOpenThemeGallery,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit = { _, _ -> },
    onOpenInstallPermission: () -> Unit = {},
    onResetUpdateState: () -> Unit = {},
    onRefreshCaches: () -> Unit,
    onBack: () -> Unit
) {
    ShinobiSettingsContent(
        uiState = uiState,
        updateState = updateState,
        showBackButton = true,
        onBack = onBack,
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
        onOpenThemes = onOpenThemeGallery,
        onOpenWallpapers = onOpenWallpapers,
        onOpenHub = onOpenThemeGallery,
        onSelectDefaultMusicApp = onSelectDefaultMusicApp,
        onCheckForUpdates = onCheckForUpdates,
        onDownloadUpdate = onDownloadUpdate,
        onCancelUpdateDownload = onCancelUpdateDownload,
        onInstallUpdate = onInstallUpdate,
        onOpenInstallPermission = onOpenInstallPermission,
        onResetUpdateState = onResetUpdateState,
        onRefreshCaches = onRefreshCaches
    )
}

/**
 * Unified 9-section Settings Hub with dedicated sub-pages.
 * Preserves every existing preference and DataStore key while eliminating clutter.
 */
@Composable
fun ShinobiSettingsContent(
    uiState: LauncherUiState,
    updateState: UpdateUiState = UpdateUiState(configuredRepo = BuildConfig.UPDATE_REPO),
    showBackButton: Boolean,
    onBack: (() -> Unit)? = null,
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
    onOpenHub: (() -> Unit)? = null,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onDownloadUpdate: (UpdateReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: (UpdateReleaseInfo, String) -> Unit = { _, _ -> },
    onOpenInstallPermission: () -> Unit = {},
    onResetUpdateState: () -> Unit = {},
    onRefreshCaches: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val settings = uiState.settings
    val context = LocalContext.current

    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val activeCategory = remember(selectedCategoryName) {
        selectedCategoryName?.let { name ->
            SettingsCategory.entries.firstOrNull { it.name == name }
        }
    }

    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showMusicAppPickerDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = activeCategory != null) {
        selectedCategoryName = null
    }

    val pages = HomeLayoutLogic.normalize(settings.homePages, settings.defaultHomePageIndex).first
    val safeDefaultIndex = HomeLayoutLogic.clampDefaultPageIndex(settings.defaultHomePageIndex, pages.size)

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateSettings { it.copy(customWallpaperUri = uri.toString()) }
        }
    }

    val showHeaderBack = activeCategory != null || (showBackButton && onBack != null)
    val handleHeaderBack: () -> Unit = {
        if (activeCategory != null) {
            selectedCategoryName = null
        } else {
            onBack?.invoke()
        }
    }

    val selectedMusicPkg = settings.defaultMusicAppPackage
    val resolvedMusicShortcut = uiState.shortcuts.firstOrNull { it.type == HomeShortcutType.MUSIC }
    val selectedMusicEntry = remember(selectedMusicPkg, uiState.musicAppCandidates, uiState.installedApps) {
        selectedMusicPkg?.let { pkg ->
            uiState.musicAppCandidates.firstOrNull { it.packageName == pkg }
                ?: uiState.installedApps.firstOrNull { it.packageName == pkg && !it.isFrozen }
        }
    }
    val musicSubtitle = when {
        selectedMusicPkg.isNullOrBlank() ->
            if (resolvedMusicShortcut?.isAvailable == true) {
                "System Default (${resolvedMusicShortcut.resolvedPackageName ?: "Auto"})"
            } else {
                "System Default (Auto)"
            }
        selectedMusicEntry != null -> selectedMusicEntry.label
        else -> "Unavailable ($selectedMusicPkg) · using fallback"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (showHeaderBack) 6.dp else ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 12.dp,
                    bottom = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showHeaderBack) {
                IconButton(onClick = handleHeaderBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_arrow_back),
                        contentDescription = "Back",
                        tint = ShinobiTokens.TextPrimary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activeCategory?.title ?: "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activeCategory?.description
                        ?: "${pack.characterName} (${pack.transformationName}) · v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedContent(
            targetState = activeCategory,
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(120))
            },
            label = "settings_category_transition",
            modifier = Modifier.fillMaxSize()
        ) { category ->
            if (category == null) {
                // Hub Menu — 9 clean categories
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = ShinobiTokens.ScreenHorizontalPadding,
                        end = ShinobiTokens.ScreenHorizontalPadding,
                        top = 6.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SettingsCategory.entries, key = { it.name }) { item ->
                        val summaryValue = when (item) {
                            SettingsCategory.GENERAL -> if (uiState.isDefaultHome) "Default Home" else "Optional"
                            SettingsCategory.APPEARANCE -> pack.characterName
                            SettingsCategory.HOME_SCREEN -> "${pages.size}p · ${settings.homeGridColumns}×${settings.homeGridRows}"
                            SettingsCategory.APP_DRAWER -> "${settings.drawerColumns} cols"
                            SettingsCategory.WIDGETS -> settings.clockStyle.displayName
                            SettingsCategory.ANIMATIONS -> settings.animationIntensity.displayName
                            SettingsCategory.PERFORMANCE -> settings.performanceMode.displayName
                            SettingsCategory.UPDATES -> when (updateState.status) {
                                is UpdateStatus.UpdateAvailable -> "Update ready"
                                is UpdateStatus.ReadyToInstall -> "Install ready"
                                else -> "v${BuildConfig.VERSION_NAME}"
                            }
                            SettingsCategory.ABOUT -> "Build ${BuildConfig.VERSION_CODE}"
                        }
                        SettingsHubRow(
                            category = item,
                            valueBadge = summaryValue,
                            onClick = { selectedCategoryName = item.name }
                        )
                    }
                }
            } else {
                // Focused Sub-Page
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = ShinobiTokens.ScreenHorizontalPadding,
                        end = ShinobiTokens.ScreenHorizontalPadding,
                        top = 6.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "subpage_${category.name}") {
                        when (category) {
                            SettingsCategory.GENERAL -> GeneralSettingsContent(
                                isDefaultHome = uiState.isDefaultHome,
                                musicSubtitle = musicSubtitle,
                                selectedMusicEntry = selectedMusicEntry,
                                onOpenHomeLauncher = onOpenHomeLauncher,
                                onOpenHub = onOpenHub,
                                onRequestDefaultHome = onRequestDefaultHome,
                                onOpenHomeSettings = onOpenHomeSettings,
                                onOpenMusicPicker = { showMusicAppPickerDialog = true }
                            )

                            SettingsCategory.APPEARANCE -> AppearanceSettingsContent(
                                pack = pack,
                                settings = settings,
                                hasRealHomeWallpaper = uiState.hasRealHomeWallpaper,
                                onUpdateSettings = onUpdateSettings,
                                onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                                onOpenThemes = onOpenThemes,
                                onOpenWallpapers = onOpenWallpapers
                            )

                            SettingsCategory.HOME_SCREEN -> HomeScreenSettingsContent(
                                settings = settings,
                                pages = pages,
                                safeDefaultIndex = safeDefaultIndex,
                                onAddHomePage = onAddHomePage,
                                onRemoveHomePage = onRemoveHomePage,
                                onSetDefaultHomePage = onSetDefaultHomePage,
                                onMoveHomePage = onMoveHomePage,
                                onSetHomeGrid = onSetHomeGrid,
                                onSetPageTransitionStyle = onSetPageTransitionStyle,
                                onUpdateSettings = onUpdateSettings
                            )

                            SettingsCategory.APP_DRAWER -> AppDrawerSettingsContent(
                                settings = settings,
                                onUpdateSettings = onUpdateSettings
                            )

                            SettingsCategory.WIDGETS -> WidgetsSettingsContent(
                                settings = settings,
                                musicSubtitle = musicSubtitle,
                                selectedMusicEntry = selectedMusicEntry,
                                onOpenMusicPicker = { showMusicAppPickerDialog = true },
                                onOpenAppearance = { selectedCategoryName = SettingsCategory.APPEARANCE.name },
                                onUpdateSettings = onUpdateSettings
                            )

                            SettingsCategory.ANIMATIONS -> AnimationsSettingsContent(
                                settings = settings,
                                activePackName = "${pack.characterName} — ${pack.transformationName}",
                                onOpenHomeScreen = { selectedCategoryName = SettingsCategory.HOME_SCREEN.name },
                                onUpdateSettings = onUpdateSettings
                            )

                            SettingsCategory.PERFORMANCE -> PerformanceSettingsContent(
                                settings = settings,
                                onUpdateSettings = onUpdateSettings,
                                onClearCacheClick = { showClearCacheDialog = true }
                            )

                            SettingsCategory.UPDATES -> UpdatesSettingsPage(
                                settings = settings,
                                updateState = updateState,
                                onUpdateSettings = onUpdateSettings,
                                onCheckForUpdates = onCheckForUpdates,
                                onDownloadUpdate = onDownloadUpdate,
                                onCancelDownload = onCancelUpdateDownload,
                                onInstallUpdate = onInstallUpdate,
                                onOpenInstallPermission = onOpenInstallPermission,
                                onResetUpdateState = onResetUpdateState
                            )

                            SettingsCategory.ABOUT -> AboutSettingsContent(
                                onOpenPrivacy = { showPrivacyDialog = true },
                                onOpenLicenses = { showLicensesDialog = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearCacheDialog) {
        ShinobiConfirmDialog(
            title = "Clear icon & artwork cache?",
            message = "Cached app icons and theme thumbnails will reload cleanly the next time you open Home or the App Drawer.",
            confirmLabel = "Clear",
            onConfirm = {
                onRefreshCaches()
                showClearCacheDialog = false
            },
            onDismiss = { showClearCacheDialog = false }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = ShinobiTokens.SurfaceElevated,
            titleContentColor = ShinobiTokens.TextPrimary,
            textContentColor = ShinobiTokens.TextSecondary,
            title = { Text("Privacy Policy", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = "A hosted privacy policy link has not been configured yet.\n\nShinobi Launcher stores your preferences locally on your device using Jetpack DataStore and discovers installed apps solely via standard Android launcher queries without QUERY_ALL_PACKAGES or account tracking. Update checks only contact GitHub Releases over HTTPS when you check or enable auto-check.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close", color = ShinobiTokens.ChakraOrange)
                }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = ShinobiTokens.SurfaceElevated,
            titleContentColor = ShinobiTokens.TextPrimary,
            textContentColor = ShinobiTokens.TextSecondary,
            title = { Text("Open-Source Notices", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = "Shinobi Launcher is built with:\n• Kotlin & Kotlin Coroutines (Apache 2.0)\n• Jetpack Compose & Material 3 (Apache 2.0)\n• AndroidX Core, Lifecycle, Navigation & DataStore (Apache 2.0)",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("Close", color = ShinobiTokens.ChakraOrange)
                }
            }
        )
    }

    if (showMusicAppPickerDialog) {
        DefaultMusicAppPickerDialog(
            selectedPackage = settings.defaultMusicAppPackage,
            musicCandidates = uiState.musicAppCandidates,
            allInstalledApps = uiState.installedApps,
            selfPackageName = context.packageName,
            onSelect = { pkg ->
                onSelectDefaultMusicApp(pkg)
                showMusicAppPickerDialog = false
            },
            onDismiss = { showMusicAppPickerDialog = false }
        )
    }
}

@Composable
private fun SettingsHubRow(
    category: SettingsCategory,
    valueBadge: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ShinobiTokens.RadiusMedium))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(ShinobiTokens.RadiusMedium),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ShinobiTokens.BgCharcoal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = category.iconRes),
                    contentDescription = null,
                    tint = ShinobiTokens.MutedGold,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = valueBadge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextSecondary,
                maxLines = 1
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_ui_chevron_right),
                contentDescription = null,
                tint = ShinobiTokens.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun GeneralSettingsContent(
    isDefaultHome: Boolean,
    musicSubtitle: String,
    selectedMusicEntry: AppEntry?,
    onOpenHomeLauncher: () -> Unit,
    onOpenHub: (() -> Unit)?,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenMusicPicker: () -> Unit
) {
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Default launcher status",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = if (isDefaultHome) {
                        "Shinobi Launcher is active as your default Android Home app."
                    } else {
                        "Not currently set as your default Android Home app."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDefaultHome) ShinobiTokens.StatusSuccess else ShinobiTokens.TextSecondary
                )
            }
            Text(
                text = if (isDefaultHome) "Active" else "Optional",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDefaultHome) ShinobiTokens.StatusSuccess else ShinobiTokens.TextMuted
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShinobiPrimaryButton(
                label = "Open Home Screen",
                onClick = onOpenHomeLauncher,
                modifier = Modifier.weight(1f)
            )
            if (onOpenHub != null) {
                ShinobiSecondaryButton(
                    label = "Shinobi Hub",
                    onClick = onOpenHub,
                    modifier = Modifier.weight(0.95f)
                )
            }
        }

        if (!isDefaultHome) {
            ShinobiSecondaryButton(
                label = "Set Shinobi Launcher as Default",
                onClick = onRequestDefaultHome,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SettingsDivider()

        ActionRow(
            iconRes = R.drawable.ic_ui_settings,
            title = "Manage default Home app",
            subtitle = "Open Android's Default Home App settings to switch or return anytime.",
            onClick = onOpenHomeSettings
        )
        SettingsDivider()
        DefaultMusicAppSelectorRow(
            selectedApp = selectedMusicEntry,
            subtitle = musicSubtitle,
            onClick = onOpenMusicPicker
        )
        Text(
            text = "Tip: When Shinobi Launcher is your default Home app, reopen Shinobi Hub anytime from the App Drawer or the Customize card.",
            style = MaterialTheme.typography.labelSmall,
            color = ShinobiTokens.TextMuted
        )
    }
}

@Composable
private fun AppearanceSettingsContent(
    pack: com.shinobi.launcher.theme.ShinobiThemePack,
    settings: LauncherSettings,
    hasRealHomeWallpaper: Boolean,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPickWallpaper: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWallpapers: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShinobiArtworkContainer(
                    assetPath = pack.assets.homeWallpaperAssetPath,
                    slotLabel = pack.collectionName,
                    dimensionsHint = pack.transformationName,
                    contentDescription = "Active theme wallpaper",
                    accentColor = pack.palette.primaryAccent,
                    modifier = Modifier
                        .fillMaxWidth(0.24f)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Current anime theme",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.MutedGold
                    )
                    Text(
                        text = "${pack.characterName} — ${pack.transformationName}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ShinobiTokens.TextPrimary
                    )
                    Text(
                        text = "Collection: ${pack.collectionName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShinobiTokens.TextSecondary
                    )
                    Text(
                        text = when {
                            !settings.customWallpaperUri.isNullOrBlank() -> "Custom photo wallpaper active."
                            hasRealHomeWallpaper -> "Theme wallpaper active."
                            else -> "Fallback dark wallpaper active."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onPickWallpaper,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                ) {
                    Text("Custom Photo", color = ShinobiTokens.TextPrimary, maxLines = 1)
                }
                if (!settings.customWallpaperUri.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                    ) {
                        Text("Reset", color = ShinobiTokens.MutedGold)
                    }
                }
            }

            ActionRow(
                iconRes = R.drawable.ic_ui_explore,
                title = "Browse Anime Themes",
                subtitle = "Explore collections, preview layouts, or switch editions",
                onClick = onOpenThemes
            )
            ActionRow(
                iconRes = R.drawable.ic_ui_wallpaper,
                title = "Open Wallpaper Center",
                subtitle = "41 unique static editions & 7 native live wallpapers",
                onClick = onOpenWallpapers
            )

            SettingsDivider()
            Text(
                text = "Clock style",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ShinobiTokens.TextPrimary
            )
            ClockStyle.entries.forEach { style ->
                SelectableRow(
                    title = style.displayName,
                    subtitle = style.description,
                    selected = settings.clockStyle == style,
                    onClick = { onUpdateSettings { it.copy(clockStyle = style) } }
                )
            }
            SwitchRow(
                title = "24-hour clock format",
                subtitle = "Display hours as 00–23",
                checked = settings.use24HourClock,
                onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
            )
            SettingsDivider()
            SegmentRow(
                label = "Icon size",
                options = IconSizeScale.entries.map { it to it.displayName },
                selected = settings.iconSizeScale,
                onSelect = { size -> onUpdateSettings { it.copy(iconSizeScale = size) } }
            )
            SegmentRow(
                label = "Home dock appearance",
                options = DockStyle.entries.map { it to it.displayName },
                selected = settings.dockStyle,
                onSelect = { style -> onUpdateSettings { it.copy(dockStyle = style) } }
            )
        }

        // Only the ACTIVE character's edition-specific settings are shown
        ActiveCharacterSettingsCard(
            variant = pack.layoutVariant,
            settings = settings,
            onUpdateSettings = onUpdateSettings
        )
    }
}

@Composable
private fun ActiveCharacterSettingsCard(
    variant: HomeLayoutVariant,
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    when (variant) {
        HomeLayoutVariant.ITACHI_MANGEKYO -> {
            SettingsCard(title = "Itachi Uchiha Edition Options", subtitle = "Isolated to Itachi theme") {
                SegmentRow(
                    label = "Sharingan animation intensity",
                    options = AnimationIntensity.entries.map { it to it.displayName },
                    selected = settings.itachiSharinganIntensity,
                    onSelect = { level -> onUpdateSettings { it.copy(itachiSharinganIntensity = level) } }
                )
                SwitchRow("Animated crows", "Flapping crow flights and drifting ash feathers", settings.itachiCrowsEnabled) { c ->
                    onUpdateSettings { it.copy(itachiCrowsEnabled = c) }
                }
                SwitchRow("Crimson chakra effects", "Floating crimson embers and Sharingan horizon glow", settings.itachiChakraEffectsEnabled) { c ->
                    onUpdateSettings { it.copy(itachiChakraEffectsEnabled = c) }
                }
                SwitchRow("Susanoo spectral presence", "Crimson spectral armor layer behind Itachi", settings.itachiSusanooEnabled) { c ->
                    onUpdateSettings { it.copy(itachiSusanooEnabled = c) }
                }
                SettingsDivider()
                SwitchRow("Sound effects", "Subtle audio click on Sharingan radial ring taps", settings.itachiSoundEffectsEnabled) { c ->
                    onUpdateSettings { it.copy(itachiSoundEffectsEnabled = c) }
                }
                SwitchRow("Haptic feedback", "Tactile impulse on Sharingan navigation taps", settings.itachiHapticFeedbackEnabled) { c ->
                    onUpdateSettings { it.copy(itachiHapticFeedbackEnabled = c) }
                }
                SwitchRow("Reduced motion (Itachi)", "Pauses Mangekyō crest, crows, embers & breathing", settings.itachiReducedMotion) { c ->
                    onUpdateSettings { it.copy(itachiReducedMotion = c) }
                }
            }
        }

        HomeLayoutVariant.MINATO_FLASH -> {
            SettingsCard(title = "Minato Namikaze Edition Options", subtitle = "Isolated to Minato theme") {
                SegmentRow(
                    label = "Yellow Flash animation intensity",
                    options = AnimationIntensity.entries.map { it to it.displayName },
                    selected = settings.minatoEffectIntensity,
                    onSelect = { level -> onUpdateSettings { it.copy(minatoEffectIntensity = level) } }
                )
                SwitchRow("Yellow Flash teleportation", "Golden speedlight flash bursts across the frame", settings.minatoTeleportEnabled) { c ->
                    onUpdateSettings { it.copy(minatoTeleportEnabled = c) }
                }
                SwitchRow("Flying Raijin kunai & seals", "Three-pronged kunai trajectories & formula rings", settings.minatoRaijinSealsEnabled) { c ->
                    onUpdateSettings { it.copy(minatoRaijinSealsEnabled = c) }
                }
                SwitchRow("Swirling Rasengan core", "Rotating electric-blue Rasengan vortex orb", settings.minatoRasenganEnabled) { c ->
                    onUpdateSettings { it.copy(minatoRasenganEnabled = c) }
                }
                SwitchRow("Golden chakra particles", "Drifting golden chakra motes and flash sparks", settings.minatoParticlesEnabled) { c ->
                    onUpdateSettings { it.copy(minatoParticlesEnabled = c) }
                }
                SettingsDivider()
                SwitchRow("Haptic feedback", "Tactile impulse on Flying Raijin navigation seals", settings.minatoHapticFeedbackEnabled) { c ->
                    onUpdateSettings { it.copy(minatoHapticFeedbackEnabled = c) }
                }
                SwitchRow("Reduced motion (Minato)", "Pauses teleports, kunai, Rasengan & particles", settings.minatoReducedMotion) { c ->
                    onUpdateSettings { it.copy(minatoReducedMotion = c) }
                }
            }
        }

        HomeLayoutVariant.SASUKE_SHADOW -> {
            SettingsCard(title = "Sasuke Uchiha Edition Options", subtitle = "Isolated to Sasuke theme") {
                SegmentRow(
                    label = "Ultimate Shadow animation intensity",
                    options = AnimationIntensity.entries.map { it to it.displayName },
                    selected = settings.sasukeEffectIntensity,
                    onSelect = { level -> onUpdateSettings { it.copy(sasukeEffectIntensity = level) } }
                )
                SwitchRow("Eternal Mangekyō Sharingan", "Rotating crimson 6-point star crest", settings.sasukeMangekyoEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeMangekyoEnabled = c) }
                }
                SwitchRow("6-Tomoe Rinnegan toggle", "Concentric violet eye with dimensional ripple", settings.sasukeRinneganEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeRinneganEnabled = c) }
                }
                SwitchRow("Spectral Susanoo armor", "Purple armored samurai apparition behind Sasuke", settings.sasukeSusanooEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeSusanooEnabled = c) }
                }
                SwitchRow("Chidori lightning arcs", "Branching electric-blue lightning bolts", settings.sasukeChidoriEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeChidoriEnabled = c) }
                }
                SwitchRow("Shadow chakra particles", "Drifting violet, blue, crimson & silver motes", settings.sasukeParticlesEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeParticlesEnabled = c) }
                }
                SettingsDivider()
                SwitchRow("Haptic feedback", "Tactile impulse when toggling eye powers", settings.sasukeHapticFeedbackEnabled) { c ->
                    onUpdateSettings { it.copy(sasukeHapticFeedbackEnabled = c) }
                }
                SwitchRow("Reduced motion (Sasuke)", "Pauses eye rotation, Susanoo, Chidori & particles", settings.sasukeReducedMotion) { c ->
                    onUpdateSettings { it.copy(sasukeReducedMotion = c) }
                }
            }
        }

        HomeLayoutVariant.JIRAIYA_SAGE -> {
            SettingsCard(title = "Jiraiya Toad Sage Options", subtitle = "Isolated to Jiraiya theme") {
                SegmentRow(
                    label = "Toad Sage animation intensity",
                    options = AnimationIntensity.entries.map { it to it.displayName },
                    selected = settings.jiraiyaEffectIntensity,
                    onSelect = { level -> onUpdateSettings { it.copy(jiraiyaEffectIntensity = level) } }
                )
                SwitchRow("Sage Mode eye & portrait", "Orange eye pigmentation & portrait crossfade", settings.jiraiyaSageModeEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaSageModeEnabled = c) }
                }
                SwitchRow("Fukasaku & Shima guardians", "Elder sage toads floating beside Jiraiya", settings.jiraiyaToadSagesEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaToadSagesEnabled = c) }
                }
                SwitchRow("Giant Rasengan vortex", "Rotating chakra sphere with golden-cyan arcs", settings.jiraiyaRasenganEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaRasenganEnabled = c) }
                }
                SwitchRow("Gamabunta summoning mist", "Colossal toad summon & ivory-orange smoke", settings.jiraiyaSummoningEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaSummoningEnabled = c) }
                }
                SwitchRow("Natural energy particles", "Warm golden, orange & crimson sage motes", settings.jiraiyaParticlesEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaParticlesEnabled = c) }
                }
                SettingsDivider()
                SwitchRow("Haptic feedback", "Tactile impulse when toggling Sage Mode", settings.jiraiyaHapticFeedbackEnabled) { c ->
                    onUpdateSettings { it.copy(jiraiyaHapticFeedbackEnabled = c) }
                }
                SwitchRow("Reduced motion (Jiraiya)", "Pauses Rasengan, Gamabunta, mist & particles", settings.jiraiyaReducedMotion) { c ->
                    onUpdateSettings { it.copy(jiraiyaReducedMotion = c) }
                }
            }
        }

        HomeLayoutVariant.KAKASHI_COPY_NINJA -> {
            SettingsCard(title = "Kakashi Copy Ninja Options", subtitle = "Isolated to Kakashi theme") {
                SegmentRow(
                    label = "Copy Ninja animation intensity",
                    options = AnimationIntensity.entries.map { it to it.displayName },
                    selected = settings.kakashiEffectIntensity,
                    onSelect = { level -> onUpdateSettings { it.copy(kakashiEffectIntensity = level) } }
                )
                SwitchRow("Sharingan & awakening depth", "3-tomoe Sharingan crest & foreground illumination", settings.kakashiSharinganEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiSharinganEnabled = c) }
                }
                SwitchRow("Raikiri lightning effects", "Electric-blue lightning arcs & plasma orb", settings.kakashiRaikiriEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiRaikiriEnabled = c) }
                }
                SwitchRow("Kamui spatial vortex", "Rotating blue-violet dimensional portal", settings.kakashiKamuiEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiKamuiEnabled = c) }
                }
                SwitchRow("Double Mangekyō Susanoo", "Cerulean-violet Susanoo in twin-eye mode", settings.kakashiSusanooEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiSusanooEnabled = c) }
                }
                SwitchRow("ANBU atmospheric particles", "Blue, violet, silver & crimson spark motes", settings.kakashiParticlesEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiParticlesEnabled = c) }
                }
                SettingsDivider()
                SwitchRow("Haptic feedback", "Tactile impulse when cycling eye modes", settings.kakashiHapticFeedbackEnabled) { c ->
                    onUpdateSettings { it.copy(kakashiHapticFeedbackEnabled = c) }
                }
                SwitchRow("Reduced motion (Kakashi)", "Pauses lightning, Kamui, Susanoo & particles", settings.kakashiReducedMotion) { c ->
                    onUpdateSettings { it.copy(kakashiReducedMotion = c) }
                }
            }
        }

        else -> Unit
    }
}

@Composable
private fun HomeScreenSettingsContent(
    settings: LauncherSettings,
    pages: List<com.shinobi.launcher.core.model.HomePageData>,
    safeDefaultIndex: Int,
    onAddHomePage: () -> Unit,
    onRemoveHomePage: (Int) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onMoveHomePage: (Int, Int) -> Unit,
    onSetHomeGrid: (Int, Int) -> Unit,
    onSetPageTransitionStyle: (PageTransitionStyle) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Home-screen pages (${pages.size}/${HomeLayoutLogic.MAX_PAGES})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Swipe horizontally on Home. Only empty pages can be removed.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (pages.size < HomeLayoutLogic.MAX_PAGES) Modifier.clickable(onClick = onAddHomePage)
                        else Modifier
                    ),
                shape = RoundedCornerShape(10.dp),
                color = if (pages.size < HomeLayoutLogic.MAX_PAGES) ShinobiTokens.ChakraOrange else ShinobiTokens.BgCharcoal
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_add),
                        contentDescription = null,
                        tint = if (pages.size < HomeLayoutLogic.MAX_PAGES) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (pages.size < HomeLayoutLogic.MAX_PAGES) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.forEachIndexed { index, page ->
                val isDefault = index == safeDefaultIndex
                val isEmpty = page.shortcuts.isEmpty()
                val canDelete = pages.size > HomeLayoutLogic.MIN_PAGES && isEmpty
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ShinobiTokens.BgCharcoal,
                    border = BorderStroke(
                        1.dp,
                        if (isDefault) ShinobiTokens.MutedGold.copy(alpha = 0.55f) else ShinobiTokens.BorderHairline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${index + 1}. ${page.title}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(
                                        if (isEmpty) "Empty"
                                        else "${page.shortcuts.size} shortcut${if (page.shortcuts.size == 1) "" else "s"}"
                                    )
                                    if (isDefault) append(" · Default page")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDefault) ShinobiTokens.MutedGold else ShinobiTokens.TextMuted
                            )
                        }
                        IconButton(onClick = { onSetDefaultHomePage(index) }, enabled = !isDefault, modifier = Modifier.size(34.dp)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_home),
                                contentDescription = "Set default page",
                                tint = if (isDefault) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onMoveHomePage(index, index - 1) }, enabled = index > 0, modifier = Modifier.size(34.dp)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_up),
                                contentDescription = "Move page up",
                                tint = if (index > 0) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onMoveHomePage(index, index + 1) }, enabled = index < pages.lastIndex, modifier = Modifier.size(34.dp)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_down),
                                contentDescription = "Move page down",
                                tint = if (index < pages.lastIndex) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onRemoveHomePage(index) }, enabled = canDelete, modifier = Modifier.size(34.dp)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_delete_outline),
                                contentDescription = "Delete empty page",
                                tint = if (canDelete) ShinobiTokens.ChakraOrange else ShinobiTokens.TextMuted.copy(alpha = 0.30f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        SettingsDivider()
        SwitchRow(
            title = "Show page indicator",
            subtitle = "Display active and default page dots above the dock",
            checked = settings.showPageIndicator,
            onCheckedChange = { c -> onUpdateSettings { it.copy(showPageIndicator = c) } }
        )
        SegmentRow(
            label = "Page grid size (columns × rows)",
            options = listOf(3 to 4, 4 to 4, 4 to 5, 5 to 5).map { pair -> pair to "${pair.first}×${pair.second}" },
            selected = settings.homeGridColumns to settings.homeGridRows,
            onSelect = { (cols, rows) -> onSetHomeGrid(cols, rows) }
        )
        SegmentRow(
            label = "Grid spacing",
            options = GridSpacingScale.entries.map { it to it.displayName },
            selected = settings.gridSpacingScale,
            onSelect = { spacing -> onUpdateSettings { it.copy(gridSpacingScale = spacing) } }
        )
        SettingsDivider()
        Text(
            text = "Page transitions",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ShinobiTokens.TextPrimary
        )
        PageTransitionStyle.entries.forEach { style ->
            SelectableRow(
                title = style.displayName,
                subtitle = style.description,
                selected = settings.pageTransitionStyle == style,
                onClick = { onSetPageTransitionStyle(style) }
            )
        }
        Text(
            text = "Dock customization: Hold any of the 4 permanent Home cards on the Home screen to assign your preferred app.",
            style = MaterialTheme.typography.labelSmall,
            color = ShinobiTokens.TextMuted
        )
    }
}

@Composable
private fun AppDrawerSettingsContent(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    SettingsCard {
        InfoRow(
            title = "Search & app categories",
            subtitle = "Instant search and All / Apps / Games / Tools filtering are enabled directly inside the App Drawer."
        )
        SettingsDivider()
        SegmentRow(
            label = "Icon arrangement (columns)",
            options = listOf(3, 4, 5).map { it to "$it cols" },
            selected = settings.drawerColumns,
            onSelect = { cols -> onUpdateSettings { it.copy(drawerColumns = cols) } }
        )
        SegmentRow(
            label = "Drawer appearance",
            options = DrawerAppearance.entries.map {
                it to when (it) {
                    DrawerAppearance.DARK_GLASS -> "Dark Glass"
                    DrawerAppearance.TRANSLUCENT_SAGE -> "Sage"
                    DrawerAppearance.HIGH_CONTRAST -> "Solid"
                }
            },
            selected = settings.drawerAppearance,
            onSelect = { ap -> onUpdateSettings { it.copy(drawerAppearance = ap) } }
        )
        SwitchRow(
            title = "Show app labels",
            subtitle = "Display app names underneath drawer icons",
            checked = settings.showDrawerLabels,
            onCheckedChange = { c -> onUpdateSettings { it.copy(showDrawerLabels = c) } }
        )
        SwitchRow(
            title = "Include system apps",
            subtitle = "Show preinstalled launchable Android system apps",
            checked = settings.showSystemAppsInDrawer,
            onCheckedChange = { c -> onUpdateSettings { it.copy(showSystemAppsInDrawer = c) } }
        )
        Text(
            text = "Hold any app in the App Drawer to drag it onto a Home page or pin it to your layout.",
            style = MaterialTheme.typography.labelSmall,
            color = ShinobiTokens.TextMuted
        )
    }
}

@Composable
private fun WidgetsSettingsContent(
    settings: LauncherSettings,
    musicSubtitle: String,
    selectedMusicEntry: AppEntry?,
    onOpenMusicPicker: () -> Unit,
    onOpenAppearance: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    SettingsCard {
        ActionRow(
            iconRes = R.drawable.ic_ui_schedule,
            title = "Clock widget",
            subtitle = "${settings.clockStyle.displayName} · ${if (settings.use24HourClock) "24-hour" else "12-hour"} format",
            onClick = onOpenAppearance
        )
        SettingsDivider()
        SwitchRow("Chakra Reserve", "Live Android battery reserve bar and charging pulse", settings.showBatteryWidget) { c ->
            onUpdateSettings { it.copy(showBatteryWidget = c) }
        }
        SwitchRow("Music controls", "Compact play/pause/skip bar using Android media keys", settings.showMusicWidget) { c ->
            onUpdateSettings { it.copy(showMusicWidget = c) }
        }
        DefaultMusicAppSelectorRow(
            selectedApp = selectedMusicEntry,
            subtitle = musicSubtitle,
            onClick = onOpenMusicPicker
        )
        SwitchRow("Date readout", "Show current day and date on the Home screen", settings.showDateWidget) { c ->
            onUpdateSettings { it.copy(showDateWidget = c) }
        }
        SwitchRow("Character greeting & portrait card", "Time-of-day themed line and companion widget", settings.showGreeting) { c ->
            onUpdateSettings { it.copy(showGreeting = c) }
        }
        SwitchRow("Weather widget slot", "Reserved preference — no live weather provider is linked yet", settings.showWeatherWidget) { c ->
            onUpdateSettings { it.copy(showWeatherWidget = c) }
        }
    }
}

@Composable
private fun AnimationsSettingsContent(
    settings: LauncherSettings,
    activePackName: String,
    onOpenHomeScreen: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    SettingsCard {
        SegmentRow(
            label = "Chakra particle intensity",
            options = AnimationIntensity.entries.map { it to it.displayName },
            selected = settings.animationIntensity,
            onSelect = { level -> onUpdateSettings { it.copy(animationIntensity = level) } }
        )
        InfoRow(
            title = "Ambient theme effects",
            subtitle = if (settings.performanceMode == PerformanceMode.BATTERY_SAVER) {
                "Ambient particles are paused while Battery Saver is enabled under Performance."
            } else {
                "$activePackName effects scale with your ${settings.animationIntensity.displayName.lowercase()} intensity."
            }
        )
        SettingsDivider()
        ActionRow(
            iconRes = R.drawable.ic_ui_tune,
            title = "Page swipe transition",
            subtitle = "Currently ${settings.pageTransitionStyle.displayName} — tap to change",
            onClick = onOpenHomeScreen
        )
    }
}

@Composable
private fun PerformanceSettingsContent(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onClearCacheClick: () -> Unit
) {
    SettingsCard {
        PerformanceMode.entries.forEach { mode ->
            SelectableRow(
                title = mode.displayName,
                subtitle = if (mode == PerformanceMode.BATTERY_SAVER) {
                    "Disables ambient particles and reduces translucent glass overhead"
                } else {
                    "Balanced dark glass rendering and subtle ambient motion"
                },
                selected = settings.performanceMode == mode,
                onClick = { onUpdateSettings { it.copy(performanceMode = mode) } }
            )
        }
        InfoRow(
            title = "System Live Wallpaper throttling",
            subtitle = "Shinobi live wallpaper services automatically drop from ~30 FPS to ~12 FPS and pause when Android Battery Saver is active or the wallpaper is hidden."
        )
        SettingsDivider()
        ActionRow(
            iconRes = R.drawable.ic_ui_delete_sweep,
            title = "Clear icon & artwork cache",
            subtitle = "Refresh cached app icons and theme artwork thumbnails",
            onClick = onClearCacheClick
        )
    }
}

@Composable
private fun AboutSettingsContent(
    onOpenPrivacy: () -> Unit,
    onOpenLicenses: () -> Unit
) {
    SettingsCard {
        ShinobiFullLogo(emblemSize = 40.dp, horizontal = true, showTagline = true)
        SettingsDivider()
        InfoRow(title = "Application", subtitle = "Shinobi Launcher")
        InfoRow(title = "Version", subtitle = BuildConfig.VERSION_NAME)
        InfoRow(
            title = "Build information",
            subtitle = "Version code ${BuildConfig.VERSION_CODE} · Native Kotlin & Jetpack Compose · Android 8.0+ (API 26–35)"
        )
        InfoRow(title = "Developer", subtitle = "Shinobi Launcher")
        SettingsDivider()
        ActionRow(
            iconRes = R.drawable.ic_ui_info,
            title = "Privacy policy",
            subtitle = "Local-data summary and update network details",
            onClick = onOpenPrivacy
        )
        ActionRow(
            iconRes = R.drawable.ic_ui_info,
            title = "Open-source notices",
            subtitle = "View core libraries used in this build",
            onClick = onOpenLicenses
        )
    }
}

@Composable
private fun SettingsCard(
    title: String? = null,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
        color = ShinobiTokens.SurfaceCard,
        border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!title.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ShinobiTokens.TextPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = ShinobiTokens.TextMuted
                        )
                    }
                }
                SettingsDivider()
            }
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = ShinobiTokens.BorderHairline)
}

@Composable
private fun InfoRow(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ShinobiTokens.TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = ShinobiTokens.TextMuted
        )
    }
}

@Composable
private fun ActionRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = ShinobiTokens.TextSecondary,
            modifier = Modifier.size(19.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_ui_chevron_right),
            contentDescription = null,
            tint = ShinobiTokens.TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShinobiTokens.TextPrimary,
                checkedTrackColor = ShinobiTokens.ChakraOrange,
                uncheckedThumbColor = ShinobiTokens.TextSecondary,
                uncheckedTrackColor = ShinobiTokens.BgCharcoal
            )
        )
    }
}

@Composable
private fun SelectableRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) ShinobiTokens.MutedGold.copy(alpha = 0.16f) else ShinobiTokens.BgCharcoal)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (selected) "Selected" else "Choose",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (selected) ShinobiTokens.MutedGold else ShinobiTokens.TextMuted
            )
        }
    }
}

@Composable
private fun <T> SegmentRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = ShinobiTokens.TextSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ShinobiTokens.BgCharcoal)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEach { (value, title) ->
                val isActive = value == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(value) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isActive) ShinobiTokens.ChakraOrange else Color.Transparent
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isActive) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultMusicAppSelectorRow(
    selectedApp: AppEntry?,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedApp != null) {
            SageModeAppIcon(
                icon = selectedApp.icon,
                label = selectedApp.label,
                size = 32.dp,
                isIsolatedGlyph = selectedApp.iconIsIsolatedGlyph,
                elevatedFrame = false
            )
        } else {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ShinobiTokens.BgCharcoal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                    contentDescription = null,
                    tint = ShinobiTokens.MutedGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "Default Music App",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_ui_chevron_right),
            contentDescription = null,
            tint = ShinobiTokens.TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DefaultMusicAppPickerDialog(
    selectedPackage: String?,
    musicCandidates: List<AppEntry>,
    allInstalledApps: List<AppEntry>,
    selfPackageName: String,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var showAllApps by remember { mutableStateOf(musicCandidates.isEmpty()) }
    val musicPackages = remember(musicCandidates) { musicCandidates.map { it.packageName }.toSet() }
    val otherInstalledApps = remember(allInstalledApps, musicPackages, selfPackageName) {
        allInstalledApps
            .filter { !it.isFrozen && it.packageName != selfPackageName && it.packageName !in musicPackages }
            .sortedBy { it.label.lowercase() }
    }
    val selectedMissing = !selectedPackage.isNullOrBlank() &&
        musicCandidates.none { it.packageName == selectedPackage } &&
        allInstalledApps.none { it.packageName == selectedPackage && !it.isFrozen }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShinobiTokens.SurfaceElevated,
        titleContentColor = ShinobiTokens.TextPrimary,
        textContentColor = ShinobiTokens.TextSecondary,
        title = { Text("Default Music App", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select the app launched by Home music widgets and Music shortcuts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ShinobiTokens.TextSecondary
                )
                if (selectedMissing) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ShinobiTokens.ChakraOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ShinobiTokens.ChakraOrange.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Previously selected app ($selectedPackage) is currently unavailable. Falling back automatically until updated.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShinobiTokens.TextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "music_system_default") {
                        MusicAppOptionItem(
                            label = "System Default (Auto)",
                            subtitle = "Automatically picks the device's default music player",
                            app = null,
                            isSelected = selectedPackage.isNullOrBlank(),
                            onClick = { onSelect(null) }
                        )
                    }
                    if (musicCandidates.isNotEmpty()) {
                        item(key = "header_detected") {
                            Text(
                                text = "Detected music & audio apps",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.MutedGold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(musicCandidates, key = { "music_${it.packageName}" }) { app ->
                            MusicAppOptionItem(
                                label = app.label,
                                subtitle = app.packageName,
                                app = app,
                                isSelected = selectedPackage == app.packageName,
                                onClick = { onSelect(app.packageName) }
                            )
                        }
                    }
                    if (otherInstalledApps.isNotEmpty()) {
                        item(key = "toggle_all_apps") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAllApps = !showAllApps }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (showAllApps) "Hide other installed apps" else "Show all installed apps (${otherInstalledApps.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ShinobiTokens.ChakraOrange
                                )
                                Icon(
                                    painter = painterResource(
                                        id = if (showAllApps) R.drawable.ic_ui_keyboard_arrow_up
                                        else R.drawable.ic_ui_keyboard_arrow_down
                                    ),
                                    contentDescription = null,
                                    tint = ShinobiTokens.ChakraOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (showAllApps) {
                            items(otherInstalledApps, key = { "other_${it.packageName}" }) { app ->
                                MusicAppOptionItem(
                                    label = app.label,
                                    subtitle = app.packageName,
                                    app = app,
                                    isSelected = selectedPackage == app.packageName,
                                    onClick = { onSelect(app.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!selectedPackage.isNullOrBlank()) {
                TextButton(onClick = { onSelect(null) }) {
                    Text("Reset to Auto", color = ShinobiTokens.MutedGold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ShinobiTokens.TextSecondary)
            }
        }
    )
}

@Composable
private fun MusicAppOptionItem(
    label: String,
    subtitle: String,
    app: AppEntry?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) ShinobiTokens.ChakraOrange.copy(alpha = 0.16f) else ShinobiTokens.BgCharcoal,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) ShinobiTokens.MutedGold.copy(alpha = 0.7f) else ShinobiTokens.BorderHairline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (app != null) {
                SageModeAppIcon(
                    icon = app.icon,
                    label = app.label,
                    size = 34.dp,
                    isIsolatedGlyph = app.iconIsIsolatedGlyph,
                    elevatedFrame = false
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ShinobiTokens.SurfaceCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_graphic_eq),
                        contentDescription = null,
                        tint = ShinobiTokens.MutedGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = ShinobiTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_check_circle),
                    contentDescription = "Selected",
                    tint = ShinobiTokens.MutedGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
