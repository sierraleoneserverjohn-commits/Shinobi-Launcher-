package com.shinobi.launcher.ui.hub

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.shinobi.launcher.ui.designsystem.ShinobiTokens
import com.shinobi.launcher.ui.state.LauncherUiState

/**
 * Screen 5: Settings — Compact Niagara-inspired list rows grouped cleanly by section.
 */
@Composable
fun SettingsHubScreen(
    uiState: LauncherUiState,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onOpenHomeLauncher: () -> Unit,
    onOpenLauncherSettings: () -> Unit = {},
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
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ShinobiTokens.TextPrimary,
                modifier = Modifier.padding(
                    horizontal = ShinobiTokens.ScreenHorizontalPadding,
                    vertical = 14.dp
                )
            )
        }

        // Appearance
        item { SectionHeading("Appearance") }
        item {
            ActionSettingRow(
                icon = Icons.Outlined.Home,
                title = if (uiState.isDefaultHome) "Open Home Screen" else "Set as Default Home",
                subtitle = if (uiState.isDefaultHome) "Active launcher" else "Tap to assign home role",
                onClick = { if (uiState.isDefaultHome) onOpenHomeLauncher() else onRequestDefaultHome() }
            )
            ActionSettingRow(
                icon = Icons.Outlined.Home,
                title = "Home-Screen Layout & All Settings",
                subtitle = "${settings.homePages.size} pages · ${settings.homeGridColumns}×${settings.homeGridRows} grid · ${settings.pageTransitionStyle.displayName}",
                onClick = onOpenLauncherSettings
            )
            ActionSettingRow(
                icon = Icons.Outlined.Wallpaper,
                title = "Wallpaper",
                subtitle = if (settings.customWallpaperUri.isNullOrBlank()) "Using theme default" else "Custom image selected",
                onClick = { wallpaperPicker.launch(arrayOf("image/*")) }
            )
            SegmentSettingRow(
                label = "Clock style",
                options = ClockStyle.entries.map {
                    it to when (it) {
                        ClockStyle.EDITORIAL_STACK -> "Stacked"
                        ClockStyle.CLASSIC_INLINE -> "Inline"
                        ClockStyle.MINIMAL_COMPACT -> "Compact"
                    }
                },
                selected = settings.clockStyle,
                onSelect = { style -> onUpdateSettings { it.copy(clockStyle = style) } }
            )
            SegmentSettingRow(
                label = "Icon size",
                options = IconSizeScale.entries.map { it to it.displayName },
                selected = settings.iconSizeScale,
                onSelect = { size -> onUpdateSettings { it.copy(iconSizeScale = size) } }
            )
            SegmentSettingRow(
                label = "Drawer style",
                options = DrawerAppearance.entries.map {
                    it to when (it) {
                        DrawerAppearance.DARK_GLASS -> "Glass"
                        DrawerAppearance.TRANSLUCENT_SAGE -> "Sage"
                        DrawerAppearance.HIGH_CONTRAST -> "Solid"
                    }
                },
                selected = settings.drawerAppearance,
                onSelect = { ap -> onUpdateSettings { it.copy(drawerAppearance = ap) } }
            )
            CompactSwitchRow(
                icon = Icons.Outlined.Schedule,
                title = "24-hour clock",
                checked = settings.use24HourClock,
                onCheckedChange = { c -> onUpdateSettings { it.copy(use24HourClock = c) } }
            )
            CompactSwitchRow(
                icon = Icons.Outlined.AutoAwesome,
                title = "Music controls on Home",
                checked = settings.showMusicWidget,
                onCheckedChange = { c -> onUpdateSettings { it.copy(showMusicWidget = c) } }
            )
            RowDivider()
        }

        // Animation
        item { SectionHeading("Animation") }
        item {
            SegmentSettingRow(
                label = "Chakra particles",
                options = AnimationIntensity.entries.map { it to it.displayName },
                selected = settings.animationIntensity,
                onSelect = { level -> onUpdateSettings { it.copy(animationIntensity = level) } }
            )
            SegmentSettingRow(
                label = "Performance",
                options = PerformanceMode.entries.map { it to it.displayName },
                selected = settings.performanceMode,
                onSelect = { mode -> onUpdateSettings { it.copy(performanceMode = mode) } }
            )
            RowDivider()
        }

        // Downloads
        item { SectionHeading("Downloads") }
        item {
            CompactSwitchRow(
                icon = Icons.Outlined.Wifi,
                title = "Wi-Fi only downloads",
                checked = settings.wifiOnlyDownloads,
                onCheckedChange = { c -> onUpdateSettings { it.copy(wifiOnlyDownloads = c) } }
            )
            CompactSwitchRow(
                icon = Icons.Outlined.Animation,
                title = "Auto-check pack updates",
                checked = settings.autoCheckUpdates,
                onCheckedChange = { c -> onUpdateSettings { it.copy(autoCheckUpdates = c) } }
            )
            RowDivider()
        }

        // Storage
        item { SectionHeading("Storage") }
        item {
            ActionSettingRow(
                icon = Icons.Outlined.DeleteSweep,
                title = "Clear icon & artwork cache",
                subtitle = "Frees decoded thumbnails",
                onClick = { showClearCacheDialog = true }
            )
            RowDivider()
        }

        // Notifications
        item { SectionHeading("Notifications") }
        item {
            CompactSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = "New theme pack alerts",
                checked = settings.notifyNewPacks,
                onCheckedChange = { c -> onUpdateSettings { it.copy(notifyNewPacks = c) } }
            )
            RowDivider()
        }

        // About
        item { SectionHeading("About") }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShinobiFullLogo(emblemSize = 40.dp, horizontal = true, showTagline = true)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = ShinobiTokens.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Version 1.0.0 · Sage Mode Edition",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShinobiTokens.TextSecondary
                    )
                }
            }
        }
    }

    if (showClearCacheDialog) {
        ShinobiConfirmDialog(
            title = "Clear cache?",
            message = "Cached app icons and artwork thumbnails will reload automatically.",
            confirmLabel = "Clear",
            onConfirm = {
                onClearCaches()
                showClearCacheDialog = false
            },
            onDismiss = { showClearCacheDialog = false }
        )
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = ShinobiTokens.MutedGold,
        modifier = Modifier.padding(
            start = ShinobiTokens.ScreenHorizontalPadding,
            end = ShinobiTokens.ScreenHorizontalPadding,
            top = 18.dp,
            bottom = 6.dp
        )
    )
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = ShinobiTokens.BorderHairline,
        modifier = Modifier.padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 6.dp)
    )
}

@Composable
private fun ActionSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ShinobiTokens.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = ShinobiTokens.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ShinobiTokens.TextMuted
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = ShinobiTokens.TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CompactSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ShinobiTokens.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = ShinobiTokens.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShinobiTokens.TextPrimary,
                checkedTrackColor = ShinobiTokens.ChakraOrange,
                uncheckedThumbColor = ShinobiTokens.TextSecondary,
                uncheckedTrackColor = ShinobiTokens.SurfaceElevated
            )
        )
    }
}

@Composable
private fun <T> SegmentSettingRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ShinobiTokens.ScreenHorizontalPadding, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ShinobiTokens.TextMuted
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ShinobiTokens.SurfaceCard)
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
                    color = if (isActive) ShinobiTokens.ChakraOrange else androidx.compose.ui.graphics.Color.Transparent
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isActive) ShinobiTokens.TextPrimary else ShinobiTokens.TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}
