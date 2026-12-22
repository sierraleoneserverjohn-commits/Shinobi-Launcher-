package com.shinobi.launcher.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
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
 * Standalone Settings route reached from the live Home screen (e.g., Customize card).
 * Delegates all content to the single unified [ShinobiSettingsContent] composable so
 * there is only one consistent Settings experience across the entire app.
 */
@Composable
fun SettingsScreen(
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
    onOpenThemeGallery: () -> Unit,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onRefreshCaches: () -> Unit,
    onBack: () -> Unit
) {
    ShinobiSettingsContent(
        uiState = uiState,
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
        onOpenHub = onOpenThemeGallery,
        onSelectDefaultMusicApp = onSelectDefaultMusicApp,
        onRefreshCaches = onRefreshCaches
    )
}

/**
 * Unified Shinobi Launcher Settings backed by Jetpack DataStore.
 *
 * Organized into 8 clear, Play-Store-ready sections:
 *   A. Launcher
 *   B. Appearance
 *   C. Home Screen
 *   D. Widgets
 *   E. App Drawer
 *   F. Animation & Effects
 *   G. Performance
 *   H. About Shinobi Launcher
 */
@Composable
fun ShinobiSettingsContent(
    uiState: LauncherUiState,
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
    onOpenHub: (() -> Unit)? = null,
    onSelectDefaultMusicApp: (String?) -> Unit = {},
    onRefreshCaches: () -> Unit
) {
    val pack = LocalShinobiThemePack.current
    val settings = uiState.settings
    val context = LocalContext.current

    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showMusicAppPickerDialog by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Unified header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (showBackButton) 6.dp else ShinobiTokens.ScreenHorizontalPadding,
                    end = ShinobiTokens.ScreenHorizontalPadding,
                    top = 12.dp,
                    bottom = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showBackButton && onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_arrow_back),
                        contentDescription = "Back",
                        tint = ShinobiTokens.TextPrimary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Shinobi Launcher · ${pack.collectionName} (${pack.transformationName})",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = ShinobiTokens.ScreenHorizontalPadding,
                end = ShinobiTokens.ScreenHorizontalPadding,
                top = 6.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // A. LAUNCHER
            item(key = "sec_launcher") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_home,
                    title = "Launcher",
                    subtitle = "Default Home status, quick access, and system Home settings"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Default launcher status",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ShinobiTokens.TextPrimary
                            )
                            Text(
                                text = if (uiState.isDefaultHome) {
                                    "Shinobi Launcher is active as your default Android Home app."
                                } else {
                                    "Not currently set as your default Android Home app."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.isDefaultHome) ShinobiTokens.StatusSuccess else ShinobiTokens.TextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.isDefaultHome) {
                                ShinobiTokens.StatusSuccess.copy(alpha = 0.16f)
                            } else {
                                ShinobiTokens.BgCharcoal
                            },
                            border = BorderStroke(
                                1.dp,
                                if (uiState.isDefaultHome) ShinobiTokens.StatusSuccess.copy(alpha = 0.45f)
                                else ShinobiTokens.BorderHairline
                            )
                        ) {
                            Text(
                                text = if (uiState.isDefaultHome) "Active" else "Optional",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (uiState.isDefaultHome) ShinobiTokens.StatusSuccess else ShinobiTokens.TextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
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

                    if (!uiState.isDefaultHome) {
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
                        subtitle = "Open Android's Default Home App settings to switch or return to your previous launcher anytime.",
                        onClick = onOpenHomeSettings
                    )
                    Text(
                        text = "Tip: When Shinobi Launcher is your default Home app, you can reopen Shinobi Hub anytime from the App Drawer or the Customize card.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted
                    )
                }
            }

            // B. APPEARANCE
            item(key = "sec_appearance") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_palette,
                    title = "Appearance",
                    subtitle = "Active anime theme, wallpaper, clock, icons, and dock style"
                ) {
                    // Active anime theme card row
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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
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
                                    uiState.hasRealHomeWallpaper -> "Theme wallpaper active."
                                    else -> "Fallback dark wallpaper active."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ShinobiTokens.TextMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                        ) {
                            Text("Choose Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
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
                        subtitle = "Explore collections, preview layouts, or switch theme editions",
                        onClick = onOpenThemes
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
                    Text(
                        text = "App drawer glass style is configurable under App Drawer below (currently ${settings.drawerAppearance.displayName}).",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted
                    )
                }
            }

            if (pack.layoutVariant == HomeLayoutVariant.ITACHI_MANGEKYO) {
                item(key = "sec_itachi") {
                    SettingsSectionBlock(
                        iconRes = R.drawable.ic_emblem_sharingan,
                        title = "Itachi Uchiha Edition",
                        subtitle = "Dedicated wallpaper, Mangekyō Sharingan motion, crows, chakra, Susanoo & feedback (isolated from Sage Mode and Kurama)"
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFA8172D).copy(alpha = 0.55f))
                            ) {
                                Text("Itachi Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
                            }
                            if (!settings.customWallpaperUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Text("Use Default Art", color = Color(0xFFD92738), maxLines = 1)
                                }
                            }
                        }
                        SegmentRow(
                            label = "Itachi clock appearance",
                            options = ClockStyle.entries.map {
                                it to when (it) {
                                    ClockStyle.EDITORIAL_STACK -> "Mangekyō Bold"
                                    ClockStyle.CLASSIC_INLINE -> "Inline"
                                    ClockStyle.MINIMAL_COMPACT -> "Compact"
                                }
                            },
                            selected = settings.clockStyle,
                            onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        SwitchRow(
                            title = "24-hour Sharingan clock",
                            subtitle = "Display hours 00–23 on the Mangekyō centerpiece",
                            checked = settings.use24HourClock,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                        )
                        SettingsDivider()
                        SegmentRow(
                            label = "Sharingan animation intensity",
                            options = AnimationIntensity.entries.map { it to it.displayName },
                            selected = settings.itachiSharinganIntensity,
                            onSelect = { level -> onUpdateSettings { it.copy(itachiSharinganIntensity = level) } }
                        )
                        SwitchRow(
                            title = "Animated crows",
                            subtitle = "Flapping black crow flights and drifting ash feathers across the crimson moon",
                            checked = settings.itachiCrowsEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiCrowsEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Crimson chakra effects",
                            subtitle = "Floating crimson embers and Sharingan horizon glow",
                            checked = settings.itachiChakraEffectsEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiChakraEffectsEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Susanoo spectral presence",
                            subtitle = "Screen-blended crimson spectral armor layer behind Itachi",
                            checked = settings.itachiSusanooEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiSusanooEnabled = c) } }
                        )
                        SettingsDivider()
                        SwitchRow(
                            title = "Sound effects",
                            subtitle = "Subtle audio click feedback on Sharingan radial ring taps",
                            checked = settings.itachiSoundEffectsEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiSoundEffectsEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Tactile impulse when activating Sharingan navigation destinations",
                            checked = settings.itachiHapticFeedbackEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiHapticFeedbackEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Reduced motion (Itachi Edition)",
                            subtitle = "Pauses rotating Mangekyō crest, flapping crows, chakra embers & wallpaper breathing",
                            checked = settings.itachiReducedMotion,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(itachiReducedMotion = c) } }
                        )
                    }
                }
            }

            if (pack.layoutVariant == HomeLayoutVariant.MINATO_FLASH) {
                item(key = "sec_minato") {
                    SettingsSectionBlock(
                        iconRes = R.drawable.ic_emblem_flying_raijin,
                        title = "Minato Namikaze Edition",
                        subtitle = "Dedicated wallpaper, Fourth Hokage clock, Yellow Flash teleportation, Flying Raijin, Rasengan & particles (isolated from other themes)"
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFF5C542).copy(alpha = 0.60f))
                            ) {
                                Text("Minato Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
                            }
                            if (!settings.customWallpaperUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Text("Use Default Art", color = Color(0xFFFFD84D), maxLines = 1)
                                }
                            }
                        }
                        SegmentRow(
                            label = "Fourth Hokage clock appearance",
                            options = ClockStyle.entries.map {
                                it to when (it) {
                                    ClockStyle.EDITORIAL_STACK -> "Flash Bold"
                                    ClockStyle.CLASSIC_INLINE -> "Inline"
                                    ClockStyle.MINIMAL_COMPACT -> "Compact"
                                }
                            },
                            selected = settings.clockStyle,
                            onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        SwitchRow(
                            title = "24-hour Hokage clock",
                            subtitle = "Display hours 00–23 on the Fourth Hokage timepiece",
                            checked = settings.use24HourClock,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                        )
                        SettingsDivider()
                        SegmentRow(
                            label = "Yellow Flash animation intensity",
                            options = AnimationIntensity.entries.map { it to it.displayName },
                            selected = settings.minatoEffectIntensity,
                            onSelect = { level -> onUpdateSettings { it.copy(minatoEffectIntensity = level) } }
                        )
                        SwitchRow(
                            title = "Yellow Flash teleportation",
                            subtitle = "Minato cutout flashes out in golden speedlight bursts and teleports across the frame",
                            checked = settings.minatoTeleportEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoTeleportEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Flying Raijin kunai & seals",
                            subtitle = "Three-pronged Flying Raijin kunai trajectories and Hiraishin formula rings",
                            checked = settings.minatoRaijinSealsEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoRaijinSealsEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Swirling Rasengan core",
                            subtitle = "Multi-layered rotating electric-blue Rasengan orb with directional vortex highlights",
                            checked = settings.minatoRasenganEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoRasenganEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Golden chakra particles",
                            subtitle = "Drifting golden chakra motes and flash sparks rising through the scene",
                            checked = settings.minatoParticlesEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoParticlesEnabled = c) } }
                        )
                        SettingsDivider()
                        SwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Tactile impulse when activating Flying Raijin navigation seals",
                            checked = settings.minatoHapticFeedbackEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoHapticFeedbackEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Reduced motion (Minato Edition)",
                            subtitle = "Pauses teleportation snaps, kunai trajectories, Rasengan spin, particles & depth motion",
                            checked = settings.minatoReducedMotion,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(minatoReducedMotion = c) } }
                        )
                    }
                }
            }

            if (pack.layoutVariant == HomeLayoutVariant.SASUKE_SHADOW) {
                item(key = "sec_sasuke") {
                    SettingsSectionBlock(
                        iconRes = R.drawable.ic_emblem_eternal_mangekyo,
                        title = "Sasuke Uchiha Edition",
                        subtitle = "Dedicated wallpaper, Eternal Mangekyō, 6-Tomoe Rinnegan, Susanoo armor, Chidori lightning & Shadow particles (isolated from other themes)"
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF9333EA).copy(alpha = 0.65f))
                            ) {
                                Text("Sasuke Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
                            }
                            if (!settings.customWallpaperUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Text("Use Default Art", color = Color(0xFF38BDF8), maxLines = 1)
                                }
                            }
                        }
                        SegmentRow(
                            label = "Shadow clock appearance",
                            options = ClockStyle.entries.map {
                                it to when (it) {
                                    ClockStyle.EDITORIAL_STACK -> "Shadow Bold"
                                    ClockStyle.CLASSIC_INLINE -> "Inline"
                                    ClockStyle.MINIMAL_COMPACT -> "Compact"
                                }
                            },
                            selected = settings.clockStyle,
                            onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        SwitchRow(
                            title = "24-hour Shadow clock",
                            subtitle = "Display hours 00–23 on the Ultimate Shadow timepiece",
                            checked = settings.use24HourClock,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                        )
                        SettingsDivider()
                        SegmentRow(
                            label = "Ultimate Shadow animation intensity",
                            options = AnimationIntensity.entries.map { it to it.displayName },
                            selected = settings.sasukeEffectIntensity,
                            onSelect = { level -> onUpdateSettings { it.copy(sasukeEffectIntensity = level) } }
                        )
                        SwitchRow(
                            title = "Eternal Mangekyō Sharingan",
                            subtitle = "Rotating crimson 6-point star crest with tap-to-activate glow pulse",
                            checked = settings.sasukeMangekyoEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeMangekyoEnabled = c) } }
                        )
                        SwitchRow(
                            title = "6-Tomoe Rinnegan toggle",
                            subtitle = "Concentric violet eye with 6 black tomoe and dimensional ripple pulse",
                            checked = settings.sasukeRinneganEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeRinneganEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Spectral Susanoo armor",
                            subtitle = "Translucent purple armored samurai apparition breathing behind Sasuke",
                            checked = settings.sasukeSusanooEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeSusanooEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Chidori lightning arcs",
                            subtitle = "Branching electric-blue lightning bolts and screen-blended plasma aura",
                            checked = settings.sasukeChidoriEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeChidoriEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Shadow chakra particles",
                            subtitle = "Drifting violet, electric-blue, crimson, and silver chakra motes",
                            checked = settings.sasukeParticlesEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeParticlesEnabled = c) } }
                        )
                        SettingsDivider()
                        SwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Tactile impulse when toggling eye powers or Shadow navigation",
                            checked = settings.sasukeHapticFeedbackEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeHapticFeedbackEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Reduced motion (Sasuke Edition)",
                            subtitle = "Pauses eye rotation, Susanoo pulse, Chidori arcs, particles & breathing zoom",
                            checked = settings.sasukeReducedMotion,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(sasukeReducedMotion = c) } }
                        )
                    }
                }
            }

            if (pack.layoutVariant == HomeLayoutVariant.JIRAIYA_SAGE) {
                item(key = "sec_jiraiya") {
                    SettingsSectionBlock(
                        iconRes = R.drawable.ic_emblem_toad_sage_eye,
                        title = "Jiraiya Edition — Toad Sage",
                        subtitle = "Dedicated wallpaper, Sage Mode eye activation, Fukasaku & Shima, Gamabunta mist, Giant Rasengan & scroll motes (isolated from other themes)"
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.72f))
                            ) {
                                Text("Jiraiya Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
                            }
                            if (!settings.customWallpaperUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Text("Use Default Art", color = Color(0xFFF59E0B), maxLines = 1)
                                }
                            }
                        }
                        SegmentRow(
                            label = "Toad Sage clock appearance",
                            options = ClockStyle.entries.map {
                                it to when (it) {
                                    ClockStyle.EDITORIAL_STACK -> "Sage Bold"
                                    ClockStyle.CLASSIC_INLINE -> "Inline"
                                    ClockStyle.MINIMAL_COMPACT -> "Compact"
                                }
                            },
                            selected = settings.clockStyle,
                            onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        SwitchRow(
                            title = "24-hour Toad Sage clock",
                            subtitle = "Display hours 00–23 on the Mount Myoboku timepiece",
                            checked = settings.use24HourClock,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                        )
                        SettingsDivider()
                        SegmentRow(
                            label = "Toad Sage animation intensity",
                            options = AnimationIntensity.entries.map { it to it.displayName },
                            selected = settings.jiraiyaEffectIntensity,
                            onSelect = { level -> onUpdateSettings { it.copy(jiraiyaEffectIntensity = level) } }
                        )
                        SwitchRow(
                            title = "Sage Mode eye & portrait",
                            subtitle = "Orange eye pigmentation toggle and glowing Sage Mode portrait crossfade",
                            checked = settings.jiraiyaSageModeEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaSageModeEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Fukasaku & Shima guardians",
                            subtitle = "Display the two elder sage toads floating beside Jiraiya",
                            checked = settings.jiraiyaToadSagesEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaToadSagesEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Giant Rasengan vortex",
                            subtitle = "Multi-layer rotating chakra sphere with golden-cyan energy arcs",
                            checked = settings.jiraiyaRasenganEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaRasenganEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Gamabunta summoning atmosphere",
                            subtitle = "Screen-blended colossal toad summon with drifting ivory-orange smoke",
                            checked = settings.jiraiyaSummoningEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaSummoningEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Natural energy particles",
                            subtitle = "Warm golden, orange, ivory, and crimson sage chakra motes",
                            checked = settings.jiraiyaParticlesEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaParticlesEnabled = c) } }
                        )
                        SettingsDivider()
                        SwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Tactile impulse when toggling Sage Mode or tapping scroll navigation",
                            checked = settings.jiraiyaHapticFeedbackEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaHapticFeedbackEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Reduced motion (Jiraiya Edition)",
                            subtitle = "Pauses Rasengan rotation, Gamabunta breathing, smoke drift & particles",
                            checked = settings.jiraiyaReducedMotion,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(jiraiyaReducedMotion = c) } }
                        )
                    }
                }
            }

            if (pack.layoutVariant == HomeLayoutVariant.KAKASHI_COPY_NINJA) {
                item(key = "sec_kakashi") {
                    SettingsSectionBlock(
                        iconRes = R.drawable.ic_emblem_kakashi_sharingan,
                        title = "Kakashi Hatake Edition — Copy Ninja",
                        subtitle = "Dedicated wallpaper, 3-tomoe Sharingan, Raikiri lightning, Kamui vortex, Double Mangekyō Susanoo & ANBU particles (isolated from other themes)"
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF0EA5E9).copy(alpha = 0.72f))
                            ) {
                                Text("Kakashi Wallpaper", color = ShinobiTokens.TextPrimary, maxLines = 1)
                            }
                            if (!settings.customWallpaperUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
                                ) {
                                    Text("Use Default Art", color = Color(0xFF38BDF8), maxLines = 1)
                                }
                            }
                        }
                        SegmentRow(
                            label = "Copy Ninja clock appearance",
                            options = ClockStyle.entries.map {
                                it to when (it) {
                                    ClockStyle.EDITORIAL_STACK -> "Tactical"
                                    ClockStyle.CLASSIC_INLINE -> "Inline"
                                    ClockStyle.MINIMAL_COMPACT -> "Compact"
                                }
                            },
                            selected = settings.clockStyle,
                            onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
                        )
                        SwitchRow(
                            title = "24-hour Copy Ninja clock",
                            subtitle = "Display hours 00–23 on the tactical ANBU timepiece",
                            checked = settings.use24HourClock,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                        )
                        SettingsDivider()
                        SegmentRow(
                            label = "Copy Ninja animation intensity",
                            options = AnimationIntensity.entries.map { it to it.displayName },
                            selected = settings.kakashiEffectIntensity,
                            onSelect = { level -> onUpdateSettings { it.copy(kakashiEffectIntensity = level) } }
                        )
                        SwitchRow(
                            title = "Sharingan & awakening depth",
                            subtitle = "Canonical 3-tomoe Sharingan crest and foreground cutout illumination",
                            checked = settings.kakashiSharinganEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiSharinganEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Raikiri lightning effects",
                            subtitle = "Branching electric-blue lightning arcs and glowing plasma orb",
                            checked = settings.kakashiRaikiriEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiRaikiriEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Kamui spatial vortex",
                            subtitle = "Localized rotating blue-violet dimensional distortion portal",
                            checked = settings.kakashiKamuiEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiKamuiEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Double Mangekyō Susanoo",
                            subtitle = "Gradual cerulean-violet samurai Susanoo materialization in twin-eye mode",
                            checked = settings.kakashiSusanooEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiSusanooEnabled = c) } }
                        )
                        SwitchRow(
                            title = "ANBU atmospheric particles",
                            subtitle = "Electric-blue, violet, silver, and restrained crimson spark motes",
                            checked = settings.kakashiParticlesEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiParticlesEnabled = c) } }
                        )
                        SettingsDivider()
                        SwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Tactile impulse when cycling eye modes or tapping tactical navigation",
                            checked = settings.kakashiHapticFeedbackEnabled,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiHapticFeedbackEnabled = c) } }
                        )
                        SwitchRow(
                            title = "Reduced motion (Kakashi Edition)",
                            subtitle = "Pauses lightning flicker, vortex rotation, Susanoo breath & particles",
                            checked = settings.kakashiReducedMotion,
                            onCheckedChange = { c -> onUpdateSettings { it.copy(kakashiReducedMotion = c) } }
                        )
                    }
                }
            }

            // C. HOME SCREEN
            item(key = "sec_home") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_tune,
                    title = "Home Screen",
                    subtitle = "Pages, grid size, spacing, transitions, and dock tips"
                ) {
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
                                    if (pages.size < HomeLayoutLogic.MAX_PAGES) {
                                        Modifier.clickable(onClick = onAddHomePage)
                                    } else {
                                        Modifier
                                    }
                                ),
                            shape = RoundedCornerShape(10.dp),
                            color = if (pages.size < HomeLayoutLogic.MAX_PAGES) {
                                ShinobiTokens.ChakraOrange
                            } else {
                                ShinobiTokens.BgCharcoal
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_add),
                                    contentDescription = null,
                                    tint = if (pages.size < HomeLayoutLogic.MAX_PAGES) {
                                        ShinobiTokens.TextPrimary
                                    } else {
                                        ShinobiTokens.TextMuted
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (pages.size < HomeLayoutLogic.MAX_PAGES) {
                                        ShinobiTokens.TextPrimary
                                    } else {
                                        ShinobiTokens.TextMuted
                                    }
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
                                    if (isDefault) ShinobiTokens.MutedGold.copy(alpha = 0.55f)
                                    else ShinobiTokens.BorderHairline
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
                                    IconButton(
                                        onClick = { onSetDefaultHomePage(index) },
                                        enabled = !isDefault,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_home),
                                            contentDescription = "Set ${page.title} as default page",
                                            tint = if (isDefault) ShinobiTokens.MutedGold else ShinobiTokens.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomePage(index, index - 1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_up),
                                            contentDescription = "Move page up",
                                            tint = if (index > 0) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveHomePage(index, index + 1) },
                                        enabled = index < pages.lastIndex,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_ui_keyboard_arrow_down),
                                            contentDescription = "Move page down",
                                            tint = if (index < pages.lastIndex) ShinobiTokens.TextPrimary else ShinobiTokens.TextMuted.copy(alpha = 0.35f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveHomePage(index) },
                                        enabled = canDelete,
                                        modifier = Modifier.size(34.dp)
                                    ) {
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
                        options = listOf(3 to 4, 4 to 4, 4 to 5, 5 to 5).map { pair ->
                            pair to "${pair.first}×${pair.second}"
                        },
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
                        text = "Dock customization: Hold any of the 4 permanent Home cards on the Home screen to assign your preferred app. Dock styling is set in Appearance.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextMuted
                    )
                }
            }

            // D. WIDGETS
            item(key = "sec_widgets") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_auto_awesome,
                    title = "Widgets",
                    subtitle = "Toggle Home-screen widgets and readouts"
                ) {
                    InfoRow(
                        title = "Clock widget",
                        subtitle = "Style: ${settings.clockStyle.displayName} · ${if (settings.use24HourClock) "24-hour" else "12-hour"} format (adjust in Appearance)."
                    )
                    SettingsDivider()
                    SwitchRow(
                        title = "Chakra Reserve",
                        subtitle = "Live Android battery reserve bar and charging pulse",
                        checked = settings.showBatteryWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showBatteryWidget = c) } }
                    )
                    SwitchRow(
                        title = "Music controls",
                        subtitle = "Compact play/pause/skip bar using Android media keys",
                        checked = settings.showMusicWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showMusicWidget = c) } }
                    )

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
                    DefaultMusicAppSelectorRow(
                        selectedApp = selectedMusicEntry,
                        subtitle = musicSubtitle,
                        onClick = { showMusicAppPickerDialog = true }
                    )

                    SwitchRow(
                        title = "Date readout",
                        subtitle = "Show current day and date on the Home screen",
                        checked = settings.showDateWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showDateWidget = c) } }
                    )
                    SwitchRow(
                        title = "Character greeting & portrait card",
                        subtitle = "Time-of-day themed line and companion widget",
                        checked = settings.showGreeting,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showGreeting = c) } }
                    )
                    SwitchRow(
                        title = "Weather widget slot",
                        subtitle = "Reserved preference — no live weather provider is linked yet",
                        checked = settings.showWeatherWidget,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showWeatherWidget = c) } }
                    )
                }
            }

            // E. APP DRAWER
            item(key = "sec_drawer") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_explore,
                    title = "App Drawer",
                    subtitle = "Arrangement, categories, search, appearance, and app visibility"
                ) {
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

            // F. ANIMATION & EFFECTS
            item(key = "sec_animation") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_animation,
                    title = "Animation & Effects",
                    subtitle = "Chakra particles, motion intensity, and visual effects"
                ) {
                    SegmentRow(
                        label = "Chakra particle intensity",
                        options = AnimationIntensity.entries.map { it to it.displayName },
                        selected = settings.animationIntensity,
                        onSelect = { level -> onUpdateSettings { it.copy(animationIntensity = level) } }
                    )
                    InfoRow(
                        title = "Rasengan & ambient effects",
                        subtitle = if (settings.performanceMode == PerformanceMode.BATTERY_SAVER) {
                            "Ambient particles are paused while Battery Saver is enabled under Performance."
                        } else {
                            "Ambient motes and accent motion scale with your ${settings.animationIntensity.displayName.lowercase()} setting."
                        }
                    )
                    InfoRow(
                        title = "Page swipe transition",
                        subtitle = "Currently set to ${settings.pageTransitionStyle.displayName} (adjust under Home Screen)."
                    )
                }
            }

            // G. PERFORMANCE
            item(key = "sec_performance") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_delete_sweep,
                    title = "Performance",
                    subtitle = "Battery-conscious mode, animation reduction, and cache control"
                ) {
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
                        title = "Animation reduction",
                        subtitle = if (settings.animationIntensity == AnimationIntensity.OFF ||
                            settings.performanceMode == PerformanceMode.BATTERY_SAVER
                        ) {
                            "Reduced motion active."
                        } else {
                            "Set Chakra particles to Off or enable Battery Saver to minimize animations."
                        }
                    )
                    SettingsDivider()
                    ActionRow(
                        iconRes = R.drawable.ic_ui_delete_sweep,
                        title = "Clear icon & artwork cache",
                        subtitle = "Refresh cached app icons and theme artwork thumbnails",
                        onClick = { showClearCacheDialog = true }
                    )
                }
            }

            // H. ABOUT SHINOBI LAUNCHER
            item(key = "sec_about") {
                SettingsSectionBlock(
                    iconRes = R.drawable.ic_ui_info,
                    title = "About Shinobi Launcher",
                    subtitle = "Version, build details, developer info, and notices"
                ) {
                    ShinobiFullLogo(emblemSize = 40.dp, horizontal = true, showTagline = true)
                    SettingsDivider()
                    InfoRow(title = "Application", subtitle = "Shinobi Launcher")
                    InfoRow(title = "Version", subtitle = "1.0.0")
                    InfoRow(title = "Build information", subtitle = "Version code 1 · Native Kotlin & Jetpack Compose · Android 8.0+ (API 26–35)")
                    InfoRow(title = "Developer", subtitle = "Shinobi Launcher")
                    SettingsDivider()
                    ActionRow(
                        iconRes = R.drawable.ic_ui_info,
                        title = "Privacy policy",
                        subtitle = "Not configured yet — tap for current local-data summary",
                        onClick = { showPrivacyDialog = true }
                    )
                    ActionRow(
                        iconRes = R.drawable.ic_ui_info,
                        title = "Open-source notices",
                        subtitle = "View core libraries used in this build",
                        onClick = { showLicensesDialog = true }
                    )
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
                    text = "A hosted privacy policy link has not been configured yet.\n\nIn V1, Shinobi Launcher stores your preferences locally on your device using Jetpack DataStore and discovers installed apps solely via standard Android launcher queries without QUERY_ALL_PACKAGES or account tracking.",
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
private fun SettingsSectionBlock(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = ShinobiTokens.MutedGold,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShinobiTokens.TextMuted
                )
            }
        }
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
                content()
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = ShinobiTokens.BorderHairline)
}

@Composable
private fun InfoRow(
    title: String,
    subtitle: String
) {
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
            .padding(vertical = 4.dp),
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
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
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
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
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
                .background(
                    if (selected) ShinobiTokens.MutedGold.copy(alpha = 0.16f)
                    else ShinobiTokens.BgCharcoal
                )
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
            .padding(vertical = 4.dp),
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

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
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
