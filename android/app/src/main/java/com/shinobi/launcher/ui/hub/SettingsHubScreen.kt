package com.shinobi.launcher.ui.hub

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinobi.launcher.core.model.AnimationIntensity
import com.shinobi.launcher.core.model.ClockStyle
import com.shinobi.launcher.core.model.DrawerAppearance
import com.shinobi.launcher.core.model.IconSizeScale
import com.shinobi.launcher.core.model.LauncherSettings
import com.shinobi.launcher.core.model.PerformanceMode
import com.shinobi.launcher.ui.designsystem.ShinobiConfirmDialog
import com.shinobi.launcher.ui.designsystem.ShinobiFullLogo
import com.shinobi.launcher.ui.designsystem.ShinobiPrimaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiSecondaryButton
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 5: Settings
 * Organized into clear visual sections covering appearance, animations,
 * downloads, storage management, notifications, launcher controls, and About.
 */
@Composable
fun SettingsHubScreen(
    uiState: LauncherUiState,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeLauncher: () -> Unit,
    onClearCaches: () -> Unit
) {
    val settings = uiState.settings
    val context = LocalContext.current
    var showClearCacheDialog by remember { mutableStateOf(false) }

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShinobiTokens.BgObsidian)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(
            horizontal = ShinobiTokens.ScreenHorizontalPadding,
            vertical = 14.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Customize Shinobi Launcher and your active theme",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
            }
        }

        // Launcher & Default Home
        item {
            SettingsGroup(title = "Launcher & Wallpaper") {
                Text(
                    text = "Active pack: ${uiState.activeTheme.characterName} — ${uiState.activeTheme.transformationName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = if (uiState.isDefaultHome) {
                        "Shinobi Launcher is set as your Android default home app."
                    } else {
                        "Not yet set as default Android home app."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShinobiPrimaryButton(
                        label = "Open Home",
                        onClick = onOpenHomeLauncher,
                        modifier = Modifier.weight(1f)
                    )
                    if (!uiState.isDefaultHome) {
                        ShinobiSecondaryButton(
                            label = "Set Default",
                            onClick = onRequestDefaultHome,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShinobiSecondaryButton(
                        label = "Pick Wallpaper",
                        onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.weight(1f)
                    )
                    if (!settings.customWallpaperUri.isNullOrBlank()) {
                        ShinobiSecondaryButton(
                            label = "Reset",
                            onClick = { onUpdateSettings { it.copy(customWallpaperUri = null) } },
                            modifier = Modifier.weight(0.75f)
                        )
                    }
                }
            }
        }

        // Application Appearance
        item {
            SettingsGroup(title = "Application Appearance") {
                Text("Clock style", style = MaterialTheme.typography.labelMedium, color = ShinobiTokens.MutedGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClockStyle.entries.forEach { style ->
                        val selected = settings.clockStyle == style
                        OptionChip(
                            label = when (style) {
                                ClockStyle.EDITORIAL_STACK -> "Stacked"
                                ClockStyle.CLASSIC_INLINE -> "Inline"
                                ClockStyle.MINIMAL_COMPACT -> "Compact"
                            },
                            selected = selected,
                            onClick = { onUpdateSettings { it.copy(clockStyle = style) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HubSwitchRow(
                    title = "24-hour clock",
                    subtitle = "Use 00–23 hour display",
                    checked = settings.use24HourClock,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
                )
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                Text("Icon size", style = MaterialTheme.typography.labelMedium, color = ShinobiTokens.MutedGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconSizeScale.entries.forEach { size ->
                        OptionChip(
                            label = size.displayName,
                            selected = settings.iconSizeScale == size,
                            onClick = { onUpdateSettings { it.copy(iconSizeScale = size) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                Text("App drawer appearance", style = MaterialTheme.typography.labelMedium, color = ShinobiTokens.MutedGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DrawerAppearance.entries.forEach { ap ->
                        OptionChip(
                            label = when (ap) {
                                DrawerAppearance.DARK_GLASS -> "Glass"
                                DrawerAppearance.TRANSLUCENT_SAGE -> "Sage"
                                DrawerAppearance.HIGH_CONTRAST -> "Solid"
                            },
                            selected = settings.drawerAppearance == ap,
                            onClick = { onUpdateSettings { it.copy(drawerAppearance = ap) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HubSwitchRow(
                    title = "Show music controls widget",
                    subtitle = "Lightweight AudioManager playback bar on Home",
                    checked = settings.showMusicWidget,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(showMusicWidget = c) } }
                )
            }
        }

        // Animation Preferences
        item {
            SettingsGroup(title = "Animation Preferences") {
                Text("Chakra particle intensity", style = MaterialTheme.typography.labelMedium, color = ShinobiTokens.MutedGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnimationIntensity.entries.forEach { level ->
                        OptionChip(
                            label = level.displayName,
                            selected = settings.animationIntensity == level,
                            onClick = { onUpdateSettings { it.copy(animationIntensity = level) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                Text("Performance mode", style = MaterialTheme.typography.labelMedium, color = ShinobiTokens.MutedGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PerformanceMode.entries.forEach { mode ->
                        OptionChip(
                            label = mode.displayName,
                            selected = settings.performanceMode == mode,
                            onClick = { onUpdateSettings { it.copy(performanceMode = mode) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Download Preferences
        item {
            SettingsGroup(title = "Download Preferences") {
                HubSwitchRow(
                    title = "Wi-Fi only downloads",
                    subtitle = "Prevent mobile data usage for future theme packs",
                    checked = settings.wifiOnlyDownloads,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(wifiOnlyDownloads = c) } }
                )
                HubSwitchRow(
                    title = "Auto-check for pack updates",
                    subtitle = "Applies when remote theme pack hosting is connected",
                    checked = settings.autoCheckUpdates,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(autoCheckUpdates = c) } }
                )
            }
        }

        // Storage Management
        item {
            SettingsGroup(title = "Storage Management") {
                Text(
                    text = "Bounded LRU icon cache keeps memory low on phones like the TECNO Spark 20 (capped at 120 decoded app icons).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
                ShinobiSecondaryButton(
                    label = "Clear Icon & Artwork Cache",
                    onClick = { showClearCacheDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Notification Preferences
        item {
            SettingsGroup(title = "Notification Preferences") {
                HubSwitchRow(
                    title = "New Shinobi pack alerts",
                    subtitle = "Preference saved locally for future release notifications",
                    checked = settings.notifyNewPacks,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(notifyNewPacks = c) } }
                )
            }
        }

        // About Shinobi Launcher
        item {
            SettingsGroup(title = "About Shinobi Launcher") {
                ShinobiFullLogo(
                    emblemSize = 46.dp,
                    horizontal = true,
                    showTagline = true
                )
                HorizontalDivider(color = ShinobiTokens.BorderHairline)
                Text(
                    text = "Version 1.0.0-sage-v1 · Native Kotlin & Jetpack Compose",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShinobiTokens.TextPrimary
                )
                Text(
                    text = "Target: Android 8.0–15 (API 26–35) · Optimized for TECNO Spark 20 portrait layout.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShinobiTokens.TextMuted
                )
            }
        }
    }

    if (showClearCacheDialog) {
        ShinobiConfirmDialog(
            title = "Clear cached icons & artwork?",
            message = "Shinobi Launcher will re-read your installed app icons and theme artwork the next time they are displayed.",
            confirmLabel = "Clear Cache",
            onConfirm = {
                onClearCaches()
                showClearCacheDialog = false
            },
            onDismiss = { showClearCacheDialog = false }
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = ShinobiTokens.MutedGold
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ShinobiTokens.RadiusLarge),
            color = ShinobiTokens.SurfaceCard,
            border = BorderStroke(1.dp, ShinobiTokens.BorderHairline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.BgObsidian,
        border = BorderStroke(
            1.dp,
            if (selected) ShinobiTokens.ChakraOrange else ShinobiTokens.BorderHairline
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun HubSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = ShinobiTokens.TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = ShinobiTokens.TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShinobiTokens.TextPrimary,
                checkedTrackColor = ShinobiTokens.ChakraOrange,
                uncheckedThumbColor = ShinobiTokens.TextSecondary,
                uncheckedTrackColor = ShinobiTokens.BgObsidian
            )
        )
    }
}
